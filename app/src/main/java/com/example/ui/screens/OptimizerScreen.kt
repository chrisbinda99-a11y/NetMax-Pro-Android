// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.AuditFinding
import com.example.core.AuditSeverity
import com.example.core.ConfigDiffLine
import com.example.core.DiffLineType
import com.example.core.MtuFormulaBreakdown
import com.example.core.MtuOptimizerEngine
import com.example.core.NetworkPreset
import com.example.core.OverheadMode
import com.example.ui.NetMaxUiState
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OptimizerScreen(
    uiState: NetMaxUiState,
    onSelectPreset: (NetworkPreset) -> Unit,
    onSelectOverheadMode: (OverheadMode) -> Unit,
    onRunAnalysis: () -> Unit,
    onApplyOptimization: () -> Unit,
    onRestoreBackup: () -> Unit,
    onOpenPasteDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNetMaxColors.current
    val audit = uiState.auditResult
    val selectedProfile = uiState.selectedProfile

    val previewPathMtu = uiState.pmtudResult?.pathMtu ?: uiState.selectedPreset.defaultPathMtu
    val previewCalculatedMtu = MtuOptimizerEngine.calculateWireGuardMtu(
        pathMtu = previewPathMtu,
        overheadMode = uiState.selectedOverheadMode,
        preset = uiState.selectedPreset
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("optimizer_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Scientific PMTUD & Preset Configuration Card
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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = colors.actionBlue
                        )
                        Column {
                            Text(
                                text = "Wissenschaftlicher VPN-Optimizer",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Echte Path-MTU-Messung (PMTUD) & Mobilfunk-Audit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Netzwerk-Profil / Zielumgebung",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NetworkPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = uiState.selectedPreset == preset,
                                onClick = { onSelectPreset(preset) },
                                label = { Text(preset.shortLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.actionBlueBg,
                                    selectedLabelColor = colors.actionBlue
                                ),
                                modifier = Modifier.testTag("preset_${preset.name.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = uiState.selectedPreset.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "WireGuard-Overhead-Berechnung",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OverheadMode.entries.forEach { mode ->
                            val selected = uiState.selectedOverheadMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectOverheadMode(mode) },
                                label = {
                                    Text(
                                        text = if (mode == OverheadMode.IPV4_ONLY) "IPv4 (60 B)" else "Dual-Stack (80 B)",
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overhead_${mode.name.lowercase()}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.statusGreenBg,
                                    selectedLabelColor = colors.statusGreen
                                )
                            )
                        }
                    }

                    Button(
                        onClick = onRunAnalysis,
                        enabled = !uiState.isAnalyzing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_analysis_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.actionBlueStrong)
                    ) {
                        if (uiState.isAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("PMTUD-Messung & Audit läuft…")
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Wissenschaftliche Analyse starten")
                        }
                    }
                }
            }
        }

        // 2. Transparent MTU Formula Card
        item {
            val formula = audit?.formula ?: MtuFormulaBreakdown(
                measuredPathMtu = previewPathMtu,
                measurementSource = uiState.pmtudResult?.source ?: "Preset: ${uiState.selectedPreset.label}",
                overheadMode = uiState.selectedOverheadMode,
                ipHeaderBytes = uiState.selectedOverheadMode.ipHeaderBytes,
                udpHeaderBytes = uiState.selectedOverheadMode.udpHeaderBytes,
                wgHeaderBytes = uiState.selectedOverheadMode.wgHeaderBytes,
                totalOverheadBytes = uiState.selectedOverheadMode.totalOverheadBytes,
                calculatedMtu = (previewPathMtu - uiState.selectedOverheadMode.totalOverheadBytes).coerceIn(1280, 1440),
                finalRecommendedMtu = previewCalculatedMtu
            )
            MtuFormulaCard(
                formula = formula,
                probeSteps = uiState.pmtudResult?.probeSteps.orEmpty()
            )
        }

        // 3. Audit Quality Score + Findings + Diff (or Empty Prompt if no profile loaded)
        if (audit == null || selectedProfile == null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Konfigurations-Audit bereit",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Importiere im Dashboard oder direkt hier eine WireGuard-.conf, um Qualitäts-Score (0–100), CGNAT-Keepalive, PresharedKey, DNS-Audit und den Vorher/Nachher-Diff zu berechnen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onOpenPasteDialog,
                            modifier = Modifier.testTag("optimizer_paste_config_button")
                        ) {
                            Text("WireGuard .conf jetzt einfügen")
                        }
                    }
                }
            }
        } else {
            // Quality Score + Audit Findings Card
            item {
                AuditScoreAndFindingsCard(
                    profileName = selectedProfile.name,
                    currentScore = audit.qualityScore,
                    projectedScore = audit.projectedScore,
                    findings = audit.findings
                )
            }

            // Redacted Before/After Diff & 1-Tap Apply Card
            item {
                RedactedDiffAndApplyCard(
                    diffLines = audit.redactedDiff,
                    hasChanges = audit.hasChanges,
                    hasBackup = selectedProfile.backupConfig != null,
                    onApply = onApplyOptimization,
                    onRestoreBackup = onRestoreBackup
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun MtuFormulaCard(
    formula: MtuFormulaBreakdown,
    probeSteps: List<String>
) {
    val colors = LocalNetMaxColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mtu_formula_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.actionBlue.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transparente MTU-Formel",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = colors.actionBlueBg
                ) {
                    Text(
                        text = "Ziel: ${formula.finalRecommendedMtu} B",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = colors.actionBlue,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.consoleBg
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formula.formulaLine(),
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                        color = colors.statusGreen
                    )
                    Text(
                        text = "Quelle: ${formula.measurementSource}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (probeSteps.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        probeSteps.takeLast(4).forEach { step ->
                            Text(
                                text = "› $step",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditScoreAndFindingsCard(
    profileName: String,
    currentScore: Int,
    projectedScore: Int,
    findings: List<AuditFinding>
) {
    val colors = LocalNetMaxColors.current
    val scoreColor = when {
        currentScore >= 85 -> colors.statusGreen
        currentScore >= 60 -> colors.warningAmber
        else -> colors.dangerRed
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audit_score_card"),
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
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier.size(74.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        drawArc(
                            color = colors.cardElevated,
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = stroke
                        )
                        drawArc(
                            color = scoreColor,
                            startAngle = 135f,
                            sweepAngle = (currentScore / 100f) * 270f,
                            useCenter = false,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$currentScore",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                            color = scoreColor
                        )
                        Text(
                            text = "/100",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textMuted
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Qualitäts-Score: $profileName",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (projectedScore > currentScore) {
                            "Mit Optimierung erreichbar: $projectedScore / 100 (+${projectedScore - currentScore})"
                        } else {
                            "Profil ist bereits optimal abgestimmt ($currentScore / 100)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (projectedScore > currentScore) colors.statusGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                findings.forEach { finding ->
                    val tint = when (finding.severity) {
                        AuditSeverity.OK -> colors.statusGreen
                        AuditSeverity.WARNING -> colors.warningAmber
                        AuditSeverity.CRITICAL -> colors.dangerRed
                    }
                    val icon = when (finding.severity) {
                        AuditSeverity.OK -> Icons.Rounded.CheckCircle
                        AuditSeverity.WARNING -> Icons.Rounded.WarningAmber
                        AuditSeverity.CRITICAL -> Icons.Rounded.ErrorOutline
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = finding.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${finding.pointsEarned}/${finding.maxPoints}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tint
                                    )
                                }
                                Text(
                                    text = finding.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RedactedDiffAndApplyCard(
    diffLines: List<ConfigDiffLine>,
    hasChanges: Boolean,
    hasBackup: Boolean,
    onApply: () -> Unit,
    onRestoreBackup: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diff_apply_card"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, colors.borderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Vorher / Nachher Diff (Schlüssel [REDACTED])",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.consoleBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    diffLines.forEach { line ->
                        val prefix = when (line.type) {
                            DiffLineType.ADDED -> "+ "
                            DiffLineType.REMOVED -> "- "
                            DiffLineType.UNCHANGED -> "  "
                        }
                        val textColor = when (line.type) {
                            DiffLineType.ADDED -> colors.statusGreen
                            DiffLineType.REMOVED -> colors.dangerRed
                            DiffLineType.UNCHANGED -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val bgColor = when (line.type) {
                            DiffLineType.ADDED -> colors.statusGreenBg.copy(alpha = 0.45f)
                            DiffLineType.REMOVED -> colors.dangerRedBg.copy(alpha = 0.45f)
                            DiffLineType.UNCHANGED -> colors.consoleBg
                        }
                        Text(
                            text = "$prefix${line.text}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = textColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bgColor)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }

            Button(
                onClick = onApply,
                enabled = hasChanges,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apply_optimization_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.statusGreen,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoFixHigh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasChanges) "Wissenschaftliche Optimierung anwenden" else "Bereits optimal angewendet",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (hasBackup) {
                OutlinedButton(
                    onClick = onRestoreBackup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restore_backup_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Automatisches Backup wiederherstellen")
                }
            }
        }
    }
}
