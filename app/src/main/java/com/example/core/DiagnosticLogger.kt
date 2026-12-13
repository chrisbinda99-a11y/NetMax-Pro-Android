// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.HttpsURLConnection

enum class LogLevel(val tag: String) {
    INFO("INFO"),
    OK("OK"),
    WARN("WARN"),
    ERR("ERR")
}

data class DiagnosticLogEntry(
    val id: Long,
    val timestamp: String,
    val level: LogLevel,
    val message: String
)

/**
 * Thread-safe diagnostic console logger that enforces strict [REDACTED] key masking
 * on every single line before storing or copying to clipboard.
 */
object DiagnosticLogger {
    private const val MAX_ENTRIES = 400
    private val counter = AtomicInteger(0)
    private val timeFormat = ThreadLocal.withInitial {
        SimpleDateFormat("HH:mm:ss", Locale.GERMANY)
    }

    private val _entries = MutableStateFlow<List<DiagnosticLogEntry>>(emptyList())
    val entries: StateFlow<List<DiagnosticLogEntry>> = _entries.asStateFlow()

    fun log(level: LogLevel, rawMessage: String) {
        val redacted = KeyRedactor.redact(rawMessage)
        val entry = DiagnosticLogEntry(
            id = counter.incrementAndGet().toLong(),
            timestamp = timeFormat.get()?.format(Date()) ?: "00:00:00",
            level = level,
            message = redacted
        )
        _entries.update { current ->
            val updated = current + entry
            if (updated.size > MAX_ENTRIES) updated.takeLast(MAX_ENTRIES) else updated
        }
    }

    fun info(message: String) = log(LogLevel.INFO, message)
    fun ok(message: String) = log(LogLevel.OK, message)
    fun warn(message: String) = log(LogLevel.WARN, message)
    fun err(message: String) = log(LogLevel.ERR, message)

    fun clear() {
        _entries.value = emptyList()
        info("Diagnose-Konsole geleert. Alle Schlüssel bleiben stets als ${KeyRedactor.REDACTED_PLACEHOLDER} maskiert.")
    }

    /**
     * Exports the full diagnostic log with double-checked redaction for safe clipboard sharing.
     */
    fun exportAnonymizedLog(): String {
        val header = "=== NetMax Pro Android // WireGuard Edition v2.2.0 (Anonymisiertes Log) ==="
        val body = _entries.value.joinToString("\n") { entry ->
            "[${entry.timestamp}] [${entry.level.tag}] ${KeyRedactor.redact(entry.message)}"
        }
        return KeyRedactor.redact("$header\n$body")
    }
}

sealed class IpCheckResult {
    data class Success(val publicIp: String, val latencyMs: Long) : IpCheckResult()
    data class Error(val message: String) : IpCheckResult()
}

/**
 * Enforces Zero-Phone-Home: 0 outbound network requests on startup or idle.
 * External IP telemetry (api.ipify.org) is ONLY executed on explicit user tap.
 */
object ZeroPhoneHomeGuard {
    private val _automaticCallsCount = MutableStateFlow(0)
    val automaticCallsCount: StateFlow<Int> = _automaticCallsCount.asStateFlow()

    private val _explicitUserCallsCount = MutableStateFlow(0)
    val explicitUserCallsCount: StateFlow<Int> = _explicitUserCallsCount.asStateFlow()

    private val ipRegex = Regex("""^[0-9a-fA-F.:]{3,45}$""")

    /**
     * Executes a single explicit HTTPS GET to api.ipify.org ONLY when triggered by the user.
     */
    suspend fun checkPublicIpOnUserRequest(userInitiated: Boolean): IpCheckResult {
        if (!userInitiated) {
            DiagnosticLogger.warn("Zero-Phone-Home Guard: Nicht-benutzerinitiierte Netzwerkabfrage blockiert.")
            return IpCheckResult.Error("Blockiert durch Zero-Phone-Home-Richtlinie.")
        }
        _explicitUserCallsCount.update { it + 1 }
        DiagnosticLogger.info("Telemetrie-Prüfung (manuell ausgelöst): Frage externe IP über api.ipify.org ab …")

        return withContext(Dispatchers.IO) {
            val start = System.currentTimeMillis()
            var connection: HttpsURLConnection? = null
            try {
                connection = (URL("https://api.ipify.org?format=text").openConnection() as HttpsURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                    useCaches = false
                    setRequestProperty("User-Agent", "NetMaxPro-Android/2.2.0")
                }
                val code = connection.responseCode
                if (code == 200) {
                    val ip = BufferedReader(InputStreamReader(connection.inputStream)).use {
                        it.readLine()?.trim().orEmpty()
                    }
                    val elapsed = System.currentTimeMillis() - start
                    if (ipRegex.matches(ip)) {
                        DiagnosticLogger.ok("Externe IP bestätigt: $ip (${elapsed} ms)")
                        IpCheckResult.Success(ip, elapsed)
                    } else {
                        DiagnosticLogger.err("Unerwartete Antwort von api.ipify.org erhalten.")
                        IpCheckResult.Error("Ungültiges IP-Antwortformat.")
                    }
                } else {
                    DiagnosticLogger.err("IP-Check fehlgeschlagen (HTTP $code).")
                    IpCheckResult.Error("HTTP-Fehler $code")
                }
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Keine Internetverbindung"
                DiagnosticLogger.err("IP-Check fehlgeschlagen: $msg")
                IpCheckResult.Error(msg)
            } finally {
                connection?.disconnect()
            }
        }
    }

    fun resetCountersForTest() {
        _automaticCallsCount.value = 0
        _explicitUserCallsCount.value = 0
    }
}
