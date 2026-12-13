// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.core

/**
 * Single source of truth for strictly redacting WireGuard cryptographic key material
 * across UI previews, Vorher/Nachher diffs, diagnostic logs, and clipboard exports.
 */
object KeyRedactor {
    const val REDACTED_PLACEHOLDER = "[REDACTED]"

    private val keyAssignmentRegex = Regex(
        pattern = """(?i)(\b(?:PrivateKey|PresharedKey|PublicKey)\s*=\s*)([^\s,;\r\n]+)"""
    )

    // WireGuard Curve25519 / PSK keys are 32 bytes Base64-encoded = 44 chars ending with '='
    private val inlineBase64KeyRegex = Regex(
        pattern = """(?<![A-Za-z0-9+/])[A-Za-z0-9+/]{42,43}=(?![A-Za-z0-9+/=])"""
    )

    /**
     * Masks all WireGuard key directives (PrivateKey, PresharedKey, PublicKey) and any
     * raw 44-character Base64 Curve25519 key tokens with [REDACTED].
     */
    fun redact(input: String): String {
        if (input.isEmpty()) return input
        val maskedDirectives = keyAssignmentRegex.replace(input) { match ->
            "${match.groupValues[1]}$REDACTED_PLACEHOLDER"
        }
        return inlineBase64KeyRegex.replace(maskedDirectives, REDACTED_PLACEHOLDER)
    }

    /**
     * Redacts a single config line while preserving key directive names and indentation.
     */
    fun redactLine(line: String): String = redact(line)

    /**
     * Returns true if the input still appears to contain an unredacted WireGuard key.
     */
    fun containsPotentialKey(input: String): Boolean {
        val hasDirectiveValue = keyAssignmentRegex.findAll(input).any { match ->
            match.groupValues[2].trim() != REDACTED_PLACEHOLDER && match.groupValues[2].isNotBlank()
        }
        if (hasDirectiveValue) return true
        return inlineBase64KeyRegex.containsMatchIn(input)
    }
}
