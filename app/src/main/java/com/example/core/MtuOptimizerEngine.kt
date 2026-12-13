// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.NetworkInterface

enum class NetworkPreset(
    val label: String,
    val shortLabel: String,
    val description: String,
    val defaultPathMtu: Int,
    val recommendedCeilingMtu: Int
) {
    AUTO_PMTUD(
        label = "Auto-PMTUD (Messung)",
        shortLabel = "Auto-PMTUD",
        description = "Misst die echte Path-MTU per ICMP DF-Flag mit Interface-Fallback.",
        defaultPathMtu = 1500,
        recommendedCeilingMtu = 1420
    ),
    MOBILE_5G_LTE(
        label = "Mobilfunk 5G/LTE",
        shortLabel = "5G / LTE",
        description = "Optimiert gegen 464XLAT/CLAT, CGNAT & Carrier-Fragmentierung (1280–1360 B).",
        defaultPathMtu = 1420,
        recommendedCeilingMtu = 1360
    ),
    HOME_WIFI_PPPOE(
        label = "Heim-WLAN / PPPoE",
        shortLabel = "WLAN / PPPoE",
        description = "Berücksichtigt 8 B PPPoE-Overhead bei DSL/FRITZ!Box (1412 B).",
        defaultPathMtu = 1492,
        recommendedCeilingMtu = 1412
    ),
    ETHERNET_STANDARD(
        label = "Ethernet / Glasfaser",
        shortLabel = "Standard",
        description = "Volle 1500 B Path-MTU ohne PPPoE-Kapselung (1420 B).",
        defaultPathMtu = 1500,
        recommendedCeilingMtu = 1420
    )
}

enum class OverheadMode(
    val label: String,
    val ipHeaderBytes: Int,
    val udpHeaderBytes: Int = 8,
    val wgHeaderBytes: Int = 32
) {
    IPV4_ONLY("IPv4 (60 B Overhead)", ipHeaderBytes = 20),
    DUAL_STACK_IPV6("Dual-Stack / IPv6-Reserve (80 B Overhead)", ipHeaderBytes = 40);

    val totalOverheadBytes: Int get() = ipHeaderBytes + udpHeaderBytes + wgHeaderBytes
}

enum class AuditSeverity { OK, WARNING, CRITICAL }

data class AuditFinding(
    val id: String,
    val title: String,
    val detail: String,
    val severity: AuditSeverity,
    val pointsEarned: Int,
    val maxPoints: Int
)

data class MtuFormulaBreakdown(
    val measuredPathMtu: Int,
    val measurementSource: String,
    val overheadMode: OverheadMode,
    val ipHeaderBytes: Int,
    val udpHeaderBytes: Int,
    val wgHeaderBytes: Int,
    val totalOverheadBytes: Int,
    val calculatedMtu: Int,
    val finalRecommendedMtu: Int
) {
    fun formulaLine(): String =
        "$measuredPathMtu B (Path-MTU) − $totalOverheadBytes B (${ipHeaderBytes}B IP + ${udpHeaderBytes}B UDP + ${wgHeaderBytes}B WG) = $finalRecommendedMtu B"
}

data class PmtudResult(
    val pathMtu: Int,
    val source: String,
    val icmpSucceeded: Boolean,
    val probeSteps: List<String>
)

data class OptimizationAuditResult(
    val qualityScore: Int,
    val projectedScore: Int,
    val findings: List<AuditFinding>,
    val formula: MtuFormulaBreakdown,
    val originalConfig: WireGuardConfig,
    val optimizedConfig: WireGuardConfig,
    val redactedDiff: List<ConfigDiffLine>,
    val hasChanges: Boolean
)

/**
 * Scientific WireGuard MTU calculator, real Path-MTU Discovery (PMTUD) probe,
 * and protocol/CGNAT/DNS/security auditor tailored for Android mobile & Wi-Fi networks.
 */
object MtuOptimizerEngine {

    const val MIN_IPV6_SAFE_MTU = 1280
    const val MAX_WG_MTU = 1440
    const val RECOMMENDED_CGNAT_KEEPALIVE = 25
    private const val ICMP_IPV4_HEADER = 28 // 20B IPv4 + 8B ICMP

    private val safeHostRegex = Regex("""^[a-zA-Z0-9.\-:]{1,253}$""")

    /**
     * Pure deterministic WireGuard MTU calculation from Path-MTU and OverheadMode.
     */
    fun calculateWireGuardMtu(
        pathMtu: Int,
        overheadMode: OverheadMode,
        preset: NetworkPreset = NetworkPreset.AUTO_PMTUD
    ): Int {
        val rawMtu = pathMtu - overheadMode.totalOverheadBytes
        val capped = when (preset) {
            NetworkPreset.MOBILE_5G_LTE -> minOf(rawMtu, preset.recommendedCeilingMtu)
            NetworkPreset.HOME_WIFI_PPPOE -> minOf(rawMtu, preset.recommendedCeilingMtu)
            NetworkPreset.ETHERNET_STANDARD -> minOf(rawMtu, preset.recommendedCeilingMtu)
            NetworkPreset.AUTO_PMTUD -> rawMtu
        }
        return capped.coerceIn(MIN_IPV6_SAFE_MTU, MAX_WG_MTU)
    }

    /**
     * Executes real Path-MTU Discovery via Android's `ping -M do -c 1 -W 2 -s <payload> <host>`
     * using ProcessBuilder (argument list only, no shell interpolation).
     * Falls back cleanly to active Android interface MTU if carrier/OS blocks ICMP DF probes.
     */
    suspend fun measurePathMtu(
        targetHost: String,
        fallbackInterfaceMtu: Int? = null,
        onProbeLog: (String) -> Unit = {}
    ): PmtudResult = withContext(Dispatchers.IO) {
        val sanitizedHost = targetHost.trim()
        val probeSteps = mutableListOf<String>()

        if (sanitizedHost.isNotEmpty() && safeHostRegex.matches(sanitizedHost) && !sanitizedHost.startsWith("-")) {
            onProbeLog("PMTUD: Starte ICMP DF-Flag-Messung gegen $sanitizedHost …")
            val lowPayload = 1252 // 1252 + 28 = 1280 B
            val highPayload = 1472 // 1472 + 28 = 1500 B

            // Quick reachability test with minimal safe payload first
            if (runDfPingProbe(sanitizedHost, lowPayload)) {
                var low = lowPayload
                var high = highPayload
                var bestPayload = lowPayload
                probeSteps.add("Payload $lowPayload B (MTU ${lowPayload + ICMP_IPV4_HEADER} B): OK")

                // Binary search (max ~8 probes)
                while (low <= high) {
                    val mid = (low + high) / 2
                    val ok = runDfPingProbe(sanitizedHost, mid)
                    val candidateMtu = mid + ICMP_IPV4_HEADER
                    val status = if (ok) "OK" else "Fragmentierung/Timeout"
                    val msg = "Payload $mid B (MTU $candidateMtu B): $status"
                    probeSteps.add(msg)
                    onProbeLog("PMTUD: $msg")
                    if (ok) {
                        bestPayload = mid
                        low = mid + 1
                    } else {
                        high = mid - 1
                    }
                }
                val discoveredMtu = (bestPayload + ICMP_IPV4_HEADER).coerceIn(MIN_IPV6_SAFE_MTU, 1500)
                return@withContext PmtudResult(
                    pathMtu = discoveredMtu,
                    source = "ICMP PMTUD (-M do) → $sanitizedHost",
                    icmpSucceeded = true,
                    probeSteps = probeSteps
                )
            } else {
                probeSteps.add("ICMP DF-Probe blockiert oder Ziel nicht per ICMP erreichbar – nutze Interface-MTU-Fallback.")
                onProbeLog("PMTUD: ICMP DF-Probe nicht beantwortet – wechsle auf Interface-MTU-Fallback.")
            }
        }

        val detectedIfaceMtu = fallbackInterfaceMtu
            ?.takeIf { it in MIN_IPV6_SAFE_MTU..1500 }
            ?: detectLocalInterfaceMtu()
            ?: 1420

        probeSteps.add("Lokale Interface-MTU erkannt: $detectedIfaceMtu B")
        PmtudResult(
            pathMtu = detectedIfaceMtu,
            source = "Android-Interface-Fallback (LinkProperties / NetworkInterface)",
            icmpSucceeded = false,
            probeSteps = probeSteps
        )
    }

    private fun runDfPingProbe(host: String, payloadBytes: Int): Boolean {
        return try {
            val process = ProcessBuilder(
                "ping", "-M", "do", "-c", "1", "-W", "2", "-s", payloadBytes.toString(), host
            )
                .redirectErrorStream(true)
                .start()
            val exitCode = process.waitFor()
            process.destroy()
            exitCode == 0
        } catch (_: Exception) {
            false
        }
    }

    private fun detectLocalInterfaceMtu(): Int? {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            interfaces
                .filter { it.isUp && !it.isLoopback && !it.name.startsWith("tun") && !it.name.startsWith("wg") }
                .mapNotNull { runCatching { it.mtu }.getOrNull() }
                .firstOrNull { it in MIN_IPV6_SAFE_MTU..1500 }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Performs the complete scientific audit on a WireGuard configuration and produces
     * a transparent Before/After proposal with a 0–100 quality score.
     */
    fun auditAndOptimize(
        config: WireGuardConfig,
        preset: NetworkPreset,
        overheadMode: OverheadMode,
        measuredPathMtu: Int? = null,
        measurementSource: String? = null
    ): OptimizationAuditResult {
        val effectivePathMtu = when {
            preset == NetworkPreset.AUTO_PMTUD && measuredPathMtu != null -> measuredPathMtu
            preset == NetworkPreset.MOBILE_5G_LTE && measuredPathMtu != null ->
                minOf(measuredPathMtu, preset.defaultPathMtu)
            else -> preset.defaultPathMtu
        }.coerceIn(MIN_IPV6_SAFE_MTU, 1500)

        val calculatedRaw = (effectivePathMtu - overheadMode.totalOverheadBytes)
            .coerceIn(MIN_IPV6_SAFE_MTU, MAX_WG_MTU)
        val recommendedMtu = calculateWireGuardMtu(effectivePathMtu, overheadMode, preset)

        val formula = MtuFormulaBreakdown(
            measuredPathMtu = effectivePathMtu,
            measurementSource = measurementSource ?: "Preset: ${preset.label}",
            overheadMode = overheadMode,
            ipHeaderBytes = overheadMode.ipHeaderBytes,
            udpHeaderBytes = overheadMode.udpHeaderBytes,
            wgHeaderBytes = overheadMode.wgHeaderBytes,
            totalOverheadBytes = overheadMode.totalOverheadBytes,
            calculatedMtu = calculatedRaw,
            finalRecommendedMtu = recommendedMtu
        )

        val findings = evaluateFindings(config, recommendedMtu, preset)
        val currentScore = findings.sumOf { it.pointsEarned }.coerceIn(0, 100)

        // Build scientifically optimized config without mutating cryptographic keys
        val cleanedDns = optimizeDnsList(config)
        val optimizedKeepalive = when {
            config.peer.persistentKeepalive == null || config.peer.persistentKeepalive == 0 -> RECOMMENDED_CGNAT_KEEPALIVE
            config.peer.persistentKeepalive > 30 -> RECOMMENDED_CGNAT_KEEPALIVE
            else -> config.peer.persistentKeepalive
        }

        val optimizedConfig = config.copy(
            iface = config.iface.copy(
                mtu = recommendedMtu,
                dnsServers = cleanedDns
            ),
            peer = config.peer.copy(
                persistentKeepalive = optimizedKeepalive
            )
        )

        val projectedFindings = evaluateFindings(optimizedConfig, recommendedMtu, preset)
        val projectedScore = projectedFindings.sumOf { it.pointsEarned }.coerceIn(0, 100)
        val redactedDiff = WireGuardConfigParser.computeRedactedDiff(config, optimizedConfig)
        val hasChanges = redactedDiff.any { it.type != DiffLineType.UNCHANGED }

        return OptimizationAuditResult(
            qualityScore = currentScore,
            projectedScore = projectedScore,
            findings = findings,
            formula = formula,
            originalConfig = config,
            optimizedConfig = optimizedConfig,
            redactedDiff = redactedDiff,
            hasChanges = hasChanges
        )
    }

    private fun evaluateFindings(
        config: WireGuardConfig,
        recommendedMtu: Int,
        preset: NetworkPreset
    ): List<AuditFinding> {
        val findings = mutableListOf<AuditFinding>()

        // 1. MTU Audit (30 pts)
        val currentMtu = config.iface.mtu
        val mtuFinding = when {
            currentMtu == null -> AuditFinding(
                id = "mtu",
                title = "MTU nicht explizit gesetzt",
                detail = "Ohne MTU nutzt WireGuard 1420 B – auf 5G/LTE (CGNAT/CLAT) oder DSL-PPPoE drohen Paketverluste und Hänger. Empfohlen: $recommendedMtu B.",
                severity = AuditSeverity.WARNING,
                pointsEarned = 10,
                maxPoints = 30
            )
            currentMtu > recommendedMtu -> AuditFinding(
                id = "mtu",
                title = "MTU zu hoch ($currentMtu B > $recommendedMtu B)",
                detail = "Pakete überschreiten die ermittelte Pfad-MTU für ${preset.shortLabel} und werden fragmentiert oder verworfen.",
                severity = AuditSeverity.CRITICAL,
                pointsEarned = 5,
                maxPoints = 30
            )
            currentMtu < MIN_IPV6_SAFE_MTU -> AuditFinding(
                id = "mtu",
                title = "MTU unter IPv6-Minimum ($currentMtu B)",
                detail = "RFC 8200 verlangt mindestens 1280 B. Empfohlen: $recommendedMtu B.",
                severity = AuditSeverity.CRITICAL,
                pointsEarned = 8,
                maxPoints = 30
            )
            kotlin.math.abs(currentMtu - recommendedMtu) <= 20 -> AuditFinding(
                id = "mtu",
                title = "MTU optimal abgestimmt ($currentMtu B)",
                detail = "Liegt sauber im Zielbereich ($recommendedMtu B) ohne Fragmentierungsrisiko.",
                severity = AuditSeverity.OK,
                pointsEarned = 30,
                maxPoints = 30
            )
            else -> AuditFinding(
                id = "mtu",
                title = "MTU konservativ ($currentMtu B vs. $recommendedMtu B)",
                detail = "Funktioniert stabil, verschenkt jedoch etwas Nutzdaten-Effizienz.",
                severity = AuditSeverity.OK,
                pointsEarned = 24,
                maxPoints = 30
            )
        }
        findings.add(mtuFinding)

        // 2. CGNAT PersistentKeepalive Audit (25 pts)
        val ka = config.peer.persistentKeepalive
        val kaFinding = when {
            ka == null || ka == 0 -> AuditFinding(
                id = "keepalive",
                title = "Kein PersistentKeepalive (CGNAT-Risiko)",
                detail = "Mobilfunk-CGNAT schließt inaktive UDP-Mappings oft nach 30–60 s. Empfehlung: 25 s.",
                severity = AuditSeverity.WARNING,
                pointsEarned = 5,
                maxPoints = 25
            )
            ka in 15..25 -> AuditFinding(
                id = "keepalive",
                title = "PersistentKeepalive optimal (${ka} s)",
                detail = "Hält NAT-/CGNAT-Mappings im Mobilfunk und WLAN zuverlässig offen.",
                severity = AuditSeverity.OK,
                pointsEarned = 25,
                maxPoints = 25
            )
            ka < 15 -> AuditFinding(
                id = "keepalive",
                title = "PersistentKeepalive sehr aggressiv (${ka} s)",
                detail = "Weckt das Mobilfunk-Modem häufiger und erhöht den Akkuverbrauch. Ideal sind 25 s.",
                severity = AuditSeverity.WARNING,
                pointsEarned = 18,
                maxPoints = 25
            )
            else -> AuditFinding(
                id = "keepalive",
                title = "PersistentKeepalive zu lang (${ka} s)",
                detail = "Werte > 25 s reichen bei strengen Mobilfunk-CGNAT-Routern oft nicht aus.",
                severity = AuditSeverity.WARNING,
                pointsEarned = 14,
                maxPoints = 25
            )
        }
        findings.add(kaFinding)

        // 3. Post-Quantum PresharedKey Audit (15 pts)
        val hasPsk = !config.peer.presharedKey.isNullOrBlank()
        findings.add(
            if (hasPsk) {
                AuditFinding(
                    id = "psk",
                    title = "PresharedKey aktiv (Post-Quantum-Schutz)",
                    detail = "Zusätzliche symmetrische 256-Bit-Schicht schützt gegen zukünftige Quantenangriffe.",
                    severity = AuditSeverity.OK,
                    pointsEarned = 15,
                    maxPoints = 15
                )
            } else {
                AuditFinding(
                    id = "psk",
                    title = "Kein PresharedKey hinterlegt",
                    detail = "Optional, aber empfohlen für Post-Quantum-Resistenz (muss serverseitig z. B. in der FRITZ!Box mitkonfiguriert sein).",
                    severity = AuditSeverity.WARNING,
                    pointsEarned = 8,
                    maxPoints = 15
                )
            }
        )

        // 4. DNS & IPv6 Timeout/Leak Audit (15 pts)
        val dns = config.iface.dnsServers
        val hasIpv6DnsWithoutIpv6Tunnel = config.hasIpv6Dns() && !config.isDualStack()
        val dnsFinding = when {
            dns.isEmpty() && config.isFullTunnelIpv4() -> AuditFinding(
                id = "dns",
                title = "Kein Tunnel-DNS gesetzt (DNS-Leak-Risiko)",
                detail = "Bei Full-Tunnel ohne DNS-Eintrag können Anfragen über den Mobilfunk-Provider auflösen.",
                severity = AuditSeverity.WARNING,
                pointsEarned = 5,
                maxPoints = 15
            )
            hasIpv6DnsWithoutIpv6Tunnel -> AuditFinding(
                id = "dns",
                title = "IPv6-DNS in IPv4-Only-Tunnel erkannt",
                detail = "IPv6-DNS-Server ohne IPv6-Route verursachen auf Android 5-Sekunden-Timeouts pro Seitenaufruf. Optimizer entfernt inkompatible IPv6-DNS-Einträge.",
                severity = AuditSeverity.CRITICAL,
                pointsEarned = 3,
                maxPoints = 15
            )
            else -> AuditFinding(
                id = "dns",
                title = "DNS sauber konfiguriert (${dns.size} Server)",
                detail = "Keine offensichtlichen IPv6-DNS-Timeout- oder Konfigurationskonflikte erkannt.",
                severity = AuditSeverity.OK,
                pointsEarned = 15,
                maxPoints = 15
            )
        }
        findings.add(dnsFinding)

        // 5. AllowedIPs / Routing Audit (15 pts)
        val routingFinding = when {
            config.isFullTunnelIpv4() && config.isFullTunnelIpv6() -> AuditFinding(
                id = "routing",
                title = "Full-Tunnel Dual-Stack (IPv4 + IPv6)",
                detail = "Gesamter Verkehr (0.0.0.0/0 & ::/0) läuft geschützt durch den WireGuard-Tunnel.",
                severity = AuditSeverity.OK,
                pointsEarned = 15,
                maxPoints = 15
            )
            config.isFullTunnelIpv4() && !config.isFullTunnelIpv6() -> AuditFinding(
                id = "routing",
                title = "IPv4-Full-Tunnel (IPv6-Bypass beachten)",
                detail = "0.0.0.0/0 ist aktiv, aber ::/0 fehlt. Im Dual-Stack-Mobilfunk könnte IPv6-Traffic am Tunnel vorbeilaufen.",
                severity = AuditSeverity.WARNING,
                pointsEarned = 11,
                maxPoints = 15
            )
            else -> AuditFinding(
                id = "routing",
                title = "Split-Tunnel (${config.peer.allowedIps.joinToString(", ")})",
                detail = "Nur definierte Zielnetze (z. B. Heimnetz / FRITZ!Box) werden getunnelt; reguläres Internet läuft direkt.",
                severity = AuditSeverity.OK,
                pointsEarned = 14,
                maxPoints = 15
            )
        }
        findings.add(routingFinding)

        return findings
    }

    private fun optimizeDnsList(config: WireGuardConfig): List<String> {
        val currentDns = config.iface.dnsServers
        if (currentDns.isEmpty()) return emptyList()
        // If tunnel is IPv4-only, strip unreachable IPv6 DNS servers to prevent 5s mobile DNS stalls
        if (!config.isDualStack() && config.hasIpv6Dns()) {
            val ipv4Only = currentDns.filterNot { it.contains(":") }
            if (ipv4Only.isNotEmpty()) return ipv4Only
        }
        return currentDns
    }
}
