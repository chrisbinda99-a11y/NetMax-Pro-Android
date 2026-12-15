// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.vpn

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.core.DiagnosticLogger
import com.example.core.WireGuardConfigParser
import com.example.core.WireGuardProfile
import com.example.core.ParseResult
import com.example.dnsblackhole.EventHorizonEngine
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.StringReader
import java.net.InetSocketAddress
import java.net.Socket

enum class VpnConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    ERROR
}

data class VpnRuntimeState(
    val connectionState: VpnConnectionState = VpnConnectionState.DISCONNECTED,
    val activeProfileId: String? = null,
    val activeTunnelName: String = "Kein Tunnel aktiv",
    val activeMtu: Int? = null,
    val latestHandshakeEpochMillis: Long = 0L,
    val handshakeSecondsAgo: Long? = null,
    val pingMs: Long? = null,
    val rxBytes: Long = 0L,
    val txBytes: Long = 0L,
    val autoReconnectEnabled: Boolean = true,
    val lastError: String? = null,
    val lastNetworkChangeInfo: String? = null
)

/**
 * Production WireGuard VPN controller backed by official `com.wireguard.android:tunnel` (GoBackend).
 * Enforces Zero-Phone-Home: performs zero background network calls when disconnected.
 */
@SuppressLint("StaticFieldLeak")
object WireGuardController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val stateMutex = Mutex()

    private val _state = MutableStateFlow(VpnRuntimeState())
    val state: StateFlow<VpnRuntimeState> = _state.asStateFlow()

    @Volatile
    private var backend: GoBackend? = null
    @Volatile
    private var activeTunnel: NetMaxTunnel? = null
    @Volatile
    private var currentProfile: WireGuardProfile? = null
    @Volatile
    private var currentEndpointHost: String = ""
    @Volatile
    private var currentEndpointPort: Int = 51820

    private var statsJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var lastObservedNetworkHandle: Long? = null
    private var appContext: Context? = null

    @Volatile
    private var isIntentionalDisconnect: Boolean = false

    private val safeHostRegex = Regex("""^[a-zA-Z0-9.\-:]{1,253}$""")

    private class NetMaxTunnel(private val tunnelName: String) : Tunnel {
        override fun getName(): String = sanitizeTunnelName(tunnelName)

        override fun onStateChange(newState: Tunnel.State) {
            DiagnosticLogger.info("WireGuard GoBackend Statuswechsel: $newState")
            if (newState == Tunnel.State.DOWN && _state.value.connectionState == VpnConnectionState.CONNECTED) {
                val unexpectedDrop = !isIntentionalDisconnect
                _state.update {
                    it.copy(
                        connectionState = VpnConnectionState.DISCONNECTED,
                        pingMs = null,
                        handshakeSecondsAgo = null
                    )
                }
                if (unexpectedDrop) {
                    EventHorizonEngine.notifyWireGuardTunnelDropped()
                }
            }
        }
    }

    fun initialize(context: Context, autoReconnect: Boolean) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
        _state.update { it.copy(autoReconnectEnabled = autoReconnect) }
    }

    fun setAutoReconnect(enabled: Boolean) {
        _state.update { it.copy(autoReconnectEnabled = enabled) }
        DiagnosticLogger.info(
            if (enabled) "Auto-Reconnect (Wi-Fi ↔ 5G/LTE) aktiviert."
            else "Auto-Reconnect deaktiviert."
        )
    }

    /**
     * Checks Android VpnService consent via GoBackend.VpnService.prepare(context).
     * Returns an Intent if system VPN approval dialog must be shown, or null if already granted.
     */
    fun prepareVpnPermission(context: Context): Intent? {
        return try {
            GoBackend.VpnService.prepare(context)
        } catch (e: Exception) {
            DiagnosticLogger.err("VPN-Berechtigungsprüfung fehlgeschlagen: ${e.localizedMessage}")
            null
        }
    }

    suspend fun connect(context: Context, profile: WireGuardProfile): Result<Unit> = stateMutex.withLock {
        val ctx = context.applicationContext
        appContext = ctx
        currentProfile = profile

        val parseResult = WireGuardConfigParser.parse(profile.rawConfig)
        if (parseResult is ParseResult.Failure) {
            val msg = parseResult.errorMessage
            DiagnosticLogger.err("Konfigurationsfehler vor Start: $msg")
            _state.update { it.copy(connectionState = VpnConnectionState.ERROR, lastError = msg) }
            return Result.failure(IllegalArgumentException(msg))
        }
        val parsedModel = (parseResult as ParseResult.Success).config
        currentEndpointHost = parsedModel.endpointHost()
        currentEndpointPort = parsedModel.peer.endpoint.substringAfterLast(":").toIntOrNull() ?: 51820

        _state.update {
            it.copy(
                connectionState = VpnConnectionState.CONNECTING,
                activeProfileId = profile.id,
                activeTunnelName = profile.name,
                activeMtu = parsedModel.iface.mtu ?: 1420,
                lastError = null
            )
        }

        DiagnosticLogger.info(
            "Starte WireGuard-Tunnel '${profile.name}' (MTU ${parsedModel.iface.mtu ?: 1420} B, Keepalive ${parsedModel.peer.persistentKeepalive ?: 0} s) …"
        )

        return withContext(Dispatchers.IO) {
            try {
                val goBackend = backend ?: GoBackend(ctx).also { backend = it }
                val wgConfig = Config.parse(BufferedReader(StringReader(profile.rawConfig)))
                val tunnel = NetMaxTunnel(profile.name)
                activeTunnel = tunnel

                goBackend.setState(tunnel, Tunnel.State.UP, wgConfig)

                _state.update {
                    it.copy(
                        connectionState = VpnConnectionState.CONNECTED,
                        activeProfileId = profile.id,
                        activeTunnelName = profile.name,
                        activeMtu = parsedModel.iface.mtu ?: 1420,
                        latestHandshakeEpochMillis = 0L,
                        handshakeSecondsAgo = null,
                        rxBytes = 0L,
                        txBytes = 0L,
                        lastError = null
                    )
                }

                isIntentionalDisconnect = false
                DiagnosticLogger.ok("WireGuard GoBackend aktiv – Tunnel '${profile.name}' gestartet.")
                EventHorizonEngine.notifyWireGuardTunnelRestored()
                NetMaxTunnelService.startOrUpdate(ctx)
                registerNetworkCallback(ctx)
                startTelemetryPolling()
                Result.success(Unit)
            } catch (e: Exception) {
                val errMsg = e.localizedMessage ?: e.javaClass.simpleName
                DiagnosticLogger.err("WireGuard-Start fehlgeschlagen: $errMsg")
                _state.update {
                    it.copy(
                        connectionState = VpnConnectionState.ERROR,
                        lastError = errMsg,
                        pingMs = null
                    )
                }
                Result.failure(e)
            }
        }
    }

    suspend fun disconnect(context: Context? = appContext) = stateMutex.withLock {
        val ctx = context?.applicationContext ?: appContext
        statsJob?.cancel()
        statsJob = null
        unregisterNetworkCallback(ctx)

        isIntentionalDisconnect = true
        withContext(Dispatchers.IO) {
            try {
                val tunnel = activeTunnel
                val goBackend = backend
                if (tunnel != null && goBackend != null) {
                    goBackend.setState(tunnel, Tunnel.State.DOWN, null)
                }
            } catch (e: Exception) {
                DiagnosticLogger.warn("Hinweis beim Trennen: ${e.localizedMessage}")
            } finally {
                activeTunnel = null
                isIntentionalDisconnect = false
            }
        }

        _state.update {
            it.copy(
                connectionState = VpnConnectionState.DISCONNECTED,
                latestHandshakeEpochMillis = 0L,
                handshakeSecondsAgo = null,
                pingMs = null,
                rxBytes = 0L,
                txBytes = 0L,
                lastError = null
            )
        }
        DiagnosticLogger.info("WireGuard-Tunnel sauber getrennt.")
        ctx?.let { NetMaxTunnelService.stop(it) }
    }

    suspend fun restart(context: Context, profile: WireGuardProfile): Result<Unit> {
        DiagnosticLogger.info("Starte Tunnel '${profile.name}' neu …")
        disconnect(context)
        delay(250)
        return connect(context, profile)
    }

    private fun startTelemetryPolling() {
        statsJob?.cancel()
        statsJob = scope.launch {
            var tick = 0
            while (isActive && _state.value.connectionState == VpnConnectionState.CONNECTED) {
                val tunnel = activeTunnel
                val goBackend = backend
                if (tunnel != null && goBackend != null) {
                    try {
                        val stats = goBackend.getStatistics(tunnel)
                        val latestHandshake = stats.peers()
                            .maxOfOrNull { peerKey ->
                                stats.peer(peerKey)?.latestHandshakeEpochMillis ?: 0L
                            } ?: 0L
                        val handshakeAgeSec = if (latestHandshake > 0L) {
                            ((System.currentTimeMillis() - latestHandshake) / 1000L).coerceAtLeast(0L)
                        } else null

                        // Measure tunnel endpoint/gateway RTT every ~6 seconds ONLY while connected
                        val measuredPing = if (tick % 3 == 0 && currentEndpointHost.isNotBlank()) {
                            measureActiveTunnelLatencyMs(currentEndpointHost, currentEndpointPort)
                        } else {
                            _state.value.pingMs
                        }

                        _state.update {
                            it.copy(
                                latestHandshakeEpochMillis = latestHandshake,
                                handshakeSecondsAgo = handshakeAgeSec,
                                rxBytes = stats.totalRx(),
                                txBytes = stats.totalTx(),
                                pingMs = measuredPing
                            )
                        }
                        appContext?.let { NetMaxTunnelService.startOrUpdate(it) }
                    } catch (_: Exception) {
                        // Tunnel may have been torn down externally
                    }
                }
                tick++
                delay(2000)
            }
        }
    }

    private fun measureActiveTunnelLatencyMs(host: String, port: Int): Long? {
        if (!safeHostRegex.matches(host) || host.startsWith("-")) return null
        // Try ICMP ping first (1 packet, 1s timeout), fall back to TCP connect RTT on port/443
        try {
            val start = System.nanoTime()
            val process = ProcessBuilder("ping", "-c", "1", "-W", "1", host)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().readText()
            val exitCode = process.waitFor()
            process.destroy()
            if (exitCode == 0) {
                val match = Regex("""time=([0-9.]+)\s*ms""").find(output)
                val parsed = match?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.toLong()
                return parsed ?: ((System.nanoTime() - start) / 1_000_000L)
            }
        } catch (_: Exception) {
            // Fall back to lightweight socket timing
        }
        return try {
            val start = System.nanoTime()
            Socket().use { socket ->
                socket.connect(InetSocketAddress(host, port.coerceIn(1, 65535)), 1000)
            }
            ((System.nanoTime() - start) / 1_000_000L).coerceAtLeast(1L)
        } catch (_: Exception) {
            null
        }
    }

    private fun registerNetworkCallback(context: Context) {
        unregisterNetworkCallback(context)
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val handle = network.networkHandle
                val previous = lastObservedNetworkHandle
                lastObservedNetworkHandle = handle

                if (previous != null && previous != handle &&
                    _state.value.autoReconnectEnabled &&
                    _state.value.connectionState == VpnConnectionState.CONNECTED
                ) {
                    val profile = currentProfile ?: return
                    val caps = cm.getNetworkCapabilities(network)
                    val targetNet = when {
                        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WLAN"
                        caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Mobilfunk (5G/LTE)"
                        else -> "Neues Netzwerk"
                    }
                    DiagnosticLogger.warn("Netzwechsel erkannt → $targetNet. Stabilisiere WireGuard-Tunnel (Auto-Reconnect) …")
                    _state.update {
                        it.copy(
                            connectionState = VpnConnectionState.RECONNECTING,
                            lastNetworkChangeInfo = "Übergabe auf $targetNet"
                        )
                    }
                    scope.launch {
                        delay(600)
                        restart(context, profile)
                    }
                }
            }

            override fun onLost(network: Network) {
                if (_state.value.connectionState == VpnConnectionState.CONNECTED) {
                    DiagnosticLogger.warn("Zugrundeliegendes Netz verloren – warte auf Netzwechsel / Auto-Reconnect.")
                }
            }
        }

        networkCallback = callback
        runCatching { cm.registerNetworkCallback(request, callback) }
    }

    private fun unregisterNetworkCallback(context: Context?) {
        val cm = context?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val cb = networkCallback
        if (cm != null && cb != null) {
            runCatching { cm.unregisterNetworkCallback(cb) }
        }
        networkCallback = null
        lastObservedNetworkHandle = null
    }

    internal fun sanitizeTunnelName(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_=+.-]"), "_")
            .take(15)
            .trim('_')
        return cleaned.ifEmpty { "netmax0" }
    }
}
