// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.dnsblackhole

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.min
import kotlin.math.sqrt

enum class AiVerdict {
    BENIGN,
    SUSPICIOUS_AUDIT,   // 0.60 .. 0.89 (Zero-Breakage: audit only in Scientific mode, block in Strict)
    MALICIOUS_OR_TRACKER // >= 0.90 (Auto-Swallow in Scientific & Strict)
}

data class AiDomainAssessment(
    val domain: String,
    val confidenceScore: Double, // 0.0 .. 1.0
    val verdict: AiVerdict,
    val shannonEntropy: Double,
    val isBeaconingDetected: Boolean,
    val isTypoSquattingOrHomograph: Boolean,
    val matchedFeatures: List<String>,
    val primaryCategory: String,
    val explanationDe: String,
    val releaseImpactDe: String
)

/**
 * 100 % Offline On-Device AI / ML Domain Classifier (< 2 ms latency, Zero-Phone-Home).
 * Combines:
 *  1. Shannon Entropy H(X) for cryptic DGA malware & hash-tracking detection
 *  2. Weighted Lexical & N-Gram logistic scoring (metrics.*, telemetry.*, beacon.*, pixel.*, etc.)
 *  3. Behavioral Beaconing interval analysis (Coefficient of Variation on query timestamps)
 *  4. Levenshtein Typo-Squatting & Punycode (xn--) Homograph detection
 *  5. Adaptive Local Anti-Breakage Learning (reduces score when user rescues or retries)
 */
class AiDomainAnalyzer {

    private val queryTimestamps = HashMap<String, ArrayDeque<Long>>()
    private val adaptivePenaltyReduction = HashMap<String, Double>()

    private val highRiskPrefixTokens = setOf(
        "metrics", "telemetry", "beacon", "pixel", "adservice", "adserver", "ads",
        "adtech", "tracker", "tracking", "analytics", "collect", "collector",
        "click", "clicks", "doubleclick", "events", "log", "logging", "logs",
        "fingerprint", "fp", "prebid", "syndication", "impression", "impressions",
        "stat", "stats", "measure", "measurement", "promo", "retarget", "dsp", "ssp"
    )

    private val suspiciousNgrams = listOf(
        "track", "adserv", "telem", "beac", "pixl", "metric", "analyt",
        "fingerpr", "click", "banner", "popad", "spy", "miner", "dga"
    )

    private val protectedBrandRoots = listOf(
        "paypal", "sparkasse", "deutsche-bank", "commerzbank", "volksbank",
        "postbank", "google", "microsoft", "apple", "amazon", "dhl", "fritz"
    )

    @Synchronized
    fun recordAdaptiveRescue(domain: String) {
        val norm = ReversedDomainTrie.normalizeDomain(domain) ?: return
        val current = adaptivePenaltyReduction[norm] ?: 0.0
        adaptivePenaltyReduction[norm] = (current + 0.35).coerceAtMost(0.75)
    }

    @Synchronized
    fun analyze(
        rawDomain: String,
        nowMillis: Long = System.currentTimeMillis()
    ): AiDomainAssessment {
        val domain = ReversedDomainTrie.normalizeDomain(rawDomain) ?: rawDomain.lowercase()
        val labels = domain.split('.').filter { it.isNotEmpty() }
        val primaryLabel = extractMostInformativeLabel(labels)

        val entropy = computeShannonEntropy(primaryLabel)
        val features = mutableListOf<String>()
        var logit = -2.45 // Conservative Zero-Breakage prior bias

        // 1. Shannon Entropy (DGA / Cryptic Tracking Hash)
        val digitRatio = if (primaryLabel.isEmpty()) 0.0 else {
            primaryLabel.count { it.isDigit() }.toDouble() / primaryLabel.length
        }
        val vowelRatio = if (primaryLabel.isEmpty()) 0.0 else {
            primaryLabel.count { it in "aeiou" }.toDouble() / primaryLabel.length
        }
        val isDgaLike = primaryLabel.length >= 12 && entropy >= 3.65 && (digitRatio >= 0.22 || vowelRatio <= 0.16)
        if (isDgaLike) {
            logit += 4.95
            features.add("Hohe Shannon-Entropie (H=${"%.2f".format(entropy)}) & kryptisches DGA-/Hash-Muster")
        } else if (primaryLabel.length >= 16 && entropy >= 3.90) {
            logit += 3.10
            features.add("Sehr hohe Label-Entropie (H=${"%.2f".format(entropy)})")
        }

        // 2. Lexical & N-Gram Tracker / Telemetry Classification
        val subLabels = if (labels.size > 2) labels.dropLast(2) else labels.dropLast(1)
        val matchedPrefixes = subLabels.filter { lbl ->
            lbl in highRiskPrefixTokens || highRiskPrefixTokens.any { token ->
                lbl.startsWith("$token-") || lbl.endsWith("-$token") || lbl.startsWith("${token}0") || lbl.startsWith("${token}1")
            }
        }
        if (matchedPrefixes.isNotEmpty()) {
            logit += 3.35 + (matchedPrefixes.size - 1) * 1.15
            features.add("Tracker-/Telemetrie-Subdomain (${matchedPrefixes.joinToString(", ")})")
        }

        val ngramHits = suspiciousNgrams.filter { ng ->
            labels.dropLast(1).any { it.contains(ng) }
        }
        if (ngramHits.isNotEmpty()) {
            logit += min(3.2, ngramHits.size * 1.35)
            features.add("Lexikalische N-Gramm-Treffer (${ngramHits.take(3).joinToString(", ")})")
        }

        // Excessive subdomain depth (classic tracking / CNAME-cloaking / data exfiltration pattern)
        if (labels.size >= 5) {
            logit += 1.45
            features.add("Überlange Subdomain-Kette (${labels.size} Ebenen)")
        }

        // 3. Typo-Squatting (Levenshtein distance 1..2) & Punycode Homograph (xn--)
        val hasPunycode = labels.any { it.startsWith("xn--") }
        val sld = if (labels.size >= 2) labels[labels.size - 2] else primaryLabel
        val typoTarget = findTypoSquatBrand(sld)
        val isHomographOrTypo = hasPunycode || typoTarget != null
        if (hasPunycode) {
            logit += 4.80
            features.add("Punycode-Homograph-Warnung (xn--)")
        }
        if (typoTarget != null) {
            logit += 4.85
            features.add("Typo-Squatting-Verdacht gegen „$typoTarget“ (Levenshtein-Distanz ≤ 2)")
        }

        // 4. Behavioral Beaconing Detection (regular periodic pings e.g. every 60s)
        val isBeaconing = recordAndDetectBeaconing(domain, nowMillis)
        if (isBeaconing) {
            logit += 2.60
            features.add("Periodisches Hintergrund-Beaconing erkannt (regelmäßiges Intervall)")
        }

        // Apply logistic sigmoid & adaptive local anti-breakage reduction
        val rawProbability = 1.0 / (1.0 + exp(-logit))
        val adaptiveReduction = adaptivePenaltyReduction[domain] ?: 0.0
        val finalScore = (rawProbability - adaptiveReduction).coerceIn(0.0, 0.99)

        val verdict = when {
            finalScore >= THRESHOLD_AUTO_BLOCK -> AiVerdict.MALICIOUS_OR_TRACKER
            finalScore >= THRESHOLD_AUDIT -> AiVerdict.SUSPICIOUS_AUDIT
            else -> AiVerdict.BENIGN
        }

        val primaryCategory = when {
            isHomographOrTypo -> "Phishing / Homograph-Verdacht"
            isDgaLike -> "KI-DGA / Malware-Verdacht"
            isBeaconing -> "Hintergrund-Beaconing / Telemetrie"
            matchedPrefixes.isNotEmpty() || ngramHits.isNotEmpty() -> "KI-Tracker / Telemetrie"
            else -> "Unauffällige Domain"
        }

        val explanation = buildExplanationDe(
            domain = domain,
            category = primaryCategory,
            score = finalScore,
            entropy = entropy,
            features = features
        )
        val impact = when (verdict) {
            AiVerdict.MALICIOUS_OR_TRACKER ->
                "Freigabe erlaubt Tracking-, Telemetrie- oder potenzielle Phishing-/Malware-Anfragen. Nur freigeben, wenn eine benötigte App sonst nicht lädt."
            AiVerdict.SUSPICIOUS_AUDIT ->
                "Im Zero-Breakage-Modus wird diese Domain lediglich markiert und nicht blind blockiert, damit Websites fehlerfrei bleiben."
            AiVerdict.BENIGN ->
                "Kein Risiko erkannt – normaler Website- oder App-Datenverkehr."
        }

        return AiDomainAssessment(
            domain = domain,
            confidenceScore = finalScore,
            verdict = verdict,
            shannonEntropy = entropy,
            isBeaconingDetected = isBeaconing,
            isTypoSquattingOrHomograph = isHomographOrTypo,
            matchedFeatures = features,
            primaryCategory = primaryCategory,
            explanationDe = explanation,
            releaseImpactDe = impact
        )
    }

    /**
     * Shannon Entropy H(X) = -sum p(x_i) * log2(p(x_i))
     */
    fun computeShannonEntropy(input: String): Double {
        if (input.isEmpty()) return 0.0
        val counts = HashMap<Char, Int>()
        for (ch in input) {
            counts[ch] = (counts[ch] ?: 0) + 1
        }
        val n = input.length.toDouble()
        var entropy = 0.0
        for (count in counts.values) {
            val p = count / n
            entropy -= p * (ln(p) / LN2)
        }
        return entropy
    }

    /**
     * Computes Levenshtein edit distance between two lowercase strings.
     */
    fun levenshteinDistance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }

    private fun findTypoSquatBrand(sld: String): String? {
        if (sld.length < 4) return null
        val cleaned = sld.replace("-", "")
        for (brand in protectedBrandRoots) {
            val cleanBrand = brand.replace("-", "")
            if (cleaned == cleanBrand) return null // Exact legitimate brand
            val dist = levenshteinDistance(cleaned, cleanBrand)
            if (dist in 1..2 && kotlin.math.abs(cleaned.length - cleanBrand.length) <= 1) {
                return brand
            }
        }
        return null
    }

    private fun recordAndDetectBeaconing(domain: String, nowMillis: Long): Boolean {
        val queue = queryTimestamps.getOrPut(domain) { ArrayDeque() }
        queue.addLast(nowMillis)
        while (queue.size > 8) queue.removeFirst()
        if (queue.size < 4) return false

        val intervals = mutableListOf<Double>()
        val list = queue.toList()
        for (i in 1 until list.size) {
            val dt = (list[i] - list[i - 1]).toDouble()
            if (dt > 0.0) intervals.add(dt)
        }
        if (intervals.size < 3) return false
        val mean = intervals.average()
        // Robotic background telemetry typically pings every 5s..300s with very low jitter (CV < 0.12)
        if (mean < 5_000.0 || mean > 300_000.0) return false
        val variance = intervals.sumOf { (it - mean) * (it - mean) } / intervals.size
        val cv = sqrt(variance) / mean
        return cv < 0.12
    }

    private fun extractMostInformativeLabel(labels: List<String>): String {
        if (labels.isEmpty()) return ""
        if (labels.size == 1) return labels[0]
        val withoutTld = labels.dropLast(1)
        return withoutTld.maxByOrNull { it.length } ?: labels.first()
    }

    private fun buildExplanationDe(
        domain: String,
        category: String,
        score: Double,
        entropy: Double,
        features: List<String>
    ): String {
        val pct = (score * 100).toInt()
        val reason = if (features.isEmpty()) {
            "Keine verdächtigen Tracker-, DGA- oder Phishing-Merkmale erkannt."
        } else {
            features.joinToString(" • ")
        }
        return "$domain → $category (KI-Score $pct %, Shannon-Entropie H=${"%.2f".format(entropy)}). Merkmale: $reason"
    }

    companion object {
        const val THRESHOLD_AUDIT = 0.60
        const val THRESHOLD_AUTO_BLOCK = 0.90
        private val LN2 = ln(2.0)
    }
}
