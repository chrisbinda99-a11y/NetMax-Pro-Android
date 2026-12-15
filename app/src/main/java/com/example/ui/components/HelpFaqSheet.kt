// SPDX-License-Identifier: MIT
// Copyright (c) 2026 Tiktakticus

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalNetMaxColors
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpFaqBottomSheet(
    onDismiss: () -> Unit
) {
    val colors = LocalNetMaxColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("help_faq_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bedienungsanleitung & FAQ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "NetMax Pro Android // WireGuard Edition v2.2.0",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = colors.actionBlue
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_help_sheet_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close_dialog),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            GuideStepCard(
                stepBadge = "SCHRITT 1",
                icon = Icons.Rounded.QrCodeScanner,
                accent = colors.actionBlue,
                title = "WireGuard .conf oder FRITZ!Box QR-Code importieren",
                body = "1. Öffne im Tab „Dashboard“ den Bereich „WireGuard-Profile (Tresor)“.\n" +
                    "2. Wähle „.conf“ (Import über den Android-Dateimanager ohne Speicher-Berechtigung), „QR-Code“ (100 % Offline-Kamera oder QR-Screenshot per Photo Picker – ideal für FRITZ!Box) oder „Einfügen“.\n" +
                    "3. Dein Profil wird sofort lokal per AES-256-GCM im Android Keystore verschlüsselt gespeichert.\n" +
                    "4. Tippe auf den großen Start-Button und bestätige einmalig den Android-VPN-Dialog."
            )

            GuideStepCard(
                stepBadge = "SCHRITT 2",
                icon = Icons.Rounded.Science,
                accent = colors.statusGreen,
                title = "Wissenschaftlicher VPN-Optimizer (PMTUD & MTU)",
                body = "1. Wechsle in den Tab „VPN-Optimizer“ und wähle dein Zielprofil (z. B. „5G / LTE“ für Mobilfunk-CGNAT/464XLAT oder „WLAN / PPPoE“ für DSL/FRITZ!Box).\n" +
                    "2. Wähle den Overhead: 60 B (reines IPv4) oder 80 B (Dual-Stack & IPv6-Reserve, empfohlen).\n" +
                    "3. Tippe auf „Wissenschaftliche Analyse starten“: Die App misst per ICMP DF-Flag (mit Interface-Fallback) die echte Path-MTU, berechnet die transparente Formel und zeigt deinen Qualitäts-Score (0–100) inkl. Keepalive- (25 s), PSK- und DNS-Audit.\n" +
                    "4. Prüfe die Vorher/Nachher-Diff-Ansicht (alle Schlüssel bleiben [REDACTED]) und tippe auf „Wissenschaftliche Optimierung anwenden“. Ein verschlüsseltes Backup wird automatisch angelegt."
            )

            GuideStepCard(
                stepBadge = "SCHRITT 3",
                icon = Icons.Rounded.BatteryChargingFull,
                accent = colors.warningAmber,
                title = "Anti-Doze (Akku-Ausnahme) & Always-On VPN aktivieren",
                body = "Wechsle in den Tab „System & Konsole“:\n" +
                    "• Anti-Doze Guard: Tippe auf „Akku-Optimierung freigeben“ und erlaube „Nicht einschränken / Keine Einschränkungen“, damit Android den WireGuard-Tunnel im Standby nicht abwürgt.\n" +
                    "• Always-On VPN & Kill-Switch: Tippe auf „Android VPN-Menü“, wähle das Zahnrad neben NetMax Pro und aktiviere „Durchgehend aktives VPN“ (optional auch „Verbindungen ohne VPN blockieren“)."
            )

            GuideStepCard(
                stepBadge = "SCHRITT 4 • FAQ",
                icon = Icons.Rounded.Handshake,
                accent = colors.statusGreen,
                title = "Was ist der Handshake? Warum „Kein Handshake“ im Heim-WLAN?",
                body = "WireGuard ist zustandslos und tauscht erst kryptografische Schlüssel aus, sobald Daten fließen. Zeigt die Statuskarte „vor X s“, ist die verschlüsselte Verbindung zum Server bewiesen.\n\n" +
                    "Wichtig bei eigener FRITZ!Box: Wenn dein Smartphone zu Hause im eigenen FRITZ!Box-WLAN hängt und gleichzeitig den VPN-Tunnel zu genau dieser FRITZ!Box startet, blockiert der Router oft das interne Zurückleiten (NAT-Loopback) – „Kein Handshake“ ist dort völlig normal!\n\n" +
                    "So testest du den echten Tunnel in 5 Sekunden:\n" +
                    "1. Schalte WLAN am Smartphone kurz AUS (auf 5G / LTE wechseln).\n" +
                    "2. Tippe auf „Tunnel starten“ oder „Neustart“.\n" +
                    "3. Öffne kurz eine Webseite – die Anzeige springt auf „vor 1 s“."
            )

            GuideStepCard(
                stepBadge = "SCHRITT 5 • EVENT HORIZON",
                icon = Icons.Rounded.Radar,
                accent = colors.actionBlue,
                title = "Event Horizon AI DNS-Blackhole (Offline-KI & Kill-Switch)",
                body = "Im Tab „Blackhole“ arbeitet eine 100 % lokale RFC-1035 DNS-Blackhole-Engine (ohne Root, ohne HTTPS-MITM, 0 Cloud-Aufrufe):\n" +
                    "• Zero-Breakage-Whitelist: Online-Banking, OCSP-Zertifikate, NTP-Zeitserver, Core-Logins und lokale Netze (fritz.box, *.local) werden niemals versehentlich blockiert.\n" +
                    "• Offline-KI (< 2 ms): Erkennt kryptische DGA-Malware per Shannon-Entropie, Tracker-Subdomains, periodisches Beaconing, Typo-Squatting/Punycode (xn--) und getarntes CNAME-Cloaking.\n" +
                    "• WireGuard-Drop Kill-Switch: Bricht der VPN-Tunnel unerwartet ab, sperrt Event Horizon sofort alle DNS-Anfragen auf 0.0.0.0 und entsperrt automatisch bei sauberem Reconnect.\n" +
                    "• 1-Klick-Rettung & 5-Minuten-Pause: Tippe auf jeden Eintrag im Live-Feed für die deutsche KI-Erklärung und rette Domains sofort auf deine Whitelist."
            )

            GuideStepCard(
                stepBadge = "DATENSCHUTZ",
                icon = Icons.Rounded.Lock,
                accent = colors.actionBlue,
                title = "Zero-Phone-Home & Sicherheit",
                body = "• 0 ausgehende Internet-Aufrufe beim App-Start oder im Leerlauf.\n" +
                    "• Externe IP-Prüfung (api.ipify.org) erfolgt ausschließlich auf dein Tippen auf „Telemetrie prüfen“.\n" +
                    "• PrivateKey, PresharedKey und PublicKey werden in UI, Diffs, Konsole und beim Kopieren immer als [REDACTED] maskiert.\n" +
                    "• Optimierte .conf-Dateien lassen sich über „Export .conf“ oder „Teilen“ auch parallel in der offiziellen WireGuard-App nutzen."
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_license_card"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, colors.actionBlue.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TiktakticusAvatar(size = 60.dp, borderWidth = 1.5.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "INFO & LIZENZ",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = colors.actionBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "MIT © 2026 Tiktakticus",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "NetMax Pro Android // WireGuard Edition v2.2.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Kein offizielles WireGuard®-Produkt · WireGuard ist eine eingetragene Marke von Jason A. Donenfeld.\n" +
                            "Nutzung auf eigene Gefahr (keine Gewährleistung gemäß MIT-Lizenz).\n\n" +
                            "Verwendete Open-Source-Bibliotheken (Apache-2.0):\n" +
                            "• com.wireguard.android:tunnel (WireGuard GoBackend)\n" +
                            "• Android Jetpack Compose & Material 3\n" +
                            "• AndroidX CameraX (lokaler QR-Scanner)\n" +
                            "• ZXing Core (Offline-QR-Decodierung)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun GuideStepCard(
    stepBadge: String,
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stepBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
