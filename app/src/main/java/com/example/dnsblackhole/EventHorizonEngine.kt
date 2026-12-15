// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.dnsblackhole

import android.annotation.SuppressLint
import android.content.Context
import com.example.core.DiagnosticLogger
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
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import javax.net.ssl.HttpsURLConnection

enum class BlackholeMode(val label: String, val shortLabel: String) {
    SCIENTIFIC_ZERO_BREAKAGE("Wissenschaftlich (Zero-Breakage)", "Wissenschaftlich"),
    AI_STRICT("KI-Strikt (Auto-Block ab 60 %)", "KI-Strikt"),
    EMERGENCY_KILL_SWITCH("Notfall-Kill-Switch (Sofort Offline)", "Kill-Switch")
}

enum class DohUpstream(val label: String, val endpointUrl: String) {
    QUAD9("Quad9 (9.9.9.9 • Malware-Filter)", "https://dns.quad9.net/dns-query"),
    MULLVAD("Mullvad DNS (No-Logs)", "https://dns.mullvad.net/dns-query"),
    CLOUDFLARE("Cloudflare (1.1.1.1)", "https://cloudflare-dns.com/dns-query")
}

enum class BlackholeDecision(val badge: String, val isBlocked: Boolean) {
    ALLOWED("SAFE", false),
    WHITELISTED("WHITELIST", false),
    LOCAL_SPLIT("LOKAL", false),
    BLOCKED_LIST("BLOCK", true),
    BLOCKED_AI("KI-BLOCK", true),
    BLOCKED_CNAME("CNAME-CLOAK", true),
    BLOCKED_KILL_SWITCH("KILL-SWITCH", true),
    AUDITED_AI("KI-AUDIT", false)
}

data class DnsEventEntry(
    val id: Long,
    val timestamp: String,
    val domain: String,
    val decision: BlackholeDecision,
    val category: String,
    val latencyMicros: Long,
    val aiScore: Double,
    val shannonEntropy: Double,
    val explanationDe: String,
    val releaseImpactDe: String,
    val cnameTarget: String? = null
)

data class EventHorizonState(
    val isProxyRunning: Boolean = false,
    val boundAddress: String = "127.0.0.1:5353",
    val mode: BlackholeMode = BlackholeMode.SCIENTIFIC_ZERO_BREAKAGE,
    val upstream: DohUpstream = DohUpstream.QUAD9,
    val pauseRemainingSeconds: Int = 0,
    val wireGuardDropKillSwitchArmed: Boolean = true,
    val isKillSwitchTrippedByVpnDrop: Boolean = false,
    val blocklistRuleCount: Int = 0,
    val whitelistRuleCount: Int = 0,
    val totalBlocked: Long = 0L,
    val aiThreatsBlocked: Long = 0L,
    val cnameCloaksBlocked: Long = 0L,
    val totalAllowed: Long = 0L,
    val avgLatencyMs: Double = 0.0,
    val estimatedSavedKb: Long = 0L,
    val estimatedSavedTimeMs: Long = 0L,
    val userWhitelist: Set<String> = emptySet(),
    val userBlacklist: Set<String> = emptySet(),
    val recentEvents: List<DnsEventEntry> = emptyList()
)

/**
 * Event Horizon AI DNS-Blackhole Engine (Android Native / Kotlin).
 * - Local RFC-1035 UDP DNS Proxy on 127.0.0.1 (no root, zero HTTPS MITM)
 * - Sub-millisecond Reversed-Domain-Trie + Zero-Breakage Whitelist + CNAME-Cloaking detection
 * - 100 % offline on-device AI analyzer (Shannon Entropy, N-Gram, Beaconing, Typo-Squatting)
 * - WireGuard-Drop Kill-Switch integration & Zero-Phone-Home guarantee (0 calls at startup/idle)
 */
@SuppressLint("StaticFieldLeak")
object EventHorizonEngine {

    private const val PREFS_NAME = "netmax_event_horizon_prefs"
    private const val KEY_USER_WHITELIST = "eh_user_whitelist"
    private const val KEY_USER_BLACKLIST = "eh_user_blacklist"
    private const val MAX_FEED_ITEMS = 80
    private const val AVG_TRACKER_PAYLOAD_KB = 42L
    private const val AVG_TRACKER_LATENCY_MS = 185L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val eventIdGen = AtomicLong(0L)
    private val timeFmt = ThreadLocal.withInitial { SimpleDateFormat("HH:mm:ss", Locale.GERMANY) }

    private val blockTrie = BuiltInBlackholeRules.buildDefaultBlockTrie()
    private val whitelistTrie = BuiltInBlackholeRules.buildDefaultWhitelistTrie()
    private val aiAnalyzer = AiDomainAnalyzer()

    private val _state = MutableStateFlow(
        EventHorizonState(
            blocklistRuleCount = blockTrie.size,
            whitelistRuleCount = whitelistTrie.size
        )
    )
    val state: StateFlow<EventHorizonState> = _state.asStateFlow()

    @Volatile
    private var appContext: Context? = null
    @Volatile
    private var udpSocket: DatagramSocket? = null
    private var proxyJob: Job? = null
    private var pauseTimerJob: Job? = null
    private var latencySamplesTotalMicros: Long = 0L
    private var latencySampleCount: Long = 0L

    fun initialize(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        val prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedWl = prefs.getStringSet(KEY_USER_WHITELIST, emptySet()).orEmpty()
        val savedBl = prefs.getStringSet(KEY_USER_BLACKLIST, emptySet()).orEmpty()

        savedWl.forEach { whitelistTrie.insert(it, "Nutzer-Whitelist") }
        savedBl.forEach { blockTrie.insert(it, "Nutzer-Blacklist") }

        _state.update {
            it.copy(
                userWhitelist = savedWl,
                userBlacklist = savedBl,
                blocklistRuleCount = blockTrie.size,
                whitelistRuleCount = whitelistTrie.size
            )
        }
    }

    fun setMode(mode: BlackholeMode) {
        _state.update {
            it.copy(
                mode = mode,
                isKillSwitchTrippedByVpnDrop = if (mode != BlackholeMode.EMERGENCY_KILL_SWITCH) false else it.isKillSwitchTrippedByVpnDrop
            )
        }
        DiagnosticLogger.info("Event Horizon Modus geändert: ${mode.label}")
    }

    fun setUpstream(upstream: DohUpstream) {
        _state.update { it.copy(upstream = upstream) }
        DiagnosticLogger.info("Event Horizon DoH-Upstream: ${upstream.label}")
    }

    fun setWireGuardDropKillSwitchArmed(armed: Boolean) {
        _state.update { it.copy(wireGuardDropKillSwitchArmed = armed) }
        DiagnosticLogger.info(
            if (armed) "WireGuard-Drop Kill-Switch scharfgeschaltet."
            else "WireGuard-Drop Kill-Switch deaktiviert."
        )
    }

    /**
     * Called by WireGuard bridge when an active VPN tunnel drops unexpectedly.
     */
    fun notifyWireGuardTunnelDropped() {
        val current = _state.value
        if (current.wireGuardDropKillSwitchArmed && current.mode != BlackholeMode.EMERGENCY_KILL_SWITCH) {
            _state.update {
                it.copy(
                    mode = BlackholeMode.EMERGENCY_KILL_SWITCH,
                    isKillSwitchTrippedByVpnDrop = true
                )
            }
            DiagnosticLogger.err("NOTFALL-KILL-SWITCH ausgelöst: WireGuard-Tunnel unerwartet getrennt → Alle DNS-Anfragen werden auf 0.0.0.0 blockiert!")
        }
    }

    /**
     * Called when WireGuard reconnects cleanly after a VPN-drop Kill-Switch trip.
     */
    fun notifyWireGuardTunnelRestored() {
        val current = _state.value
        if (current.isKillSwitchTrippedByVpnDrop) {
            _state.update {
                it.copy(
                    mode = BlackholeMode.SCIENTIFIC_ZERO_BREAKAGE,
                    isKillSwitchTrippedByVpnDrop = false
                )
            }
            DiagnosticLogger.ok("WireGuard-Tunnel wiederhergestellt – Notfall-Kill-Switch automatisch zurückgesetzt.")
        }
    }

    fun pauseForFiveMinutes() {
        pauseTimerJob?.cancel()
        _state.update { it.copy(pauseRemainingSeconds = 300) }
        DiagnosticLogger.warn("Event Horizon DNS-Blackhole für 5 Minuten pausiert (Zero-Breakage Bypass).")
        pauseTimerJob = scope.launch {
            while (isActive && _state.value.pauseRemainingSeconds > 0) {
                delay(1000)
                _state.update { it.copy(pauseRemainingSeconds = (it.pauseRemainingSeconds - 1).coerceAtLeast(0)) }
            }
            if (_state.value.pauseRemainingSeconds == 0) {
                DiagnosticLogger.ok("Event Horizon Pause beendet – DNS-Schutz wieder aktiv.")
            }
        }
    }

    fun resumeImmediately() {
        pauseTimerJob?.cancel()
        _state.update { it.copy(pauseRemainingSeconds = 0) }
        DiagnosticLogger.ok("Event Horizon DNS-Schutz manuell fortgesetzt.")
    }

    /**
     * Clears the volatile in-memory RAM ring buffer immediately (DSGVO data minimization).
     */
    fun clearRecentEvents() {
        _state.update { it.copy(recentEvents = emptyList()) }
        DiagnosticLogger.info("Event Horizon Live-Feed (flüchtiger RAM-Ringpuffer) per 1-Klick geleert.")
    }

    fun addUserWhitelist(domain: String) {
        val norm = ReversedDomainTrie.normalizeDomain(domain) ?: return
        blockTrie.remove(norm)
        whitelistTrie.insert(norm, "Aus Blackhole gerettet (Whitelist)")
        aiAnalyzer.recordAdaptiveRescue(norm)
        _state.update { current ->
            val wl = current.userWhitelist + norm
            val bl = current.userBlacklist - norm
            persistLists(wl, bl)
            current.copy(
                userWhitelist = wl,
                userBlacklist = bl,
                blocklistRuleCount = blockTrie.size,
                whitelistRuleCount = whitelistTrie.size
            )
        }
        DiagnosticLogger.ok("Event Horizon Whitelist: '$norm' gerettet (Adaptives Anti-Breakage gelernt).")
    }

    fun addUserBlacklist(domain: String) {
        val norm = ReversedDomainTrie.normalizeDomain(domain) ?: return
        whitelistTrie.remove(norm)
        blockTrie.insert(norm, "Manuelle Blacklist")
        _state.update { current ->
            val bl = current.userBlacklist + norm
            val wl = current.userWhitelist - norm
            persistLists(wl, bl)
            current.copy(
                userWhitelist = wl,
                userBlacklist = bl,
                blocklistRuleCount = blockTrie.size,
                whitelistRuleCount = whitelistTrie.size
            )
        }
        DiagnosticLogger.warn("Event Horizon Blacklist: '$norm' dauerhaft ins Schwarze Loch (0.0.0.0) umgeleitet.")
    }

    /**
     * Starts the real local RFC-1035 UDP DNS-Blackhole Proxy on 127.0.0.1 (port 5353 or free port).
     * Performs ZERO outbound network requests while idle.
     */
    fun startLocalDnsProxy() {
        if (_state.value.isProxyRunning) return
        proxyJob?.cancel()
        proxyJob = scope.launch {
            val socket = bindLocalSocket() ?: run {
                DiagnosticLogger.err("Event Horizon Proxy: Konnte keinen lokalen UDP-Port auf 127.0.0.1 binden.")
                return@launch
            }
            udpSocket = socket
            val bound = "127.0.0.1:${socket.localPort}"
            _state.update { it.copy(isProxyRunning = true, boundAddress = bound) }
            DiagnosticLogger.ok("Event Horizon Lokaler DNS-Blackhole-Proxy gestartet auf $bound (RFC 1035 + RFC 8914 EDE).")

            val buffer = ByteArray(4096)
            while (isActive && !socket.isClosed) {
                try {
                    val packet = DatagramPacket(buffer, buffer.size)
                    socket.receive(packet)
                    val requestBytes = packet.data.copyOf(packet.length)
                    val clientAddr = packet.address
                    val clientPort = packet.port

                    launch {
                        val responseBytes = handleDnsWirePacket(requestBytes)
                        if (responseBytes != null && !socket.isClosed) {
                            val outPacket = DatagramPacket(responseBytes, responseBytes.size, clientAddr, clientPort)
                            runCatching { socket.send(outPacket) }
                        }
                    }
                } catch (_: Exception) {
                    if (socket.isClosed) break
                }
            }
        }
    }

    fun stopLocalDnsProxy() {
        proxyJob?.cancel()
        proxyJob = null
        runCatching { udpSocket?.close() }
        udpSocket = null
        _state.update { it.copy(isProxyRunning = false) }
        DiagnosticLogger.info("Event Horizon Lokaler DNS-Proxy sauber gestoppt.")
    }

    /**
     * Evaluates a domain through the complete Event Horizon pipeline (Local/Split-Tunnel ->
     * Kill-Switch -> Whitelist -> Reversed-Domain-Trie -> Offline AI -> Optional CNAME-Cloaking check).
     * 100 % offline & synchronous (< 2 ms) unless explicit DoH forwarding is requested.
     */
    fun evaluateDomainOffline(
        rawDomain: String,
        simulatedCnameChain: List<String> = emptyList(),
        nowMillis: Long = System.currentTimeMillis()
    ): DnsEventEntry {
        val startNanos = System.nanoTime()
        val domain = ReversedDomainTrie.normalizeDomain(rawDomain) ?: rawDomain.trim().lowercase()
        val currentState = _state.value

        // 1. Local & Split-Tunnel Protection (fritz.box, *.local, RFC 1918)
        if (BuiltInBlackholeRules.isLocalOrSplitTunnelDomain(domain)) {
            return recordEvent(
                domain = domain,
                decision = BlackholeDecision.LOCAL_SPLIT,
                category = "Lokales Netzwerk / Split-Tunnel",
                latencyMicros = elapsedMicros(startNanos),
                aiScore = 0.0,
                shannonEntropy = 0.0,
                explanationDe = "Lokale Netzwerk- oder Router-Adresse ($domain) – bleibt für FRITZ!Box, Drucker und NAS stets direkt erreichbar.",
                releaseImpactDe = "Bereits freigegeben."
            )
        }

        // 2. Emergency Kill-Switch (* -> 0.0.0.0)
        if (currentState.mode == BlackholeMode.EMERGENCY_KILL_SWITCH) {
            return recordEvent(
                domain = domain,
                decision = BlackholeDecision.BLOCKED_KILL_SWITCH,
                category = "Notfall-Kill-Switch aktiv",
                latencyMicros = elapsedMicros(startNanos),
                aiScore = 1.0,
                shannonEntropy = aiAnalyzer.computeShannonEntropy(domain),
                explanationDe = "Notfall-Kill-Switch aktiv: Alle externen DNS-Anfragen werden sofort auf 0.0.0.0 / :: blockiert, um Datenabfluss zu verhindern.",
                releaseImpactDe = "Deaktiviere den Kill-Switch oder verbinde WireGuard erneut."
            )
        }

        // 3. Temporary 5-minute Zero-Breakage Pause
        if (currentState.pauseRemainingSeconds > 0) {
            return recordEvent(
                domain = domain,
                decision = BlackholeDecision.ALLOWED,
                category = "Filter pausiert (${currentState.pauseRemainingSeconds} s)",
                latencyMicros = elapsedMicros(startNanos),
                aiScore = 0.0,
                shannonEntropy = 0.0,
                explanationDe = "Filter ist temporär pausiert – Anfrage wird direkt durchgeleitet.",
                releaseImpactDe = "Bereits erlaubt."
            )
        }

        // 4. Zero-Breakage & User Whitelist
        whitelistTrie.findMatch(domain)?.let { wlReason ->
            return recordEvent(
                domain = domain,
                decision = BlackholeDecision.WHITELISTED,
                category = wlReason,
                latencyMicros = elapsedMicros(startNanos),
                aiScore = 0.0,
                shannonEntropy = 0.0,
                explanationDe = "Geschützt durch Zero-Breakage-Whitelist ($wlReason). Diese Domain wird niemals blockiert.",
                releaseImpactDe = "Kritische System- oder Benutzer-Ausnahme."
            )
        }

        // 5. High-Speed Reversed-Domain-Trie Blocklist (< 1 ms)
        blockTrie.findMatch(domain)?.let { blCategory ->
            return recordEvent(
                domain = domain,
                decision = BlackholeDecision.BLOCKED_LIST,
                category = blCategory,
                latencyMicros = elapsedMicros(startNanos),
                aiScore = 0.98,
                shannonEntropy = aiAnalyzer.computeShannonEntropy(domain),
                explanationDe = "Eindeutiger Treffer in lokaler Sperrliste ($blCategory). Antwortet sofort mit 0.0.0.0 / :: (RFC 8914 EDE 17 Filtered) ohne Browser-Wartezeit.",
                releaseImpactDe = "Freigabe erlaubt Tracker/Werbung dieser Domain. Nur bei Bedarf per 1-Klick-Whitelist retten."
            )
        }

        // 6. CNAME-Cloaking Check (if upstream returned CNAME chain pointing to blocked tracker)
        for (cname in simulatedCnameChain) {
            val cloakHit = blockTrie.findMatch(cname)
            if (cloakHit != null) {
                return recordEvent(
                    domain = domain,
                    decision = BlackholeDecision.BLOCKED_CNAME,
                    category = "CNAME-Cloaking → $cname ($cloakHit)",
                    latencyMicros = elapsedMicros(startNanos),
                    aiScore = 0.96,
                    shannonEntropy = aiAnalyzer.computeShannonEntropy(domain),
                    explanationDe = "Versteckter Tracker enttarnt! Die First-Party-Domain '$domain' verweist per CNAME heimlich auf '$cname' ($cloakHit) und wurde ins Schwarze Loch umgeleitet.",
                    releaseImpactDe = "Freigabe erlaubt getarntes First-Party-Tracking.",
                    cnameTarget = cname
                )
            }
        }

        // 7. Offline On-Device AI / ML Domain Analyzer (< 2 ms)
        val ai = aiAnalyzer.analyze(domain, nowMillis)
        val decision = when (ai.verdict) {
            AiVerdict.MALICIOUS_OR_TRACKER -> BlackholeDecision.BLOCKED_AI
            AiVerdict.SUSPICIOUS_AUDIT ->
                if (currentState.mode == BlackholeMode.AI_STRICT) BlackholeDecision.BLOCKED_AI
                else BlackholeDecision.AUDITED_AI
            AiVerdict.BENIGN -> BlackholeDecision.ALLOWED
        }

        return recordEvent(
            domain = domain,
            decision = decision,
            category = ai.primaryCategory,
            latencyMicros = elapsedMicros(startNanos),
            aiScore = ai.confidenceScore,
            shannonEntropy = ai.shannonEntropy,
            explanationDe = ai.explanationDe,
            releaseImpactDe = ai.releaseImpactDe
        )
    }

    /**
     * Handles a raw RFC 1035 DNS packet: returns instant Blackhole 0.0.0.0/:: + RFC 8914 EDE
     * for blocked domains, or forwards allowed queries via encrypted RFC 8484 DoH with CNAME-Cloaking inspection.
     */
    suspend fun handleDnsWirePacket(requestPacket: ByteArray): ByteArray? {
        val question = DnsWireCodec.parseQuestion(requestPacket) ?: return null
        val preDecision = evaluateDomainOffline(question.domain)
        if (preDecision.decision.isBlocked) {
            return DnsWireCodec.buildBlackholeResponse(
                requestPacket = requestPacket,
                question = question,
                useNxDomain = false,
                edeCode = if (preDecision.decision == BlackholeDecision.BLOCKED_KILL_SWITCH) {
                    DnsWireCodec.EDE_BLOCKED
                } else {
                    DnsWireCodec.EDE_FILTERED
                }
            )
        }

        // Never leak local/LAN hostnames (fritz.box, *.local, RFC 1918) to external DoH upstreams
        if (preDecision.decision == BlackholeDecision.LOCAL_SPLIT) {
            return DnsWireCodec.buildBlackholeResponse(
                requestPacket = requestPacket,
                question = question,
                useNxDomain = true,
                edeCode = DnsWireCodec.EDE_FILTERED
            )
        }

        // Forward allowed non-local query over encrypted DoH (RFC 8484) and inspect CNAME chain for Cloaking
        val upstreamResponse = forwardViaDoh(requestPacket, _state.value.upstream.endpointUrl)
            ?: return null

        val cnames = DnsWireCodec.extractCnameTargets(upstreamResponse)
        if (cnames.isNotEmpty()) {
            val cloakEval = evaluateDomainOffline(question.domain, simulatedCnameChain = cnames)
            if (cloakEval.decision == BlackholeDecision.BLOCKED_CNAME) {
                return DnsWireCodec.buildBlackholeResponse(
                    requestPacket = requestPacket,
                    question = question,
                    useNxDomain = false,
                    edeCode = DnsWireCodec.EDE_FILTERED
                )
            }
        }
        return upstreamResponse
    }

    private suspend fun forwardViaDoh(dnsQuery: ByteArray, dohUrl: String): ByteArray? = withContext(Dispatchers.IO) {
        var conn: HttpsURLConnection? = null
        try {
            conn = (URL(dohUrl).openConnection() as HttpsURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("Content-Type", "application/dns-message")
                setRequestProperty("Accept", "application/dns-message")
            }
            conn.outputStream.use { it.write(dnsQuery) }
            if (conn.responseCode == 200) {
                conn.inputStream.use { input ->
                    val out = ByteArrayOutputStream()
                    input.copyTo(out)
                    out.toByteArray()
                }
            } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun bindLocalSocket(): DatagramSocket? {
        val loopback = InetAddress.getByName("127.0.0.1")
        return runCatching { DatagramSocket(5353, loopback) }.getOrNull()
            ?: runCatching { DatagramSocket(0, loopback) }.getOrNull()
    }

    private fun recordEvent(
        domain: String,
        decision: BlackholeDecision,
        category: String,
        latencyMicros: Long,
        aiScore: Double,
        shannonEntropy: Double,
        explanationDe: String,
        releaseImpactDe: String,
        cnameTarget: String? = null
    ): DnsEventEntry {
        val entry = DnsEventEntry(
            id = eventIdGen.incrementAndGet(),
            timestamp = timeFmt.get()?.format(Date()) ?: "00:00:00",
            domain = domain,
            decision = decision,
            category = category,
            latencyMicros = latencyMicros,
            aiScore = aiScore,
            shannonEntropy = shannonEntropy,
            explanationDe = explanationDe,
            releaseImpactDe = releaseImpactDe,
            cnameTarget = cnameTarget
        )

        val avgMs = synchronized(this) {
            latencySamplesTotalMicros += latencyMicros
            latencySampleCount++
            (latencySamplesTotalMicros.toDouble() / latencySampleCount.coerceAtLeast(1L)) / 1000.0
        }

        _state.update { current ->
            val updatedFeed = (listOf(entry) + current.recentEvents).take(MAX_FEED_ITEMS)
            val blockedDelta = if (decision.isBlocked) 1L else 0L
            val aiDelta = if (decision == BlackholeDecision.BLOCKED_AI) 1L else 0L
            val cnameDelta = if (decision == BlackholeDecision.BLOCKED_CNAME) 1L else 0L
            val allowedDelta = if (!decision.isBlocked) 1L else 0L

            current.copy(
                totalBlocked = current.totalBlocked + blockedDelta,
                aiThreatsBlocked = current.aiThreatsBlocked + aiDelta,
                cnameCloaksBlocked = current.cnameCloaksBlocked + cnameDelta,
                totalAllowed = current.totalAllowed + allowedDelta,
                avgLatencyMs = avgMs,
                estimatedSavedKb = current.estimatedSavedKb + (blockedDelta * AVG_TRACKER_PAYLOAD_KB),
                estimatedSavedTimeMs = current.estimatedSavedTimeMs + (blockedDelta * AVG_TRACKER_LATENCY_MS),
                recentEvents = updatedFeed
            )
        }
        return entry
    }

    private fun persistLists(wl: Set<String>, bl: Set<String>) {
        val ctx = appContext ?: return
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_USER_WHITELIST, wl)
            .putStringSet(KEY_USER_BLACKLIST, bl)
            .apply()
    }

    private fun elapsedMicros(startNanos: Long): Long =
        ((System.nanoTime() - startNanos) / 1000L).coerceAtLeast(1L)

    fun resetStateForTest() {
        pauseTimerJob?.cancel()
        latencySamplesTotalMicros = 0L
        latencySampleCount = 0L
        _state.value = EventHorizonState(
            blocklistRuleCount = blockTrie.size,
            whitelistRuleCount = whitelistTrie.size
        )
    }
}
