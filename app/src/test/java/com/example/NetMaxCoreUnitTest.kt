// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example

import com.example.core.AuditSeverity
import com.example.core.DiagnosticLogger
import com.example.core.DiffLineType
import com.example.core.IpCheckResult
import com.example.core.KeyRedactor
import com.example.core.MtuOptimizerEngine
import com.example.core.NetworkPreset
import com.example.core.OverheadMode
import com.example.core.ParseResult
import com.example.core.WireGuardConfigParser
import com.example.core.ZeroPhoneHomeGuard
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetMaxCoreUnitTest {

    // Synthetic 44-char valid-looking Base64 test keys (not real credentials)
    private val samplePrivateKey = "yAnz5TF+lXXJte14tji3zlMNq+hd2rYUIgJBgB3fBmk="
    private val samplePublicKey = "xTIBA5rboUvnH4htodjb6e697QjLERt1NAB4mZqp8Dg="
    private val samplePresharedKey = "FpCyhws9cxwWoV4xELtfJvjJN+zQVRPISllRWgeopVE="

    private val fritzBoxSampleConfig = """
        # FRITZ!Box WireGuard Export
        [Interface]
        PrivateKey = $samplePrivateKey
        Address = 192.168.178.201/24
        DNS = 192.168.178.1, fd00::1

        [Peer]
        PublicKey = $samplePublicKey
        PresharedKey = $samplePresharedKey
        AllowedIPs = 192.168.178.0/24, 0.0.0.0/0
        Endpoint = fritzbox.example.invalid:51820
    """.trimIndent()

    @Test
    fun `mtu overhead calculation matches exact 60B IPv4 and 80B Dual-Stack formulas`() {
        assertEquals(60, OverheadMode.IPV4_ONLY.totalOverheadBytes)
        assertEquals(80, OverheadMode.DUAL_STACK_IPV6.totalOverheadBytes)

        // Standard 1500 Path-MTU
        assertEquals(1440, MtuOptimizerEngine.calculateWireGuardMtu(1500, OverheadMode.IPV4_ONLY, NetworkPreset.AUTO_PMTUD))
        assertEquals(1420, MtuOptimizerEngine.calculateWireGuardMtu(1500, OverheadMode.DUAL_STACK_IPV6, NetworkPreset.ETHERNET_STANDARD))

        // DSL / PPPoE 1492 Path-MTU -> 1412 B with Dual-Stack 80 B reserve
        assertEquals(1412, MtuOptimizerEngine.calculateWireGuardMtu(1492, OverheadMode.DUAL_STACK_IPV6, NetworkPreset.HOME_WIFI_PPPOE))

        // Mobilfunk 5G/LTE -> stays in 1280..1360 B ceiling
        val mobileMtu = MtuOptimizerEngine.calculateWireGuardMtu(1420, OverheadMode.DUAL_STACK_IPV6, NetworkPreset.MOBILE_5G_LTE)
        assertEquals(1340, mobileMtu)

        // Never goes below RFC 8200 IPv6 minimum 1280 B
        assertEquals(1280, MtuOptimizerEngine.calculateWireGuardMtu(1300, OverheadMode.DUAL_STACK_IPV6, NetworkPreset.MOBILE_5G_LTE))
    }

    @Test
    fun `config parser parses FRITZBox config and rejects invalid configs`() {
        val result = WireGuardConfigParser.parse(fritzBoxSampleConfig)
        assertTrue(result is ParseResult.Success)
        val cfg = (result as ParseResult.Success).config
        assertEquals(samplePrivateKey, cfg.iface.privateKey)
        assertEquals(listOf("192.168.178.201/24"), cfg.iface.addresses)
        assertEquals(listOf("192.168.178.1", "fd00::1"), cfg.iface.dnsServers)
        assertEquals(samplePublicKey, cfg.peer.publicKey)
        assertEquals(samplePresharedKey, cfg.peer.presharedKey)
        assertEquals("fritzbox.example.invalid", cfg.endpointHost())

        // Missing PrivateKey must fail cleanly
        val invalid = WireGuardConfigParser.parse("[Interface]\nAddress = 10.0.0.2/32\n[Peer]\nPublicKey = $samplePublicKey\nAllowedIPs = 0.0.0.0/0")
        assertTrue(invalid is ParseResult.Failure)

        // Out-of-range MTU must fail
        val badMtu = WireGuardConfigParser.parse("$fritzBoxSampleConfig\n[Interface]\nMTU = 200")
        assertTrue(badMtu is ParseResult.Failure)
    }

    @Test
    fun `key redactor strictly masks PrivateKey PresharedKey PublicKey and raw base64 keys`() {
        val redacted = KeyRedactor.redact(fritzBoxSampleConfig)
        assertFalse(redacted.contains(samplePrivateKey))
        assertFalse(redacted.contains(samplePublicKey))
        assertFalse(redacted.contains(samplePresharedKey))
        assertTrue(redacted.contains("PrivateKey = [REDACTED]"))
        assertTrue(redacted.contains("PublicKey = [REDACTED]"))
        assertTrue(redacted.contains("PresharedKey = [REDACTED]"))
        assertFalse(KeyRedactor.containsPotentialKey(redacted))

        // Inline log message containing raw key is also scrubbed
        DiagnosticLogger.clear()
        DiagnosticLogger.info("Debug leak attempt: PrivateKey=$samplePrivateKey key=$samplePublicKey")
        val exportedLog = DiagnosticLogger.exportAnonymizedLog()
        assertFalse(exportedLog.contains(samplePrivateKey))
        assertFalse(exportedLog.contains(samplePublicKey))
        assertTrue(exportedLog.contains("[REDACTED]"))
    }

    @Test
    fun `optimizer audit detects missing MTU keepalive and IPv6 DNS conflict and raises score`() {
        val parsed = (WireGuardConfigParser.parse(fritzBoxSampleConfig) as ParseResult.Success).config
        val audit = MtuOptimizerEngine.auditAndOptimize(
            config = parsed,
            preset = NetworkPreset.MOBILE_5G_LTE,
            overheadMode = OverheadMode.DUAL_STACK_IPV6
        )

        assertTrue(audit.hasChanges)
        assertTrue(audit.projectedScore > audit.qualityScore)
        assertEquals(1340, audit.optimizedConfig.iface.mtu)
        assertEquals(25, audit.optimizedConfig.peer.persistentKeepalive)
        // IPv6 DNS (fd00::1) in IPv4-only tunnel should be flagged as CRITICAL and removed in proposal
        val dnsFinding = audit.findings.firstOrNull { it.id == "dns" }
        assertNotNull(dnsFinding)
        assertEquals(AuditSeverity.CRITICAL, dnsFinding?.severity)
        assertEquals(listOf("192.168.178.1"), audit.optimizedConfig.iface.dnsServers)

        // Verify Vorher/Nachher diff NEVER leaks any keys
        val fullDiffText = audit.redactedDiff.joinToString("\n") { it.text }
        assertFalse(fullDiffText.contains(samplePrivateKey))
        assertFalse(fullDiffText.contains(samplePublicKey))
        assertFalse(fullDiffText.contains(samplePresharedKey))
        assertTrue(audit.redactedDiff.any { it.type == DiffLineType.ADDED && it.text.contains("MTU = 1340") })
        assertTrue(audit.redactedDiff.any { it.type == DiffLineType.ADDED && it.text.contains("PersistentKeepalive = 25") })
    }

    @Test
    fun `zero phone home guard has zero automatic calls and blocks non-user calls`() = runTest {
        ZeroPhoneHomeGuard.resetCountersForTest()
        assertEquals(0, ZeroPhoneHomeGuard.automaticCallsCount.value)
        assertEquals(0, ZeroPhoneHomeGuard.explicitUserCallsCount.value)

        val blocked = ZeroPhoneHomeGuard.checkPublicIpOnUserRequest(userInitiated = false)
        assertTrue(blocked is IpCheckResult.Error)
        assertEquals(0, ZeroPhoneHomeGuard.automaticCallsCount.value)
        assertEquals(0, ZeroPhoneHomeGuard.explicitUserCallsCount.value)
    }
}
