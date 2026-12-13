// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.core

import java.util.UUID

data class WireGuardInterface(
    val privateKey: String = "",
    val addresses: List<String> = emptyList(),
    val dnsServers: List<String> = emptyList(),
    val mtu: Int? = null,
    val listenPort: Int? = null,
    val extraDirectives: Map<String, String> = emptyMap()
)

data class WireGuardPeer(
    val publicKey: String = "",
    val presharedKey: String? = null,
    val endpoint: String = "",
    val allowedIps: List<String> = emptyList(),
    val persistentKeepalive: Int? = null,
    val extraDirectives: Map<String, String> = emptyMap()
)

data class WireGuardConfig(
    val iface: WireGuardInterface,
    val peer: WireGuardPeer
) {
    fun hasIpv6Address(): Boolean = iface.addresses.any { it.contains(":") }

    fun hasIpv6AllowedIps(): Boolean = peer.allowedIps.any { it.contains(":") }

    fun hasIpv6Dns(): Boolean = iface.dnsServers.any { it.contains(":") }

    fun isFullTunnelIpv4(): Boolean = peer.allowedIps.any { it.trim() == "0.0.0.0/0" }

    fun isFullTunnelIpv6(): Boolean = peer.allowedIps.any { it.trim() == "::/0" }

    fun isDualStack(): Boolean = hasIpv6Address() || hasIpv6AllowedIps()

    fun endpointHost(): String {
        val ep = peer.endpoint.trim()
        if (ep.isEmpty()) return ""
        return if (ep.startsWith("[")) {
            ep.substringAfter("[").substringBefore("]")
        } else {
            ep.substringBeforeLast(":")
        }
    }

    fun toConfigText(): String = buildString {
        appendLine("[Interface]")
        appendLine("PrivateKey = ${iface.privateKey}")
        if (iface.addresses.isNotEmpty()) {
            appendLine("Address = ${iface.addresses.joinToString(", ")}")
        }
        if (iface.dnsServers.isNotEmpty()) {
            appendLine("DNS = ${iface.dnsServers.joinToString(", ")}")
        }
        iface.listenPort?.let { appendLine("ListenPort = $it") }
        iface.mtu?.let { appendLine("MTU = $it") }
        iface.extraDirectives.forEach { (k, v) -> appendLine("$k = $v") }
        appendLine()
        appendLine("[Peer]")
        appendLine("PublicKey = ${peer.publicKey}")
        if (!peer.presharedKey.isNullOrBlank()) {
            appendLine("PresharedKey = ${peer.presharedKey}")
        }
        if (peer.endpoint.isNotBlank()) {
            appendLine("Endpoint = ${peer.endpoint}")
        }
        if (peer.allowedIps.isNotEmpty()) {
            appendLine("AllowedIPs = ${peer.allowedIps.joinToString(", ")}")
        }
        peer.persistentKeepalive?.let { appendLine("PersistentKeepalive = $it") }
        peer.extraDirectives.forEach { (k, v) -> appendLine("$k = $v") }
    }.trimEnd()

    fun toRedactedConfigText(): String = KeyRedactor.redact(toConfigText())
}

data class WireGuardProfile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val rawConfig: String,
    val backupConfig: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val lastOptimizedAtMillis: Long? = null,
    val lastAuditScore: Int? = null
) {
    fun redactedPreview(): String = KeyRedactor.redact(rawConfig)
}

enum class DiffLineType { UNCHANGED, ADDED, REMOVED }

data class ConfigDiffLine(
    val type: DiffLineType,
    val text: String
)

sealed class ParseResult {
    data class Success(val config: WireGuardConfig) : ParseResult()
    data class Failure(val errorMessage: String) : ParseResult()
}

object WireGuardConfigParser {

    fun parse(rawText: String): ParseResult {
        val lines = rawText.lines()
        var currentSection: String? = null

        var privateKey = ""
        val addresses = mutableListOf<String>()
        val dnsServers = mutableListOf<String>()
        var mtu: Int? = null
        var listenPort: Int? = null
        val ifaceExtras = linkedMapOf<String, String>()

        var publicKey = ""
        var presharedKey: String? = null
        var endpoint = ""
        val allowedIps = mutableListOf<String>()
        var persistentKeepalive: Int? = null
        val peerExtras = linkedMapOf<String, String>()

        for (rawLine in lines) {
            val cleaned = rawLine.substringBefore("#").substringBefore(";").trim()
            if (cleaned.isEmpty()) continue

            if (cleaned.startsWith("[") && cleaned.endsWith("]")) {
                currentSection = cleaned.substring(1, cleaned.length - 1).trim().lowercase()
                continue
            }

            val sepIndex = cleaned.indexOf('=')
            if (sepIndex <= 0) continue

            val key = cleaned.substring(0, sepIndex).trim()
            val value = cleaned.substring(sepIndex + 1).trim()
            if (value.isEmpty()) continue

            when (currentSection) {
                "interface" -> when (key.lowercase()) {
                    "privatekey" -> privateKey = value
                    "address" -> addresses.addAll(splitCsv(value))
                    "dns" -> dnsServers.addAll(splitCsv(value))
                    "mtu" -> {
                        val parsed = value.toIntOrNull()
                            ?: return ParseResult.Failure("Ungültiger MTU-Wert: $value")
                        if (parsed !in 576..9000) {
                            return ParseResult.Failure("MTU außerhalb des gültigen Bereichs (576–9000): $parsed")
                        }
                        mtu = parsed
                    }
                    "listenport" -> {
                        val parsed = value.toIntOrNull()
                            ?: return ParseResult.Failure("Ungültiger ListenPort: $value")
                        if (parsed !in 1..65535) {
                            return ParseResult.Failure("ListenPort außerhalb 1–65535: $parsed")
                        }
                        listenPort = parsed
                    }
                    else -> ifaceExtras[key] = value
                }

                "peer" -> when (key.lowercase()) {
                    "publickey" -> publicKey = value
                    "presharedkey" -> presharedKey = value
                    "endpoint" -> endpoint = value
                    "allowedips" -> allowedIps.addAll(splitCsv(value))
                    "persistentkeepalive" -> {
                        val parsed = value.toIntOrNull()
                            ?: return ParseResult.Failure("Ungültiges PersistentKeepalive: $value")
                        if (parsed !in 0..65535) {
                            return ParseResult.Failure("PersistentKeepalive außerhalb 0–65535: $parsed")
                        }
                        persistentKeepalive = parsed
                    }
                    else -> peerExtras[key] = value
                }
            }
        }

        if (privateKey.isBlank()) {
            return ParseResult.Failure("Fehlender PrivateKey im [Interface]-Abschnitt.")
        }
        if (addresses.isEmpty()) {
            return ParseResult.Failure("Fehlende Address-Angabe im [Interface]-Abschnitt.")
        }
        if (publicKey.isBlank()) {
            return ParseResult.Failure("Fehlender PublicKey im [Peer]-Abschnitt.")
        }
        if (allowedIps.isEmpty()) {
            return ParseResult.Failure("Fehlende AllowedIPs im [Peer]-Abschnitt.")
        }

        return ParseResult.Success(
            WireGuardConfig(
                iface = WireGuardInterface(
                    privateKey = privateKey,
                    addresses = addresses.distinct(),
                    dnsServers = dnsServers.distinct(),
                    mtu = mtu,
                    listenPort = listenPort,
                    extraDirectives = ifaceExtras
                ),
                peer = WireGuardPeer(
                    publicKey = publicKey,
                    presharedKey = presharedKey,
                    endpoint = endpoint,
                    allowedIps = allowedIps.distinct(),
                    persistentKeepalive = persistentKeepalive,
                    extraDirectives = peerExtras
                )
            )
        )
    }

    /**
     * Generates a strictly redacted line-by-line Vorher/Nachher diff between two configs.
     */
    fun computeRedactedDiff(before: WireGuardConfig, after: WireGuardConfig): List<ConfigDiffLine> {
        val oldLines = before.toRedactedConfigText().lines()
        val newLines = after.toRedactedConfigText().lines()
        val result = mutableListOf<ConfigDiffLine>()

        val oldSet = oldLines.toSet()
        val newSet = newLines.toSet()

        var i = 0
        var j = 0
        while (i < oldLines.size || j < newLines.size) {
            val oldLine = oldLines.getOrNull(i)
            val newLine = newLines.getOrNull(j)
            when {
                oldLine == newLine && oldLine != null -> {
                    result.add(ConfigDiffLine(DiffLineType.UNCHANGED, KeyRedactor.redactLine(oldLine)))
                    i++
                    j++
                }
                oldLine != null && oldLine !in newSet -> {
                    result.add(ConfigDiffLine(DiffLineType.REMOVED, KeyRedactor.redactLine(oldLine)))
                    i++
                }
                newLine != null && newLine !in oldSet -> {
                    result.add(ConfigDiffLine(DiffLineType.ADDED, KeyRedactor.redactLine(newLine)))
                    j++
                }
                oldLine != null -> {
                    result.add(ConfigDiffLine(DiffLineType.REMOVED, KeyRedactor.redactLine(oldLine)))
                    i++
                }
                newLine != null -> {
                    result.add(ConfigDiffLine(DiffLineType.ADDED, KeyRedactor.redactLine(newLine)))
                    j++
                }
            }
        }
        return result
    }

    private fun splitCsv(value: String): List<String> =
        value.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
