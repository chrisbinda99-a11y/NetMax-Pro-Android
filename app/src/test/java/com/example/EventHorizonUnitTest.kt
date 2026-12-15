// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example

import com.example.core.ZeroPhoneHomeGuard
import com.example.dnsblackhole.AiDomainAnalyzer
import com.example.dnsblackhole.AiVerdict
import com.example.dnsblackhole.BlackholeDecision
import com.example.dnsblackhole.BlackholeMode
import com.example.dnsblackhole.BuiltInBlackholeRules
import com.example.dnsblackhole.DnsWireCodec
import com.example.dnsblackhole.EventHorizonEngine
import com.example.dnsblackhole.ReversedDomainTrie
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class EventHorizonUnitTest {

    @Before
    fun setUp() {
        EventHorizonEngine.resetStateForTest()
        ZeroPhoneHomeGuard.resetCountersForTest()
    }

    @Test
    fun `dns wire codec parses query and builds instant zero ip response with rfc 8914 ede`() {
        val queryA = DnsWireCodec.buildQueryPacket("metrics.ad-tracker.com", DnsWireCodec.TYPE_A, txId = 0x1234)
        val parsed = DnsWireCodec.parseQuestion(queryA)
        assertNotNull(parsed)
        assertEquals(0x1234, parsed!!.transactionId)
        assertEquals("metrics.ad-tracker.com", parsed.domain)
        assertEquals(DnsWireCodec.TYPE_A, parsed.qType)

        val responseA = DnsWireCodec.buildBlackholeResponse(
            requestPacket = queryA,
            question = parsed,
            useNxDomain = false,
            edeCode = DnsWireCodec.EDE_FILTERED
        )
        // QR=1, ANCOUNT=1, ARCOUNT=1 (OPT with RFC 8914 EDE)
        assertEquals(0x12, responseA[0].toInt() and 0xFF)
        assertEquals(0x34, responseA[1].toInt() and 0xFF)
        assertTrue((responseA[2].toInt() and 0x80) != 0)
        assertEquals(1, responseA[7].toInt() and 0xFF) // ANCOUNT = 1
        assertEquals(1, responseA[11].toInt() and 0xFF) // ARCOUNT = 1
        // Last two bytes carry RFC 8914 EDE code 17 (Filtered)
        val edeCode = ((responseA[responseA.size - 2].toInt() and 0xFF) shl 8) or (responseA.last().toInt() and 0xFF)
        assertEquals(DnsWireCodec.EDE_FILTERED, edeCode)

        // AAAA response returns 16-byte :: and NXDOMAIN mode returns RCODE=3
        val queryAAAA = DnsWireCodec.buildQueryPacket("ads.example.invalid", DnsWireCodec.TYPE_AAAA, txId = 0xABCD)
        val parsedAAAA = DnsWireCodec.parseQuestion(queryAAAA)!!
        val responseNx = DnsWireCodec.buildBlackholeResponse(
            requestPacket = queryAAAA,
            question = parsedAAAA,
            useNxDomain = true,
            edeCode = DnsWireCodec.EDE_BLOCKED
        )
        assertEquals(DnsWireCodec.RCODE_NXDOMAIN, responseNx[3].toInt() and 0x0F)
        assertEquals(0, responseNx[7].toInt() and 0xFF) // ANCOUNT = 0
    }

    @Test
    fun `dns wire codec safely rejects compression pointer loops`() {
        // Malformed DNS packet with self-referencing pointer 0xC00C at offset 12
        val malformed = byteArrayOf(
            0x00, 0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
            0xC0.toByte(), 0x0C, 0x00, 0x01, 0x00, 0x01
        )
        assertNull(DnsWireCodec.parseQuestion(malformed))
    }

    @Test
    fun `reversed domain trie matches exact and subdomains while protecting local split tunnel and whitelist`() {
        val trie = BuiltInBlackholeRules.buildDefaultBlockTrie()
        assertNotNull(trie.findMatch("doubleclick.net"))
        assertNotNull(trie.findMatch("ad.g.doubleclick.net"))
        assertNull(trie.findMatch("notdoubleclick.net"))

        assertTrue(BuiltInBlackholeRules.isLocalOrSplitTunnelDomain("fritz.box"))
        assertTrue(BuiltInBlackholeRules.isLocalOrSplitTunnelDomain("nas.local"))
        assertTrue(BuiltInBlackholeRules.isLocalOrSplitTunnelDomain("192.168.178.1"))
        assertFalse(BuiltInBlackholeRules.isLocalOrSplitTunnelDomain("sparkasse.de"))

        val wl = BuiltInBlackholeRules.buildDefaultWhitelistTrie()
        assertNotNull(wl.findMatch("sparkasse.de"))
        assertNotNull(wl.findMatch("banking.sparkasse.de"))
        assertNotNull(wl.findMatch("ocsp.digicert.com"))
    }

    @Test
    fun `offline ai analyzer detects dga entropy typo squatting punycode and periodic beaconing`() {
        val ai = AiDomainAnalyzer()

        // 1. High Shannon Entropy DGA-like domain
        val dga = ai.analyze("x8f9q2k7m3p1z9v4k8.invalid")
        assertTrue("Expected high entropy >= 3.65, was ${dga.shannonEntropy}", dga.shannonEntropy >= 3.65)
        assertTrue("Expected DGA score >= 0.90, was ${dga.confidenceScore}", dga.confidenceScore >= 0.90)
        assertEquals(AiVerdict.MALICIOUS_OR_TRACKER, dga.verdict)

        // 2. Punycode + Typo-Squatting detection
        val puny = ai.analyze("xn--paypa1-login.invalid")
        assertTrue(puny.isTypoSquattingOrHomograph)
        assertEquals(AiVerdict.MALICIOUS_OR_TRACKER, puny.verdict)

        val typo = ai.analyze("paypa1.com")
        assertTrue(typo.isTypoSquattingOrHomograph)
        assertEquals(AiVerdict.MALICIOUS_OR_TRACKER, typo.verdict)

        // 3. Periodic robotic Beaconing (exact 60s intervals)
        val base = 1_700_000_000_000L
        ai.analyze("pulse.example-app.invalid", base)
        ai.analyze("pulse.example-app.invalid", base + 60_000L)
        ai.analyze("pulse.example-app.invalid", base + 120_000L)
        val beacon4 = ai.analyze("pulse.example-app.invalid", base + 180_000L)
        assertTrue("Expected periodic beaconing detection", beacon4.isBeaconingDetected)

        // 4. Adaptive Anti-Breakage learning reduces score after user rescues domain
        val trackerBefore = ai.analyze("metrics.custom-shop.invalid")
        ai.recordAdaptiveRescue("metrics.custom-shop.invalid")
        val trackerAfter = ai.analyze("metrics.custom-shop.invalid")
        assertTrue(trackerAfter.confidenceScore < trackerBefore.confidenceScore)
    }

    @Test
    fun `event horizon engine handles cname cloaking strict vs scientific mode and wireguard drop kill switch`() {
        // Local split-tunnel bypass
        val fritz = EventHorizonEngine.evaluateDomainOffline("fritz.box")
        assertEquals(BlackholeDecision.LOCAL_SPLIT, fritz.decision)

        // Zero-Breakage Whitelist protection
        val bank = EventHorizonEngine.evaluateDomainOffline("sparkasse.de")
        assertEquals(BlackholeDecision.WHITELISTED, bank.decision)

        // CNAME-Cloaking interception (first-party domain pointing to omtrdc.net)
        val cloak = EventHorizonEngine.evaluateDomainOffline(
            rawDomain = "data.shop.invalid",
            simulatedCnameChain = listOf("shop.d1.sc.omtrdc.net")
        )
        assertEquals(BlackholeDecision.BLOCKED_CNAME, cloak.decision)
        assertEquals("shop.d1.sc.omtrdc.net", cloak.cnameTarget)

        // WireGuard-Drop Emergency Kill-Switch trip & auto-restore
        EventHorizonEngine.setWireGuardDropKillSwitchArmed(true)
        EventHorizonEngine.notifyWireGuardTunnelDropped()
        assertEquals(BlackholeMode.EMERGENCY_KILL_SWITCH, EventHorizonEngine.state.value.mode)
        assertTrue(EventHorizonEngine.state.value.isKillSwitchTrippedByVpnDrop)

        val blockedDuringDrop = EventHorizonEngine.evaluateDomainOffline("example.org")
        assertEquals(BlackholeDecision.BLOCKED_KILL_SWITCH, blockedDuringDrop.decision)

        EventHorizonEngine.notifyWireGuardTunnelRestored()
        assertEquals(BlackholeMode.SCIENTIFIC_ZERO_BREAKAGE, EventHorizonEngine.state.value.mode)
        assertFalse(EventHorizonEngine.state.value.isKillSwitchTrippedByVpnDrop)

        // 1-tap RAM feed wipe clears recentEvents completely
        assertTrue(EventHorizonEngine.state.value.recentEvents.isNotEmpty())
        EventHorizonEngine.clearRecentEvents()
        assertTrue(EventHorizonEngine.state.value.recentEvents.isEmpty())

        // Strict Zero-Phone-Home verified: 0 outbound network calls triggered
        assertEquals(0, ZeroPhoneHomeGuard.automaticCallsCount.value)
    }
}
