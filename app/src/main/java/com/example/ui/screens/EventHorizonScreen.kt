// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.dnsblackhole.BlackholeDecision
import com.example.dnsblackhole.BlackholeMode
import com.example.dnsblackhole.DnsEventEntry
import com.example.dnsblackhole.DohUpstream
import com.example.dnsblackhole.EventHorizonState
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventHorizonScreen(
    ehState: EventHorizonState,
    onToggleProxy: () -> Unit,
    onSelectMode: (BlackholeMode) -> Unit,
    onSelectUpstream: (DohUpstream) -> Unit,
    onToggleWireGuardKillSwitch: (Boolean) -> Unit,
    onPauseFiveMin: () -> Unit,
    onResume: () -> Unit,
    onTestDomain: (String, List<String>) -> Unit,
    onWhitelistDomain: (String) -> Unit,
    onBlacklistDomain: (String) -> Unit,
    onClearFeed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    var domainInput by remember { mutableStateOf("") }
    var selectedEntry by remember { mutableStateOf<DnsEventEntry?>(null) }
    var showLegalDialog by remember { mutableStateOf(false) }

    val activeAccent = when {
        ehState.mode == BlackholeMode.EMERGENCY_KILL_SWITCH -> colors.dangerRed
        ehState.pauseRemainingSeconds > 0 -> colors.warningAmber
        ehState.mode == BlackholeMode.AI_STRICT -> colors.actionBlue
        ehState.isProxyRunning -> colors.statusGreen
        else -> colors.actionBlue
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("event_horizon_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Hero Card with Animated Event Horizon Singularity Visualizer
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        EventHorizonVisualizer(
                            accentColor = activeAccent,
                            isActive = ehState.isProxyRunning || ehState.mode == BlackholeMode.EMERGENCY_KILL_SWITCH,
                            isKillSwitch = ehState.mode == BlackholeMode.EMERGENCY_KILL_SWITCH,
                            modifier = Modifier.size(76.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EVENT HORIZON // AI DNS-BLACKHOLE",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = activeAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when {
                                    ehState.mode == BlackholeMode.EMERGENCY_KILL_SWITCH -> "Notfall-Kill-Switch aktiv"
                                    ehState.pauseRemainingSeconds > 0 -> "Pausiert (${ehState.pauseRemainingSeconds} s)"
                                    ehState.isProxyRunning -> "Lokaler Proxy aktiv"
                                    else -> "Bereit (Offline KI-Engine)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (ehState.isProxyRunning) {
                                    "UDP ${ehState.boundAddress} • RFC 1035 + 8914 EDE • Zero-MITM"
                                } else {
                                    "100 % On-Device • 0 Cloud-Aufrufe • Zero-Breakage"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (ehState.isKillSwitchTrippedByVpnDrop) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.dangerRedBg,
                            border = BorderStroke(1.dp, colors.dangerRed.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = colors.dangerRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "WireGuard-Abbruch erkannt: Kill-Switch blockiert alle DNS-Anfragen auf 0.0.0.0 bis zur Wiederverbindung.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onToggleProxy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (ehState.isProxyRunning) colors.dangerRed else colors.statusGreen,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("blackhole_proxy_toggle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = stringResource(R.string.cd_blackhole_toggle),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (ehState.isProxyRunning) "Proxy stoppen" else "Proxy starten")
                        }

                        OutlinedButton(
                            onClick = if (ehState.pauseRemainingSeconds > 0) onResume else onPauseFiveMin,
                            border = BorderStroke(1.dp, colors.warningAmber.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("blackhole_pause_button")
                        ) {
                            Icon(
                                imageVector = if (ehState.pauseRemainingSeconds > 0) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = colors.warningAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (ehState.pauseRemainingSeconds > 0) "Fortsetzen" else "5 Min. Pause",
                                color = colors.warningAmber
                            )
                        }
                    }
                }
            }
        }

        // 2. Live KPI Telemetry Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "BLOCKIERT",
                    value = "${ehState.totalBlocked}",
                    sub = "KI: ${ehState.aiThreatsBlocked} • CNAME: ${ehState.cnameCloaksBlocked}",
                    accent = colors.dangerRed,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Ø LATENZ",
                    value = String.format(Locale.US, "%.2f ms", ehState.avgLatencyMs),
                    sub = "Trie < 1 ms • KI < 2 ms",
                    accent = colors.statusGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "DATEN GESPART",
                    value = "${ehState.estimatedSavedKb} KB",
                    sub = "~${ehState.estimatedSavedTimeMs} ms Ladezeit",
                    accent = colors.actionBlue,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "TRIE-REGELN",
                    value = "${ehState.blocklistRuleCount}",
                    sub = "${ehState.whitelistRuleCount} Zero-Breakage WL",
                    accent = colors.warningAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Mode Switcher, WireGuard Kill-Switch & DoH Upstream
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "SCHUTZ-MODUS (1-TAP)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = colors.actionBlue,
                        fontWeight = FontWeight.Bold
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BlackholeMode.entries.forEach { mode ->
                            val selected = ehState.mode == mode
                            val chipAccent = when (mode) {
                                BlackholeMode.SCIENTIFIC_ZERO_BREAKAGE -> colors.statusGreen
                                BlackholeMode.AI_STRICT -> colors.actionBlue
                                BlackholeMode.EMERGENCY_KILL_SWITCH -> colors.dangerRed
                            }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectMode(mode) },
                                label = { Text(mode.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipAccent.copy(alpha = 0.2f),
                                    selectedLabelColor = chipAccent
                                ),
                                modifier = Modifier.testTag("blackhole_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WireGuard-Drop Kill-Switch",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Sperrt DNS (* → 0.0.0.0) bei unerwartetem Tunnel-Abbruch",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = ehState.wireGuardDropKillSwitchArmed,
                            onCheckedChange = onToggleWireGuardKillSwitch,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.statusGreen,
                                checkedTrackColor = colors.statusGreenBg
                            ),
                            modifier = Modifier.testTag("blackhole_wg_killswitch_switch")
                        )
                    }

                    Text(
                        text = "VERSCHLÜSSELTER DOH-UPSTREAM (RFC 8484)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DohUpstream.entries.forEach { upstream ->
                            FilterChip(
                                selected = ehState.upstream == upstream,
                                onClick = { onSelectUpstream(upstream) },
                                label = { Text(upstream.name) },
                                modifier = Modifier.testTag("blackhole_upstream_${upstream.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // 4. Interactive Offline AI Domain Analyzer / Tester
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "OFFLINE KI-DOMAIN-ANALYZER (LIVE-TEST)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = colors.actionBlue,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = domainInput,
                            onValueChange = { domainInput = it },
                            placeholder = { Text("z. B. metrics.shop.de oder x8f9q2k7.xyz") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("blackhole_domain_input")
                        )
                        Button(
                            onClick = {
                                if (domainInput.isNotBlank()) {
                                    onTestDomain(domainInput, emptyList())
                                }
                            },
                            modifier = Modifier.testTag("blackhole_test_domain_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Domain analysieren",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickTestChip("Tracker") {
                            domainInput = "metrics.ad-tracker.com"
                            onTestDomain("metrics.ad-tracker.com", emptyList())
                        }
                        QuickTestChip("DGA-Malware") {
                            domainInput = "x8f9q2k7m3p1z9v4k8.invalid"
                            onTestDomain("x8f9q2k7m3p1z9v4k8.invalid", emptyList())
                        }
                        QuickTestChip("Punycode") {
                            domainInput = "xn--paypa1-secure.invalid"
                            onTestDomain("xn--paypa1-secure.invalid", emptyList())
                        }
                        QuickTestChip("CNAME-Cloak") {
                            domainInput = "data.shop.invalid"
                            onTestDomain("data.shop.invalid", listOf("omtrdc.net"))
                        }
                        QuickTestChip("FRITZ!Box") {
                            domainInput = "fritz.box"
                            onTestDomain("fritz.box", emptyList())
                        }
                        QuickTestChip("Banking WL") {
                            domainInput = "sparkasse.de"
                            onTestDomain("sparkasse.de", emptyList())
                        }
                    }
                }
            }
        }

        // 5. Live DNS Feed Header + 1-Tap RAM Clear + Legal/Compliance Dialog trigger
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIVE DNS-FEED (RAM: ${ehState.recentEvents.size}/80)",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Flüchtiger Ringpuffer • Antippen für KI-Erklärung",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.actionBlue
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (ehState.recentEvents.isNotEmpty()) {
                        TextButton(
                            onClick = onClearFeed,
                            modifier = Modifier.testTag("blackhole_clear_feed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "RAM-Feed leeren",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Leeren")
                        }
                    }
                    TextButton(
                        onClick = { showLegalDialog = true },
                        modifier = Modifier.testTag("blackhole_legal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gavel,
                            contentDescription = "Recht, Datenschutz und Lizenzen öffnen",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Recht")
                    }
                }
            }
        }

        if (ehState.recentEvents.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Radar,
                            contentDescription = null,
                            tint = colors.actionBlue
                        )
                        Text(
                            text = "Noch keine DNS-Abfragen erfasst. Nutze oben die Schnelltests oder starte den lokalen DNS-Proxy (0 automatische Netzwerkaufrufe).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(ehState.recentEvents, key = { it.id }) { entry ->
                DnsEventRow(
                    entry = entry,
                    onClick = { selectedEntry = entry }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    selectedEntry?.let { entry ->
        DnsExplanationDialog(
            entry = entry,
            onWhitelist = {
                onWhitelistDomain(entry.domain)
                selectedEntry = null
            },
            onBlacklist = {
                onBlacklistDomain(entry.domain)
                selectedEntry = null
            },
            onDismiss = { selectedEntry = null }
        )
    }

    if (showLegalDialog) {
        EventHorizonLegalDialog(onDismiss = { showLegalDialog = false })
    }
}

@Composable
private fun EventHorizonVisualizer(
    accentColor: Color,
    isActive: Boolean,
    isKillSwitch: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "event_horizon_orbit")
    val outerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isKillSwitch) 1400 else 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outer_orbit"
    )
    val innerAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isKillSwitch) 900 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "inner_orbit"
    )

    val coreBg = MaterialTheme.colorScheme.background

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val dim = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = dim * 0.44f
            val midR = dim * 0.33f
            val coreR = dim * 0.21f

            // Gravitational halo
            drawCircle(
                color = accentColor.copy(alpha = if (isActive) 0.16f else 0.08f),
                radius = dim * 0.48f,
                center = center
            )

            // Outer accretion ring
            drawArc(
                color = accentColor.copy(alpha = if (isActive) 0.9f else 0.4f),
                startAngle = if (isActive) outerAngle else 0f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(center.x - outerR, center.y - outerR),
                size = Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Inner counter-rotating photon ring
            drawArc(
                color = accentColor.copy(alpha = if (isActive) 0.6f else 0.25f),
                startAngle = if (isActive) innerAngle else 120f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(center.x - midR, center.y - midR),
                size = Size(midR * 2f, midR * 2f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Singularity core
            drawCircle(
                color = coreBg,
                radius = coreR,
                center = center
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.75f),
                radius = coreR,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }
        Icon(
            imageVector = if (isKillSwitch) Icons.Rounded.Block else Icons.Rounded.Shield,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickTestChip(
    label: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = false,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        modifier = Modifier.testTag("blackhole_preset_${label.lowercase().replace(Regex("[^a-z0-9]"), "_")}")
    )
}

@Composable
private fun DnsEventRow(
    entry: DnsEventEntry,
    onClick: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    val badgeColor = when (entry.decision) {
        BlackholeDecision.BLOCKED_LIST,
        BlackholeDecision.BLOCKED_AI,
        BlackholeDecision.BLOCKED_CNAME,
        BlackholeDecision.BLOCKED_KILL_SWITCH -> colors.dangerRed
        BlackholeDecision.AUDITED_AI -> colors.warningAmber
        BlackholeDecision.WHITELISTED,
        BlackholeDecision.LOCAL_SPLIT -> colors.actionBlue
        BlackholeDecision.ALLOWED -> colors.statusGreen
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("blackhole_event_${entry.id}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = badgeColor.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = entry.decision.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = badgeColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.domain,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.category} • ${entry.latencyMicros} µs • KI ${(entry.aiScore * 100).toInt()} %",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Text(
                text = entry.timestamp,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                color = colors.textMuted
            )
        }
    }
}

@Composable
private fun DnsExplanationDialog(
    entry: DnsEventEntry,
    onWhitelist: () -> Unit,
    onBlacklist: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("blackhole_explanation_dialog"),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "[${entry.decision.badge}] KI-Erklärung",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = if (entry.decision.isBlocked) colors.dangerRed else colors.statusGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = entry.domain,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kategorie: ${entry.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.actionBlue,
                    fontWeight = FontWeight.SemiBold
                )
                if (!entry.cnameTarget.isNullOrBlank()) {
                    Text(
                        text = "Enttarntes CNAME-Ziel: ${entry.cnameTarget}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                        color = colors.dangerRed
                    )
                }
                Text(
                    text = String.format(
                        Locale.US,
                        "KI-Score: %d %% • Shannon-Entropie H(X): %.2f • Latenz: %d µs",
                        (entry.aiScore * 100).toInt(),
                        entry.shannonEntropy,
                        entry.latencyMicros
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = entry.explanationDe,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Auswirkung: ${entry.releaseImpactDe}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onWhitelist,
                colors = ButtonDefaults.buttonColors(containerColor = colors.statusGreen),
                modifier = Modifier.testTag("blackhole_rescue_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Whitelist")
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onBlacklist,
                    border = BorderStroke(1.dp, colors.dangerRed.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("blackhole_block_button")
                ) {
                    Text("Blacklist", color = colors.dangerRed)
                }
                TextButton(onClick = onDismiss) {
                    Text("Schließen")
                }
            }
        }
    )
}

@Composable
private fun EventHorizonLegalDialog(
    onDismiss: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("blackhole_legal_dialog"),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "RECHT, DATENSCHUTZ & COMPLIANCE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = colors.actionBlue,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "MIT © 2026 Tiktakticus",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "• 100 % Defensiv & Lokal (§ 202a–c StGB): Filtert ausschließlich den eigenen lokalen DNS-Verkehr (127.0.0.1) ohne Scans fremder Systeme.\n" +
                        "• DSGVO / TDDDG Null-Telemetrie: 0 Datenübertragungen an den Entwickler, 0 Cloud-KI-Aufrufe. Live-Feed liegt ausschließlich im flüchtigen RAM (max. 80 Einträge, 1-Klick-Löschung).\n" +
                        "• Zero-MITM: Keine Installation lokaler Root-Zertifikate, keine HTTPS-Entschlüsselung.\n" +
                        "• EU AI Act Transparenz: Alle KI-Urteile sind als [KI-BLOCK]/[KI-AUDIT] markiert, mathematisch begründet und jederzeit per 1-Klick-Whitelist überstimmbar (Human-in-the-Loop).\n" +
                        "• Marken & Haftung: Kein offizielles WireGuard®-Produkt (WireGuard ist eine eingetragene Marke von Jason A. Donenfeld). Nutzung auf eigene Gefahr gemäß MIT-Lizenz.\n" +
                        "• Vollständige Dokumente im Repository unter /legal/ (PRIVACY.md, EULA_AND_DISCLAIMER_DE_EN.md, THIRD_PARTY_NOTICES.md, SECURITY.md).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Verstanden")
            }
        }
    )
}
