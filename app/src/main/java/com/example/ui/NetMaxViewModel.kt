// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.DiagnosticLogEntry
import com.example.core.DiagnosticLogger
import com.example.core.IpCheckResult
import com.example.core.KeyRedactor
import com.example.core.MtuOptimizerEngine
import com.example.core.NetworkPreset
import com.example.core.NetworkTelemetryCollector
import com.example.core.NetworkTelemetrySnapshot
import com.example.core.OptimizationAuditResult
import com.example.core.OverheadMode
import com.example.core.ParseResult
import com.example.core.PmtudResult
import com.example.core.SecureProfileStorage
import com.example.core.WireGuardConfigParser
import com.example.core.WireGuardProfile
import com.example.core.ZeroPhoneHomeGuard
import com.example.dnsblackhole.BlackholeMode
import com.example.dnsblackhole.DohUpstream
import com.example.dnsblackhole.EventHorizonEngine
import com.example.dnsblackhole.EventHorizonState
import com.example.vpn.VpnConnectionState
import com.example.vpn.VpnRuntimeState
import com.example.vpn.WireGuardController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class MainTab {
    DASHBOARD,
    OPTIMIZER,
    BLACKHOLE,
    SYSTEM
}

data class NetMaxUiState(
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val profiles: List<WireGuardProfile> = emptyList(),
    val selectedProfileId: String? = null,
    val telemetry: NetworkTelemetrySnapshot = NetworkTelemetrySnapshot(),
    val isKeystoreVaultActive: Boolean = false,
    // Optimizer state
    val selectedPreset: NetworkPreset = NetworkPreset.MOBILE_5G_LTE,
    val selectedOverheadMode: OverheadMode = OverheadMode.DUAL_STACK_IPV6,
    val isAnalyzing: Boolean = false,
    val pmtudResult: PmtudResult? = null,
    val auditResult: OptimizationAuditResult? = null,
    // Explicit manual IP telemetry state (Zero-Phone-Home: null until user taps)
    val isCheckingIp: Boolean = false,
    val lastPublicIp: String? = null,
    val lastIpLatencyMs: Long? = null,
    val lastIpError: String? = null,
    // Dialogs & feedback
    val showHelpSheet: Boolean = false,
    val showQrScanner: Boolean = false,
    val showPasteConfigDialog: Boolean = false,
    val snackbarMessage: String? = null
) {
    val selectedProfile: WireGuardProfile?
        get() = profiles.firstOrNull { it.id == selectedProfileId } ?: profiles.firstOrNull()
}

class NetMaxViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = SecureProfileStorage(application)
    private val telemetryCollector = NetworkTelemetryCollector(application)

    private val _uiState = MutableStateFlow(NetMaxUiState())
    val uiState: StateFlow<NetMaxUiState> = _uiState.asStateFlow()

    val vpnState: StateFlow<VpnRuntimeState> = WireGuardController.state
    val eventHorizonState: StateFlow<EventHorizonState> = EventHorizonEngine.state
    val logEntries: StateFlow<List<DiagnosticLogEntry>> = DiagnosticLogger.entries
    val autoBackgroundCalls: StateFlow<Int> = ZeroPhoneHomeGuard.automaticCallsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
    val explicitUserCalls: StateFlow<Int> = ZeroPhoneHomeGuard.explicitUserCallsCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        val autoReconnect = storage.isAutoReconnectEnabled()
        WireGuardController.initialize(application, autoReconnect)
        EventHorizonEngine.initialize(application)

        val savedProfiles = storage.loadProfiles()
        val savedSelectedId = storage.getSelectedProfileId()
            ?.takeIf { id -> savedProfiles.any { it.id == id } }
            ?: savedProfiles.firstOrNull()?.id

        // Local-only system telemetry read (0 network calls!)
        val snapshot = telemetryCollector.collect()
        val initialPreset = when {
            snapshot.isCellular -> NetworkPreset.MOBILE_5G_LTE
            snapshot.isWifi -> NetworkPreset.HOME_WIFI_PPPOE
            else -> NetworkPreset.MOBILE_5G_LTE
        }

        _uiState.update {
            it.copy(
                profiles = savedProfiles,
                selectedProfileId = savedSelectedId,
                telemetry = snapshot,
                selectedPreset = initialPreset,
                isKeystoreVaultActive = storage.isVaultEncryptedWithKeystore()
            )
        }

        cleanupExportCache()

        if (DiagnosticLogger.entries.value.isEmpty()) {
            DiagnosticLogger.ok("NetMax Pro Android // WireGuard Edition v2.2.0 gestartet.")
            DiagnosticLogger.info("Zero-Phone-Home aktiv: 0 ausgehende Internet-Aufrufe beim Start/Leerlauf.")
            DiagnosticLogger.info(
                "Tresor: ${savedProfiles.size} Profil(e) lokal verschlüsselt geladen (AES-256-GCM / Android Keystore)."
            )
        }

        recomputeQuickAudit()
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        if (tab == MainTab.SYSTEM || tab == MainTab.DASHBOARD) {
            refreshLocalTelemetry()
        }
    }

    fun refreshLocalTelemetry() {
        val snapshot = telemetryCollector.collect()
        _uiState.update {
            it.copy(
                telemetry = snapshot,
                isKeystoreVaultActive = storage.isVaultEncryptedWithKeystore()
            )
        }
    }

    fun selectProfile(profileId: String) {
        storage.setSelectedProfileId(profileId)
        _uiState.update { it.copy(selectedProfileId = profileId, pmtudResult = null) }
        recomputeQuickAudit()
    }

    fun setAutoReconnect(enabled: Boolean) {
        storage.setAutoReconnectEnabled(enabled)
        WireGuardController.setAutoReconnect(enabled)
    }

    fun toggleHelpSheet(show: Boolean) {
        _uiState.update { it.copy(showHelpSheet = show) }
    }

    fun toggleQrScanner(show: Boolean) {
        _uiState.update { it.copy(showQrScanner = show) }
    }

    fun togglePasteDialog(show: Boolean) {
        _uiState.update { it.copy(showPasteConfigDialog = show) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun prepareVpnPermission(): Intent? = WireGuardController.prepareVpnPermission(getApplication())

    fun startSelectedTunnel() {
        val profile = _uiState.value.selectedProfile
        if (profile == null) {
            postMessage("Bitte zuerst ein WireGuard-Profil (.conf oder QR-Code) importieren.")
            return
        }
        viewModelScope.launch {
            val result = WireGuardController.connect(getApplication(), profile)
            result.onFailure { err ->
                postMessage("Start fehlgeschlagen: ${err.localizedMessage ?: "Unbekannter Fehler"}")
            }
            refreshLocalTelemetry()
        }
    }

    fun stopTunnel() {
        viewModelScope.launch {
            WireGuardController.disconnect(getApplication())
            refreshLocalTelemetry()
        }
    }

    fun restartTunnel() {
        val profile = _uiState.value.selectedProfile
        if (profile == null) {
            postMessage("Kein Profil zum Neustarten ausgewählt.")
            return
        }
        viewModelScope.launch {
            WireGuardController.restart(getApplication(), profile)
            refreshLocalTelemetry()
        }
    }

    fun importConfigText(suggestedName: String, rawText: String, sourceLabel: String) {
        val trimmed = rawText.trim()
        when (val parsed = WireGuardConfigParser.parse(trimmed)) {
            is ParseResult.Failure -> {
                DiagnosticLogger.err("Import ($sourceLabel) abgelehnt: ${parsed.errorMessage}")
                postMessage("Ungültige Konfiguration: ${parsed.errorMessage}")
            }
            is ParseResult.Success -> {
                val cleanName = suggestedName
                    .removeSuffix(".conf")
                    .trim()
                    .ifEmpty { "WireGuard-${_uiState.value.profiles.size + 1}" }
                    .take(28)

                val normalizedConfig = parsed.config.toConfigText()
                val newProfile = WireGuardProfile(
                    name = cleanName,
                    rawConfig = normalizedConfig
                )
                val updated = _uiState.value.profiles + newProfile
                storage.saveProfiles(updated)
                storage.setSelectedProfileId(newProfile.id)
                _uiState.update {
                    it.copy(
                        profiles = updated,
                        selectedProfileId = newProfile.id,
                        showQrScanner = false,
                        showPasteConfigDialog = false,
                        pmtudResult = null,
                        isKeystoreVaultActive = storage.isVaultEncryptedWithKeystore()
                    )
                }
                DiagnosticLogger.ok(
                    "Profil '$cleanName' per $sourceLabel verschlüsselt importiert (MTU=${parsed.config.iface.mtu ?: "Standard 1420"}, Endpoint=${parsed.config.peer.endpoint.ifBlank { "–" }})."
                )
                recomputeQuickAudit()
                postMessage("Profil '$cleanName' sicher im Tresor gespeichert.")
            }
        }
    }

    fun importConfigFromUri(uri: Uri, displayName: String?) {
        viewModelScope.launch {
            val content = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                        it.readText()
                    }
                }.getOrNull()
            }
            if (content.isNullOrBlank()) {
                DiagnosticLogger.err("Datei konnte nicht gelesen werden.")
                postMessage("Konfigurationsdatei konnte nicht gelesen werden.")
            } else {
                importConfigText(displayName ?: "Import-Profil", content, ".conf-Datei")
            }
        }
    }

    fun deleteProfile(profileId: String) {
        val target = _uiState.value.profiles.firstOrNull { it.id == profileId } ?: return
        viewModelScope.launch {
            if (vpnState.value.activeProfileId == profileId &&
                vpnState.value.connectionState != VpnConnectionState.DISCONNECTED
            ) {
                WireGuardController.disconnect(getApplication())
            }
            val updated = _uiState.value.profiles.filterNot { it.id == profileId }
            val nextId = updated.firstOrNull()?.id
            storage.saveProfiles(updated)
            storage.setSelectedProfileId(nextId)
            _uiState.update {
                it.copy(
                    profiles = updated,
                    selectedProfileId = nextId,
                    auditResult = null,
                    pmtudResult = null
                )
            }
            DiagnosticLogger.info("Profil '${target.name}' aus dem verschlüsselten Tresor gelöscht.")
            cleanupExportCache()
            recomputeQuickAudit()
        }
    }

    private fun cleanupExportCache() {
        runCatching {
            val exportDir = File(getApplication<Application>().cacheDir, "exports")
            if (exportDir.exists()) {
                exportDir.listFiles()?.forEach { file ->
                    if (file.isFile) file.delete()
                }
            }
        }
    }

    fun exportSelectedConfigToUri(uri: Uri) {
        val profile = _uiState.value.selectedProfile ?: return
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(profile.rawConfig.toByteArray(Charsets.UTF_8))
                    }
                    true
                }.getOrDefault(false)
            }
            if (ok) {
                DiagnosticLogger.ok("Profil '${profile.name}.conf' auf Nutzerwunsch exportiert.")
                postMessage("Konfiguration '${profile.name}.conf' gespeichert.")
            } else {
                DiagnosticLogger.err("Export fehlgeschlagen.")
                postMessage("Export konnte nicht gespeichert werden.")
            }
        }
    }

    fun buildShareConfigIntent(): Intent? {
        val profile = _uiState.value.selectedProfile ?: return null
        val ctx = getApplication<Application>()
        return try {
            val exportDir = File(ctx.cacheDir, "exports").apply { mkdirs() }
            val safeFileName = profile.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifEmpty { "netmax_wg" }
            val outFile = File(exportDir, "${safeFileName}.conf")
            outFile.writeText(profile.rawConfig, Charsets.UTF_8)
            val contentUri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", outFile)
            DiagnosticLogger.info("Teile optimierte '${safeFileName}.conf' über Android Share-Sheet.")
            Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_SUBJECT, "${safeFileName}.conf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            DiagnosticLogger.err("Teilen fehlgeschlagen: ${e.localizedMessage}")
            postMessage("Teilen nicht möglich.")
            null
        }
    }

    fun selectPreset(preset: NetworkPreset) {
        _uiState.update { it.copy(selectedPreset = preset) }
        recomputeQuickAudit()
    }

    fun selectOverheadMode(mode: OverheadMode) {
        _uiState.update { it.copy(selectedOverheadMode = mode) }
        recomputeQuickAudit()
    }

    fun runScientificAnalysis() {
        val state = _uiState.value
        val profile = state.selectedProfile
        val parsedConfig = profile?.let { WireGuardConfigParser.parse(it.rawConfig) as? ParseResult.Success }?.config
        val endpointHost = parsedConfig?.endpointHost().orEmpty()
        val fallbackMtu = telemetryCollector.collect().interfaceMtu

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzing = true) }
            DiagnosticLogger.info(
                "Starte wissenschaftliche Analyse (${state.selectedPreset.label}, ${state.selectedOverheadMode.label}) …"
            )

            val pmtud = if (state.selectedPreset == NetworkPreset.AUTO_PMTUD || endpointHost.isNotBlank()) {
                val target = endpointHost.ifBlank { state.telemetry.gatewayAddress.takeIf { it != "–" } ?: "" }
                MtuOptimizerEngine.measurePathMtu(
                    targetHost = target,
                    fallbackInterfaceMtu = fallbackMtu,
                    onProbeLog = { line -> DiagnosticLogger.info(line) }
                )
            } else {
                PmtudResult(
                    pathMtu = state.selectedPreset.defaultPathMtu,
                    source = "Profil-Preset (${state.selectedPreset.label})",
                    icmpSucceeded = false,
                    probeSteps = listOf("Voreingestellte Pfad-MTU: ${state.selectedPreset.defaultPathMtu} B")
                )
            }

            val audit = parsedConfig?.let { cfg ->
                MtuOptimizerEngine.auditAndOptimize(
                    config = cfg,
                    preset = state.selectedPreset,
                    overheadMode = state.selectedOverheadMode,
                    measuredPathMtu = pmtud.pathMtu,
                    measurementSource = pmtud.source
                )
            }

            _uiState.update {
                it.copy(
                    isAnalyzing = false,
                    pmtudResult = pmtud,
                    auditResult = audit
                )
            }

            if (audit != null) {
                DiagnosticLogger.ok(
                    "Analyse abgeschlossen: Score ${audit.qualityScore}/100 → Ziel ${audit.projectedScore}/100 | Empfohlene MTU: ${audit.formula.finalRecommendedMtu} B."
                )
            } else {
                val calc = MtuOptimizerEngine.calculateWireGuardMtu(
                    pmtud.pathMtu,
                    state.selectedOverheadMode,
                    state.selectedPreset
                )
                DiagnosticLogger.ok("PMTUD-Messung abgeschlossen: Pfad-MTU ${pmtud.pathMtu} B → Optimale WG-MTU $calc B.")
            }
        }
    }

    fun applyScientificOptimization() {
        val state = _uiState.value
        val profile = state.selectedProfile ?: return
        val audit = state.auditResult ?: return

        val optimizedText = audit.optimizedConfig.toConfigText()
        val updatedProfile = profile.copy(
            rawConfig = optimizedText,
            backupConfig = profile.rawConfig, // Automatic encrypted backup before overwrite
            lastOptimizedAtMillis = System.currentTimeMillis(),
            lastAuditScore = audit.projectedScore
        )

        val updatedList = state.profiles.map { if (it.id == profile.id) updatedProfile else it }
        storage.saveProfiles(updatedList)
        _uiState.update { it.copy(profiles = updatedList) }

        DiagnosticLogger.ok(
            "Wissenschaftliche Optimierung auf '${profile.name}' angewendet (MTU=${audit.formula.finalRecommendedMtu} B, Keepalive=${audit.optimizedConfig.peer.persistentKeepalive} s). Verschlüsseltes Backup angelegt."
        )
        recomputeQuickAudit()
        postMessage("Optimierung gespeichert & Backup angelegt.")

        // If this tunnel is currently active, seamlessly apply by restarting it
        if (vpnState.value.activeProfileId == profile.id &&
            vpnState.value.connectionState == VpnConnectionState.CONNECTED
        ) {
            restartTunnel()
        }
    }

    fun restoreProfileBackup() {
        val state = _uiState.value
        val profile = state.selectedProfile ?: return
        val backup = profile.backupConfig ?: return

        val restored = profile.copy(
            rawConfig = backup,
            backupConfig = null
        )
        val updatedList = state.profiles.map { if (it.id == profile.id) restored else it }
        storage.saveProfiles(updatedList)
        _uiState.update { it.copy(profiles = updatedList) }

        DiagnosticLogger.warn("Backup für '${profile.name}' wiederhergestellt.")
        recomputeQuickAudit()
        postMessage("Vorherige Konfiguration wiederhergestellt.")
    }

    /**
     * Explicit user-initiated IP check only (Zero-Phone-Home guarantee).
     */
    fun triggerExplicitIpTelemetryCheck() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingIp = true, lastIpError = null) }
            when (val res = ZeroPhoneHomeGuard.checkPublicIpOnUserRequest(userInitiated = true)) {
                is IpCheckResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isCheckingIp = false,
                            lastPublicIp = res.publicIp,
                            lastIpLatencyMs = res.latencyMs,
                            lastIpError = null
                        )
                    }
                }
                is IpCheckResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingIp = false,
                            lastIpError = res.message
                        )
                    }
                }
            }
        }
    }

    fun openBatteryOptimizationSettings() {
        DiagnosticLogger.info("Öffne Android Akku-Optimierung / Anti-Doze Einstellungen …")
        val ok = telemetryCollector.openBatteryOptimizationSettings()
        if (!ok) {
            postMessage("Android-Akku-Einstellungen konnten nicht direkt geöffnet werden.")
        }
    }

    fun openVpnSettings() {
        DiagnosticLogger.info("Öffne native Android VPN-Einstellungen (Always-On / Kill-Switch) …")
        val ok = telemetryCollector.openAndroidVpnSettings()
        if (!ok) {
            postMessage("Android VPN-Einstellungen konnten nicht geöffnet werden.")
        }
    }

    fun copyAnonymizedLogToClipboard() {
        val text = DiagnosticLogger.exportAnonymizedLog()
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("NetMax Pro Log (Anonymisiert)", text))
        postMessage("Anonymisiertes Log (${KeyRedactor.REDACTED_PLACEHOLDER}) kopiert.")
    }

    fun clearDiagnosticConsole() {
        DiagnosticLogger.clear()
    }

    // --- Event Horizon AI DNS-Blackhole Actions (100 % Offline / Local Proxy) ---

    fun toggleEventHorizonProxy() {
        if (EventHorizonEngine.state.value.isProxyRunning) {
            EventHorizonEngine.stopLocalDnsProxy()
            postMessage("Event Horizon DNS-Proxy gestoppt.")
        } else {
            EventHorizonEngine.startLocalDnsProxy()
            postMessage("Event Horizon DNS-Proxy gestartet (127.0.0.1).")
        }
    }

    fun setBlackholeMode(mode: BlackholeMode) {
        EventHorizonEngine.setMode(mode)
    }

    fun setBlackholeUpstream(upstream: DohUpstream) {
        EventHorizonEngine.setUpstream(upstream)
    }

    fun setWireGuardKillSwitchArmed(armed: Boolean) {
        EventHorizonEngine.setWireGuardDropKillSwitchArmed(armed)
    }

    fun pauseBlackholeFiveMinutes() {
        EventHorizonEngine.pauseForFiveMinutes()
        postMessage("DNS-Blackhole für 5 Minuten pausiert.")
    }

    fun resumeBlackhole() {
        EventHorizonEngine.resumeImmediately()
        postMessage("DNS-Blackhole wieder aktiv.")
    }

    fun testDomainInBlackhole(domain: String, simulatedCnameChain: List<String> = emptyList()) {
        val trimmed = domain.trim()
        if (trimmed.isEmpty()) {
            postMessage("Bitte eine Domain zum Prüfen eingeben.")
            return
        }
        val entry = EventHorizonEngine.evaluateDomainOffline(
            rawDomain = trimmed,
            simulatedCnameChain = simulatedCnameChain
        )
        postMessage("${entry.decision.badge}: ${entry.domain} (${entry.latencyMicros} µs)")
    }

    fun whitelistBlackholeDomain(domain: String) {
        EventHorizonEngine.addUserWhitelist(domain)
        postMessage("'$domain' auf Whitelist gerettet.")
    }

    fun blacklistBlackholeDomain(domain: String) {
        EventHorizonEngine.addUserBlacklist(domain)
        postMessage("'$domain' dauerhaft ins Blackhole blockiert.")
    }

    fun clearBlackholeFeed() {
        EventHorizonEngine.clearRecentEvents()
        postMessage("Live-DNS-Feed (RAM) gelöscht.")
    }

    private fun recomputeQuickAudit() {
        val state = _uiState.value
        val profile = state.selectedProfile
        if (profile == null) {
            _uiState.update { it.copy(auditResult = null) }
            return
        }
        val parsed = WireGuardConfigParser.parse(profile.rawConfig) as? ParseResult.Success ?: return
        val audit = MtuOptimizerEngine.auditAndOptimize(
            config = parsed.config,
            preset = state.selectedPreset,
            overheadMode = state.selectedOverheadMode,
            measuredPathMtu = state.pmtudResult?.pathMtu,
            measurementSource = state.pmtudResult?.source
        )
        _uiState.update { it.copy(auditResult = audit) }
    }

    private fun postMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }
}
