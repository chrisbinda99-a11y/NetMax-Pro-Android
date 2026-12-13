// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.MonoFontFamily
import com.example.vpn.VpnConnectionState
import com.example.vpn.VpnRuntimeState

@Composable
fun PersistentTopStatusCard(
    vpnState: VpnRuntimeState,
    selectedTunnelName: String?,
    configuredMtu: Int?,
    onOpenHelp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    val statusColor by animateColorAsState(
        targetValue = when (vpnState.connectionState) {
            VpnConnectionState.CONNECTED -> colors.statusGreen
            VpnConnectionState.CONNECTING, VpnConnectionState.RECONNECTING -> colors.warningAmber
            VpnConnectionState.ERROR -> colors.dangerRed
            VpnConnectionState.DISCONNECTED -> colors.textMuted
        },
        label = "status_color"
    )

    val statusText = when (vpnState.connectionState) {
        VpnConnectionState.CONNECTED -> stringResource(R.string.status_connected)
        VpnConnectionState.CONNECTING -> stringResource(R.string.status_connecting)
        VpnConnectionState.RECONNECTING -> stringResource(R.string.status_reconnecting)
        VpnConnectionState.ERROR -> stringResource(R.string.status_error)
        VpnConnectionState.DISCONNECTED -> stringResource(R.string.status_disconnected)
    }

    val pulseTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (vpnState.connectionState == VpnConnectionState.CONNECTED ||
            vpnState.connectionState == VpnConnectionState.CONNECTING
        ) 0.35f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val displayedTunnel = when {
        vpnState.connectionState != VpnConnectionState.DISCONNECTED -> vpnState.activeTunnelName
        !selectedTunnelName.isNullOrBlank() -> selectedTunnelName
        else -> "Kein Profil gewählt"
    }

    val mtuDisplay = (vpnState.activeMtu ?: configuredMtu)?.let { "$it B" } ?: "–"
    val pingDisplay = vpnState.pingMs?.let { "${it} ms" } ?: "–"
    val handshakeDisplay = when {
        vpnState.connectionState != VpnConnectionState.CONNECTED -> "–"
        vpnState.handshakeSecondsAgo != null -> "vor ${vpnState.handshakeSecondsAgo} s"
        else -> stringResource(R.string.handshake_none)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_status_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (vpnState.connectionState == VpnConnectionState.CONNECTED) {
                colors.statusGreen.copy(alpha = 0.45f)
            } else {
                colors.borderSubtle
            }
        ),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .alpha(pulseAlpha)
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "NETMAX PRO v2.2.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.actionBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• $statusText",
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = displayedTunnel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("help_faq_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = stringResource(R.string.cd_help_faq),
                        tint = colors.actionBlue
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactMetricChip(
                    label = "MTU",
                    value = mtuDisplay,
                    modifier = Modifier.weight(1f)
                )
                CompactMetricChip(
                    label = "PING",
                    value = pingDisplay,
                    modifier = Modifier.weight(1f)
                )
                CompactMetricChip(
                    label = "HANDSHAKE",
                    value = handshakeDisplay,
                    highlightAmber = vpnState.connectionState == VpnConnectionState.CONNECTED &&
                        vpnState.handshakeSecondsAgo == null,
                    highlightGreen = vpnState.connectionState == VpnConnectionState.CONNECTED &&
                        vpnState.handshakeSecondsAgo != null,
                    modifier = Modifier.weight(1.35f)
                )
            }
        }
    }
}

@Composable
private fun CompactMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlightAmber: Boolean = false,
    highlightGreen: Boolean = false
) {
    val colors = LocalNetMaxColors.current
    val valueColor = when {
        highlightGreen -> colors.statusGreen
        highlightAmber -> colors.warningAmber
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ZeroPhoneHomeBadge(
    autoCalls: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = colors.statusGreenBg.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, colors.statusGreen.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.statusGreen,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Zero-Phone-Home • $autoCalls Auto-Aufrufe",
                style = MaterialTheme.typography.labelSmall,
                color = colors.statusGreen
            )
        }
    }
}
