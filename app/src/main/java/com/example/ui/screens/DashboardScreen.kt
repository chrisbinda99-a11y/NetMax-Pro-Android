// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.ParseResult
import com.example.core.WireGuardConfigParser
import com.example.core.WireGuardProfile
import com.example.ui.NetMaxUiState
import com.example.ui.components.ZeroPhoneHomeBadge
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.MonoFontFamily
import com.example.vpn.VpnConnectionState
import com.example.vpn.VpnRuntimeState
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: NetMaxUiState,
    vpnState: VpnRuntimeState,
    autoBackgroundCalls: Int,
    onToggleConnection: () -> Unit,
    onRestartTunnel: () -> Unit,
    onSelectProfile: (String) -> Unit,
    onDeleteProfile: (String) -> Unit,
    onImportConfFile: () -> Unit,
    onOpenQrScanner: () -> Unit,
    onOpenPasteDialog: () -> Unit,
    onExportConfFile: () -> Unit,
    onShareConfFile: () -> Unit,
    onToggleAutoReconnect: (Boolean) -> Unit,
    onCheckExternalIp: () -> Unit,
    onGoToOptimizer: () -> Unit,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    val selectedProfile = uiState.selectedProfile
    val parsedSelected = selectedProfile?.let {
        (WireGuardConfigParser.parse(it.rawConfig) as? ParseResult.Success)?.config
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Hero VPN Connection Control Card
        item {
            HeroConnectionCard(
                vpnState = vpnState,
                selectedProfile = selectedProfile,
                configuredMtu = parsedSelected?.iface?.mtu,
                onToggleConnection = onToggleConnection,
                onRestartTunnel = onRestartTunnel,
                onOpenHelp = onOpenHelp
            )
        }

        // 2. Profile Management & Import/Export Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WireGuard-Profile (Tresor)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Lokal AES-256-GCM verschlüsselt • Schlüssel [REDACTED]",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = colors.statusGreen
                        )
                    }

                    // Primary Import Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onImportConfFile,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_conf_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.actionBlueStrong),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FileUpload,
                                contentDescription = stringResource(R.string.cd_import_conf),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(".conf", maxLines = 1)
                        }

                        Button(
                            onClick = onOpenQrScanner,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("scan_qr_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.cardElevated),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = stringResource(R.string.cd_scan_qr),
                                tint = colors.actionBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("QR-Code", maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                        }

                        OutlinedButton(
                            onClick = onOpenPasteDialog,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("paste_conf_button"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = null,
                                tint = colors.actionBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Einfügen", maxLines = 1)
                        }
                    }

                    if (uiState.profiles.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, colors.borderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Noch kein WireGuard-Profil hinterlegt",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Importiere eine .conf-Datei (z. B. von deiner FRITZ!Box oder deinem VPN-Server) oder scanne direkt den QR-Code – komplett offline ohne Cloud-Sync.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.profiles.forEach { profile ->
                                ProfileRowItem(
                                    profile = profile,
                                    isSelected = profile.id == selectedProfile?.id,
                                    isActiveVpn = vpnState.activeProfileId == profile.id &&
                                        vpnState.connectionState == VpnConnectionState.CONNECTED,
                                    onSelect = { onSelectProfile(profile.id) },
                                    onDelete = { onDeleteProfile(profile.id) }
                                )
                            }
                        }

                        // Export / Share / Optimize Quick Actions for Selected Profile
                        HorizontalDivider(color = colors.borderSubtle)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onExportConfFile,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_conf_button"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FileDownload,
                                    contentDescription = stringResource(R.string.cd_export_conf),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Export .conf", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = onShareConfFile,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_conf_button"),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Teilen", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                            }

                            Button(
                                onClick = onGoToOptimizer,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_optimize_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.statusGreenBg),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoFixHigh,
                                    contentDescription = null,
                                    tint = colors.statusGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "MTU-Audit",
                                    maxLines = 1,
                                    color = colors.statusGreen,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Auto-Reconnect & Explicit Zero-Phone-Home Telemetry Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = null,
                                tint = colors.actionBlue
                            )
                            Column {
                                Text(
                                    text = "Auto-Reconnect (Wi-Fi ↔ 5G/LTE)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Überwacht Netzwechsel via ConnectivityManager und hält den Tunnel stabil.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = vpnState.autoReconnectEnabled,
                            onCheckedChange = onToggleAutoReconnect,
                            modifier = Modifier.testTag("auto_reconnect_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = colors.statusGreen
                            )
                        )
                    }

                    HorizontalDivider(color = colors.borderSubtle)

                    // Explicit Zero-Phone-Home Telemetry Check
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Externe IP-Telemetrie (Manuell)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ZeroPhoneHomeBadge(autoCalls = autoBackgroundCalls)
                    }

                    Text(
                        text = "Im Leerlauf erfolgen 0 Internet-Aufrufe. Nur dein Tippen fragt api.ipify.org ab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCheckExternalIp,
                            enabled = !uiState.isCheckingIp,
                            modifier = Modifier.testTag("check_telemetry_ip_button")
                        ) {
                            if (uiState.isCheckingIp) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.actionBlue
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Telemetrie prüfen")
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            when {
                                uiState.lastPublicIp != null -> {
                                    Text(
                                        text = uiState.lastPublicIp,
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                        color = colors.statusGreen
                                    )
                                    Text(
                                        text = "Latenz: ${uiState.lastIpLatencyMs ?: 0} ms",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                uiState.lastIpError != null -> {
                                    Text(
                                        text = uiState.lastIpError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.dangerRed,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                else -> {
                                    Text(
                                        text = "Noch nicht abgefragt",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun HeroConnectionCard(
    vpnState: VpnRuntimeState,
    selectedProfile: WireGuardProfile?,
    configuredMtu: Int?,
    onToggleConnection: () -> Unit,
    onRestartTunnel: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    val isConnected = vpnState.connectionState == VpnConnectionState.CONNECTED
    val isBusy = vpnState.connectionState == VpnConnectionState.CONNECTING ||
        vpnState.connectionState == VpnConnectionState.RECONNECTING

    val ringColor by animateColorAsState(
        targetValue = when (vpnState.connectionState) {
            VpnConnectionState.CONNECTED -> colors.statusGreen
            VpnConnectionState.CONNECTING, VpnConnectionState.RECONNECTING -> colors.warningAmber
            VpnConnectionState.ERROR -> colors.dangerRed
            VpnConnectionState.DISCONNECTED -> colors.actionBlue
        },
        label = "hero_ring_color"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ringColor.copy(alpha = 0.45f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.14f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Big 1-Tap Power Ring Button (ideal for one-handed use)
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(ringColor.copy(alpha = 0.16f))
                        .clickable(enabled = !isBusy, onClick = onToggleConnection)
                        .testTag("vpn_power_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.size(90.dp),
                        shape = CircleShape,
                        color = if (isConnected) colors.statusGreen else colors.cardElevated,
                        border = BorderStroke(2.dp, ringColor)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(34.dp),
                                    color = ringColor,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PowerSettingsNew,
                                    contentDescription = stringResource(R.string.cd_vpn_toggle),
                                    tint = if (isConnected) MaterialTheme.colorScheme.onSecondary else ringColor,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (vpnState.connectionState) {
                            VpnConnectionState.CONNECTED -> "WireGuard-Tunnel Aktiv"
                            VpnConnectionState.CONNECTING -> "Tunnel wird aufgebaut…"
                            VpnConnectionState.RECONNECTING -> "Netzwechsel – Stabilisiere…"
                            VpnConnectionState.ERROR -> "Verbindungsfehler"
                            VpnConnectionState.DISCONNECTED -> if (selectedProfile != null) "Bereit zum Start" else "Kein Profil geladen"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedProfile?.let {
                            "${it.name} • MTU ${vpnState.activeMtu ?: configuredMtu ?: 1420} B"
                        } ?: "Importiere eine .conf-Datei oder scanne einen FRITZ!Box-QR-Code",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Start/Stop + Restart Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleConnection,
                        enabled = !isBusy,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("vpn_start_stop_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isConnected) colors.dangerRed else colors.statusGreen,
                            contentColor = if (isConnected) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSecondary
                        )
                    ) {
                        Text(
                            text = if (isConnected) "Tunnel stoppen" else "Tunnel starten",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onRestartTunnel,
                        enabled = !isBusy && selectedProfile != null,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("vpn_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_vpn_restart),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Neustart")
                    }
                }

                // Live RX / TX Counters
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrafficStatBox(
                        label = "EMPFANGEN (RX)",
                        value = formatBytes(vpnState.rxBytes),
                        modifier = Modifier.weight(1f)
                    )
                    TrafficStatBox(
                        label = "GESENDET (TX)",
                        value = formatBytes(vpnState.txBytes),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Helpful non-alarming NAT-Loopback banner when active with no handshake yet
                if (isConnected && vpnState.handshakeSecondsAgo == null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.warningAmberBg.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, colors.warningAmber.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = colors.warningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Noch kein Handshake? Im eigenen FRITZ!Box-WLAN ist das normal (NAT-Loopback) – kurz per 5G/LTE testen.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onOpenHelp) {
                                Text("FAQ", color = colors.warningAmber)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrafficStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProfileRowItem(
    profile: WireGuardProfile,
    isSelected: Boolean,
    isActiveVpn: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    val parsed = (WireGuardConfigParser.parse(profile.rawConfig) as? ParseResult.Success)?.config
    val endpointText = parsed?.peer?.endpoint?.ifBlank { "Kein Endpoint" } ?: "Ungültig"
    val mtuText = parsed?.iface?.mtu?.let { "MTU $it B" } ?: "MTU Auto"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .testTag("profile_item_${profile.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) colors.actionBlueBg.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isActiveVpn) colors.statusGreen else if (isSelected) colors.actionBlue else colors.borderSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isActiveVpn -> colors.statusGreen
                            isSelected -> colors.actionBlue
                            else -> colors.textMuted
                        }
                    )
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$endpointText  •  $mtuText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            profile.lastAuditScore?.let { score ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (score >= 85) colors.statusGreenBg else colors.warningAmberBg
                ) {
                    Text(
                        text = "$score/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (score >= 85) colors.statusGreen else colors.warningAmber,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Profil löschen",
                    tint = colors.textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.2f MB", mb)
        kb >= 1.0 -> String.format(Locale.US, "%.1f KB", kb)
        else -> "$bytes B"
    }
}
