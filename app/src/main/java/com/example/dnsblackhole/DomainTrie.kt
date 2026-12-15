// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.dnsblackhole

/**
 * Ultra-fast (< 1 ms) Reversed-Domain-Trie for O(L) exact and subdomain matching.
 * Inserting "doubleclick.net" matches both "doubleclick.net" and "ad.g.doubleclick.net".
 */
class ReversedDomainTrie {

    private class Node {
        val children = HashMap<String, Node>(4)
        var isTerminal: Boolean = false
        var category: String = ""
    }

    private val root = Node()
    private var entryCount: Int = 0

    val size: Int get() = entryCount

    @Synchronized
    fun insert(domain: String, category: String = "Blocklist") {
        val normalized = normalizeDomain(domain) ?: return
        val labels = normalized.split('.').asReversed()
        var node = root
        for (label in labels) {
            node = node.children.getOrPut(label) { Node() }
        }
        if (!node.isTerminal) {
            node.isTerminal = true
            entryCount++
        }
        node.category = category
    }

    @Synchronized
    fun remove(domain: String) {
        val normalized = normalizeDomain(domain) ?: return
        val labels = normalized.split('.').asReversed()
        var node: Node? = root
        for (label in labels) {
            node = node?.children?.get(label) ?: return
        }
        if (node != null && node.isTerminal) {
            node.isTerminal = false
            node.category = ""
            entryCount = (entryCount - 1).coerceAtLeast(0)
        }
    }

    /**
     * Returns the matched rule category if the domain or any parent domain is present, or null.
     */
    @Synchronized
    fun findMatch(domain: String): String? {
        val normalized = normalizeDomain(domain) ?: return null
        val labels = normalized.split('.').asReversed()
        var node: Node? = root
        var matchedCategory: String? = null
        for (label in labels) {
            node = node?.children?.get(label) ?: break
            if (node.isTerminal) {
                matchedCategory = node.category
            }
        }
        return matchedCategory
    }

    fun matches(domain: String): Boolean = findMatch(domain) != null

    companion object {
        fun normalizeDomain(raw: String): String? {
            val cleaned = raw.trim().lowercase().trimEnd('.')
            if (cleaned.isEmpty() || cleaned.length > 253 || cleaned.contains(' ')) return null
            return cleaned
        }
    }
}

/**
 * Curated offline Zero-Breakage Whitelist, Split-Tunnel local network protection,
 * and built-in Privacy/Malware/Tracker/CNAME-Cloaking blocklists (0 cloud calls needed).
 */
object BuiltInBlackholeRules {

    val localSplitTunnelSuffixes = listOf(
        "local",
        "lan",
        "home.arpa",
        "fritz.box",
        "localdomain",
        "internal",
        "intranet"
    )

    private val privateIpRegex = Regex(
        """^(?:127\.\d{1,3}\.\d{1,3}\.\d{1,3}|10\.\d{1,3}\.\d{1,3}\.\d{1,3}|192\.168\.\d{1,3}\.\d{1,3}|172\.(?:1[6-9]|2\d|3[01])\.\d{1,3}\.\d{1,3}|::1|fe80:.*|fc.*|fd.*)$""",
        RegexOption.IGNORE_CASE
    )

    fun isLocalOrSplitTunnelDomain(domain: String): Boolean {
        val clean = domain.trim().lowercase().trimEnd('.')
        if (clean.isEmpty()) return true
        if (privateIpRegex.matches(clean)) return true
        if (!clean.contains('.')) return true // Single-label local hostname (e.g. nas, printer)
        return localSplitTunnelSuffixes.any { suffix ->
            clean == suffix || clean.endsWith(".$suffix")
        }
    }

    /**
     * Scientific Zero-Breakage Whitelist: Banking, OCSP/CRL certificate checks, NTP,
     * OS Updates, and core authentication logins are never accidentally broken.
     */
    val zeroBreakageWhitelist: List<Pair<String, String>> = listOf(
        // Certificate revocation & TLS trust (OCSP / CRL)
        "ocsp.digicert.com" to "Zertifikatsprüfung (OCSP)",
        "crl3.digicert.com" to "Zertifikatsprüfung (CRL)",
        "ocsp.pki.goog" to "Zertifikatsprüfung (OCSP)",
        "r3.o.lencr.org" to "Let's Encrypt OCSP",
        "e5.o.lencr.org" to "Let's Encrypt OCSP",
        "ocsp.sectigo.com" to "Zertifikatsprüfung (OCSP)",
        // Time synchronization (NTP)
        "pool.ntp.org" to "Zeitsynchronisation (NTP)",
        "time.google.com" to "Zeitsynchronisation (NTP)",
        "time.android.com" to "Zeitsynchronisation (NTP)",
        "time.cloudflare.com" to "Zeitsynchronisation (NTP)",
        "ptbtime1.ptb.de" to "PTB-Zeitserver (NTP)",
        // Core Auth & Updates
        "accounts.google.com" to "Core Auth Login",
        "login.microsoftonline.com" to "Core Auth Login",
        "appleid.apple.com" to "Core Auth Login",
        "github.com" to "Entwickler-Plattform",
        "android.clients.google.com" to "Android System Update",
        "connectivitycheck.gstatic.com" to "Android Netz-Check",
        // Banking & Payment Core
        "sparkasse.de" to "Online-Banking",
        "ing.de" to "Online-Banking",
        "dkb.de" to "Online-Banking",
        "volksbank.de" to "Online-Banking",
        "commerzbank.de" to "Online-Banking",
        "deutsche-bank.de" to "Online-Banking",
        "paypal.com" to "Zahlungsdienst",
        "stripe.com" to "Zahlungsdienst",
        // Privacy DNS Upstreams (never sinkhole own DoH upstream!)
        "dns.quad9.net" to "DoH-Upstream (Quad9)",
        "dns.mullvad.net" to "DoH-Upstream (Mullvad)",
        "cloudflare-dns.com" to "DoH-Upstream (Cloudflare)",
        "api.ipify.org" to "Manuelle IP-Telemetrie"
    )

    /**
     * Curated built-in offline blocklist (HaGeZi / OISD / EasyPrivacy / URLHaus / CNAME-Cloaking).
     */
    val defaultBlocklist: List<Pair<String, String>> = listOf(
        // Major Ad-Tech & Tracking Networks
        "doubleclick.net" to "Werbe-Tracker (HaGeZi/OISD)",
        "googlesyndication.com" to "Werbe-Netzwerk (OISD)",
        "googleadservices.com" to "Werbe-Tracker (OISD)",
        "google-analytics.com" to "Analytics-Tracker (EasyPrivacy)",
        "googletagmanager.com" to "Tag-/Tracking-Container",
        "adservice.google.com" to "Werbe-Auslieferung",
        "ads.facebook.com" to "Social-Ad-Tracker",
        "pixel.facebook.com" to "Tracking-Pixel (EasyPrivacy)",
        "an.facebook.com" to "Audience-Network-Tracker",
        "ads-api.twitter.com" to "Werbe-Tracker",
        "ads.tiktok.com" to "Mobile-Ad-Tracker",
        "analytics.tiktok.com" to "App-Telemetrie",
        "bat.bing.com" to "Conversion-Beacon",
        "criteo.com" to "Retargeting-Tracker",
        "criteo.net" to "Retargeting-Tracker",
        "outbrain.com" to "Native-Ad-Tracker",
        "taboola.com" to "Native-Ad-Tracker",
        "scorecardresearch.com" to "Cross-Site-Tracking",
        "quantserve.com" to "Audience-Tracking",
        "hotjar.com" to "Session-Replay-Tracker",
        "mixpanel.com" to "Verhaltens-Telemetrie",
        "amplitude.com" to "Verhaltens-Telemetrie",
        "segment.io" to "Daten-Broker / Tracker",
        "branch.io" to "Mobile-Attribution-Tracker",
        "appsflyer.com" to "Mobile-Attribution-Tracker",
        "adjust.com" to "Mobile-Attribution-Tracker",
        "app-measurement.com" to "Mobile-App-Telemetrie",
        "crashlyticsreports-pa.googleapis.com" to "App-Telemetrie",
        "flurry.com" to "Mobile-Analytics",
        "unityads.unity3d.com" to "In-App-Werbung",
        "applovin.com" to "In-App-Werbung",
        "vungle.com" to "In-App-Werbung",
        "ironsrc.com" to "In-App-Werbung",
        // Common CNAME-Cloaking Tracker Targets
        "omtrdc.net" to "CNAME-Cloaking Tracker (Adobe)",
        "2o7.net" to "CNAME-Cloaking Tracker (Adobe)",
        "eulerian.net" to "CNAME-Cloaking Tracker",
        "pardot.com" to "CNAME-Cloaking Marketing",
        "at-o.net" to "CNAME-Cloaking Tracker (AT Internet)",
        "dnsdelegation.io" to "CNAME-Cloaking Tracker (Criteo)",
        "adobedtm.com" to "Tag-Manager / CNAME-Tracker",
        "keyade.com" to "CNAME-Cloaking Tracker",
        "webtrekk.net" to "CNAME-Cloaking Analytics",
        // OS / Smart-Device Telemetry
        "vortex.data.microsoft.com" to "OS-Telemetrie",
        "telemetry.microsoft.com" to "OS-Telemetrie",
        "settings-win.data.microsoft.com" to "OS-Telemetrie",
        "metrics.icloud.com" to "OS-Telemetrie",
        "log-ingestion.tiktokv.com" to "App-Telemetrie",
        "samsungcloudsolution.com" to "Smart-TV-/Geräte-Telemetrie",
        "metrics.ad-tracker.com" to "Werbe-Tracker (Test/Beispiel)",
        // Known Malware / Phishing Sinkhole Patterns (URLHaus style)
        "coinhive.com" to "Krypto-Miner (Malware)",
        "cryptoloot.pro" to "Krypto-Miner (Malware)",
        "evil-dga-sinkhole.invalid" to "Malware-C2-Muster"
    )

    fun buildDefaultBlockTrie(): ReversedDomainTrie = ReversedDomainTrie().apply {
        defaultBlocklist.forEach { (domain, category) -> insert(domain, category) }
    }

    fun buildDefaultWhitelistTrie(): ReversedDomainTrie = ReversedDomainTrie().apply {
        zeroBreakageWhitelist.forEach { (domain, category) -> insert(domain, category) }
    }
}
