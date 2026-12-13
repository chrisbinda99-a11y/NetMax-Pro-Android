// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.DiagnosticLogEntry
import com.example.core.LogLevel
import com.example.ui.NetMaxUiState
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun SystemConsoleScreen(
    uiState: NetMaxUiState,
    logEntries: List<DiagnosticLogEntry>,
    onRefreshTelemetry: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenVpnSettings: () -> Unit,
    onCopyAnonymizedLog: () -> Unit,
    onClearLog: () -> Unit,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    val telemetry = uiState.telemetry
    val consoleListState = rememberLazyListState()

    LaunchedEffect(logEntries.size) {
        if (logEntries.isNotEmpty()) {
            consoleListState.animateScrollToItem(logEntries.lastIndex)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("system_console_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Android Anti-Doze Guard (Real PowerManager API)
        item {
            val isExempt = telemetry.isIgnoringBatteryOptimizations
            val statusTint = if (isExempt) colors.statusGreen else colors.warningAmber

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, statusTint.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = null,
                                tint = statusTint
                            )
                            Column {
                                Text(
                                    text = "Anti-Doze & Akku-Schutz",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isExempt) {
                                        "Freigegeben – Android würgt den VPN-Tunnel im Standby nicht ab."
                                    } else {
                                        "Eingeschränkt – Doze-Mode kann den WireGuard-Tunnel im Standby pausieren."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = if (isExempt) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = statusTint
                        )
                    }

                    Button(
                        onClick = onOpenBatterySettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("anti_doze_settings_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isExempt) colors.cardElevated else colors.actionBlueStrong
                        )
                    ) {
                        Text(
                            text = if (isExempt) "Akku-Einstellung prüfen" else "Akku-Optimierung freigeben",
                            color = if (isExempt) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 2. Always-On VPN & Kill-Switch Card (Real Android ACTION_VPN_SETTINGS)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VpnLock,
                            contentDescription = null,
                            tint = colors.actionBlue
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Always-On VPN & Kill-Switch",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Aktiviere in den nativen Android-VPN-Einstellungen „Durchgehend aktives VPN“ und „Verbindungen ohne VPN blockieren“ für 100 % Leak-Schutz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "OS-VPN-Interface: ${if (telemetry.isVpnActiveInOs) "Aktiv" else "Inaktiv"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = if (telemetry.isVpnActiveInOs) colors.statusGreen else colors.textMuted
                        )
                        OutlinedButton(
                            onClick = onOpenVpnSettings,
                            modifier = Modifier.testTag("open_vpn_settings_button")
                        ) {
                            Text("Android VPN-Menü")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Live Wi-Fi / Cellular Telemetry Card (Real ConnectivityManager LinkProperties)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Router,
                                contentDescription = null,
                                tint = colors.statusGreen
                            )
                            Text(
                                text = "Live WLAN- / Mobilfunk-Telemetrie",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onRefreshTelemetry,
                            modifier = Modifier.testTag("refresh_telemetry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Telemetrie aktualisieren",
                                tint = colors.actionBlue
                            )
                        }
                    }

                    TelemetryRow("Verbindungstyp", telemetry.transportLabel)
                    TelemetryRow(
                        "Link-Speed / Signal",
                        buildString {
                            val down = telemetry.downstreamMbps?.let { "↓${it} Mbit/s" } ?: "–"
                            val up = telemetry.upstreamMbps?.let { "↑${it} Mbit/s" } ?: "–"
                            append("$down / $up")
                            telemetry.signalStrengthDbm?.let { append(" (${it} dBm)") }
                        }
                    )
                    TelemetryRow(
                        "Interface & Live-MTU",
                        "${telemetry.interfaceName}  •  ${telemetry.interfaceMtu?.let { "$it B" } ?: "Standard"}"
                    )
                    TelemetryRow("Aktives Gateway", telemetry.gatewayAddress)
                    TelemetryRow(
                        "System-DNS",
                        telemetry.dnsServers.take(2).joinToString(", ").ifEmpty { "–" }
                    )
                    TelemetryRow(
                        "Keystore-Tresor",
                        if (uiState.isKeystoreVaultActive) "AES-256-GCM Hardware-Keystore" else "AES-256-GCM Lokal"
                    )
                }
            }
        }

        // 4. Large Color-Coded Live Diagnostic Console
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("live_diagnostic_console"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Terminal,
                                contentDescription = null,
                                tint = colors.actionBlue
                            )
                            Text(
                                text = "Live-Diagnose-Konsole",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = onOpenHelp,
                            modifier = Modifier.testTag("console_help_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = stringResource(R.string.cd_help_faq),
                                tint = colors.actionBlue
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.consoleBg,
                        border = BorderStroke(1.dp, colors.borderSubtle)
                    ) {
                        LazyColumn(
                            state = consoleListState,
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(logEntries, key = { it.id }) { entry ->
                                val levelColor = when (entry.level) {
                                    LogLevel.OK -> colors.statusGreen
                                    LogLevel.INFO -> colors.actionBlue
                                    LogLevel.WARN -> colors.warningAmber
                                    LogLevel.ERR -> colors.dangerRed
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.timestamp,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = colors.textMuted
                                    )
                                    Text(
                                        text = "[${entry.level.tag}]",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = levelColor
                                    )
                                    Text(
                                        text = entry.message,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onCopyAnonymizedLog,
                            modifier = Modifier
                                .weight(1.4f)
                                .height(48.dp)
                                .testTag("copy_log_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.actionBlueStrong)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_log),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Log kopieren (anonymisiert)", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = onClearLog,
                            modifier = Modifier
                                .weight(0.75f)
                                .height(48.dp)
                                .testTag("clear_log_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = stringResource(R.string.cd_clear_log),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Leeren", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 5. Info, Lizenz & Rechtliche Hinweise Footer Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("license_legal_card"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Info, Lizenz & Rechtliche Hinweise (v2.2.0)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        com.example.ui.components.TiktakticusAvatar(size = 22.dp)
                        Text(
                            text = "MIT © 2026 Tiktakticus",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.actionBlue
                        )
                    }
                    Text(
                        text = "Kein offizielles WireGuard®-Produkt · WireGuard ist eine eingetragene Marke von Jason A. Donenfeld.\n" +
                            "Nutzung auf eigene Gefahr (keine Gewährleistung gemäß MIT-Lizenz).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Open-Source-Hinweise (Apache-2.0): com.wireguard.android:tunnel, Jetpack Compose & Material 3, AndroidX CameraX, ZXing Core.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
