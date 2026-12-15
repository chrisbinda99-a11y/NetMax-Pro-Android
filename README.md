# NetMax Pro Android // WireGuard Edition (v2.2.0)

> **Native Android WireGuard®-VPN-App mit wissenschaftlichem Path-MTU-Optimizer, 100 % lokalem Event Horizon AI DNS-Blackhole, AES-256-GCM Keystore-Tresor und strikter Zero-Phone-Home-Garantie.**

![Version](https://img.shields.io/badge/Version-2.2.0-38BDF8?style=flat-square)
![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024--36)-10B981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)
![Privacy](https://img.shields.io/badge/Telemetry-Zero--Phone--Home-10B981?style=flat-square)
![AI](https://img.shields.io/badge/Event%20Horizon%20AI-100%25%20Offline-F59E0B?style=flat-square)

---

## Was ist NetMax Pro Android?

**NetMax Pro Android** ist eine native Open-Source-App (**Kotlin + Jetpack Compose + Material 3**) für datenschutzbewusste Nutzer, die eigene **WireGuard®-Tunnel** (z. B. zur heimischen FRITZ!Box oder einem eigenen Server) zuverlässig betreiben, wissenschaftlich gegen Mobilfunk-Fragmentierung und CGNAT-Abbrüche optimieren und zusätzlich vor Tracking, CNAME-Cloaking sowie Malware-Domains schützen möchten – komplett ohne Werbung, ohne Cloud-Zwang und ohne Root-Rechte.

```mermaid
flowchart LR
    UI["Jetpack Compose Material 3 UI\n(Dashboard | Optimizer | Blackhole | System)"]
    VAULT["AES-256-GCM Android Keystore\n(vault/profiles.enc, allowBackup=false)"]
    WG["WireGuard GoBackend VpnService\n(Auto-Reconnect & Live-Telemetrie)"]
    OPT["MtuOptimizerEngine\n(ICMP DF PMTUD, 60B/80B, Audit, Backup)"]
    EH["Event Horizon AI DNS-Blackhole\n(127.0.0.1:5353 RFC 1035/8914, Offline-KI)"]
    DOH["DoH Upstream (RFC 8484)\nQuad9 / Mullvad / Cloudflare"]

    UI --> VAULT
    UI --> WG
    UI --> OPT
    UI --> EH
    WG -- "Unexpected Drop -> Kill-Switch" --> EH
    EH -- "Nur erlaubte externe Queries" --> DOH
```

---

## Funktionen im Detail

### 1. Echte WireGuard®-VPN-Engine & AES-256-Tresor (`Dashboard`)
- **Offizielles WireGuard GoBackend (`com.wireguard.android:tunnel`):** Echter nativer Android-`VpnService` mit Live-Handshake-Anzeige, Ping, MTU und RX/TX-Durchsatz.
- **Berechtigungsfreier Import & Export:** `.conf`-Import/Export via Storage Access Framework (ohne Speicherberechtigung), 100 % lokaler Offline-QR-Scanner (CameraX + ZXing Core), QR-Bild-Import via Android Photo Picker sowie direktes Einfügen aus der Zwischenablage.
- **Auto-Reconnect (Wi-Fi ↔ 5G/LTE):** Stabilisiert aktive Tunnel automatisch bei Netzwechseln via `ConnectivityManager.NetworkCallback`.
- **Zero-Phone-Home & `[REDACTED]`-Maskierung:** `0` automatische Internet-Aufrufe beim App-Start oder im Leerlauf. Externe IP-Prüfung (`api.ipify.org`) nur auf ausdrückliches Tippen auf *„Telemetrie prüfen“*. `PrivateKey`, `PresharedKey` und `PublicKey` bleiben überall als `[REDACTED]` maskiert.

### 2. Wissenschaftlicher VPN-Optimizer (`Optimizer`)
- **Path-MTU-Messung (PMTUD):** Misst per ICMP DF-Flag (`ping -M do` mit lokalem Interface-MTU-Fallback) und berechnet transparente MTU-Werte für **60 B (IPv4)** oder **80 B (Dual-Stack / IPv6-Reserve)**.
- **Konfigurations-Audit (Score 0–100):** Prüft `MTU`, `PersistentKeepalive` (`25 s` gegen Mobilfunk-CGNAT), `PresharedKey`, DNS- & `AllowedIPs`-Einstellungen und zeigt alle Änderungen als `[REDACTED]` Vorher/Nachher-Diff.
- **1-Klick-Backup & Rollback:** Vor jeder Optimierung wird automatisch ein verschlüsseltes Backup gesichert, das sich mit einem Tippen wiederherstellen lässt.

### 3. Event Horizon AI DNS-Blackhole (`Blackhole`)
- **Lokaler RFC-1035 DNS-Proxy (Zero-MITM, kein Root):** Antwortet auf gesperrte Domains sofort mit `0.0.0.0` (A) / `::` (AAAA) inkl. **RFC 8914 Extended DNS Error** (`15 Blocked` / `17 Filtered`). Keine lokalen Root-Zertifikate, keine HTTPS-Entschlüsselung.
- **Sub-Millisekunden Reversed-Domain-Trie & Zero-Breakage-Whitelist:** Schützt Online-Banking, OCSP/CRL-Zertifikate, NTP-Zeitserver, Core-Logins sowie lokale Netze (`fritz.box`, `*.local`, RFC 1918) vor Fehlblockaden. Lokale Hostnamen werden niemals an externe DoH-Server weitergeleitet.
- **100 % Offline On-Device KI (< 2 ms):** Erkennt kryptische DGA-Malware per Shannon-Entropie $H(X)$, Tracker-N-Gramme, periodisches Beaconing, Levenshtein Typo-Squatting & Punycode (`xn--`), verstecktes **CNAME-Cloaking** und lernt manuelle Whitelist-Rettungen lokal (adaptives Anti-Breakage).
- **WireGuard-Drop Kill-Switch & RAM-Privatsphäre:** Sperrt bei unerwartetem Tunnel-Abbruch sofort alle DNS-Anfragen (`* → 0.0.0.0`) bis zur Wiederverbindung. Live-Feed liegt ausschließlich im flüchtigen RAM (max. 80 Einträge) mit 1-Klick-Löschung, deutscher KI-Erklärung, 5-Minuten-Pause und integriertem Recht-&-Datenschutz-Dialog.

### 4. Android Anti-Doze Guard & Diagnose-Konsole (`System`)
- Echte `ConnectivityManager`-Netzwerktelemetrie, `PowerManager`-Akku-Status, 1-Klick-Sprung in Android-Akku-Ausnahmen (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`) & Android-VPN-Menü (`ACTION_VPN_SETTINGS` für Always-On VPN) sowie anonymisierte Live-Konsole.

---

## Systemvoraussetzungen

- **Betriebssystem:** Android 7.0+ (API 24 bis API 36, optimiert für Android 13–16 inkl. Edge-to-Edge & Tablets/Foldables ab `600 dp`)
- **Root-Rechte:** **Nicht erforderlich**
- **Speicherbedarf:** ~25 MB installiert
- **Build-Umgebung (nur beim Selbst-Kompilieren):** Java 21 (Temurin JDK) + Android SDK (API 36)

---

## Installation & APK-Download (3 Schritte)

### Weg A: Vollautomatisch über GitHub Actions (ohne Android Studio)
1. Pushe dieses Repository auf GitHub.
2. Öffne **Actions → Build NetMax Pro Android APK → neuester Lauf** und lade das Artifact **`NetMaxPro-Android-debug-apk`** herunter (enthält `NetMaxPro-Android-debug.apk`, `SHA256SUMS.txt`, `sbom.cdx.json` und `sbom.spdx.json`).
3. Kopiere die APK auf dein Android-Smartphone, tippe sie an und erlaube einmalig *„Aus dieser Quelle installieren“*.

### Weg B: Lokal bauen (`1_KLICK_BUILD_APK.bat`)
1. Stelle sicher, dass **Java 21 (Temurin JDK)** und das **Android SDK** installiert sind.
2. Doppelklicke auf **`1_KLICK_BUILD_APK.bat`** – alle Unit-/UI-Tests laufen durch und die fertige **`NetMaxPro-Android-debug.apk`** landet direkt im Projekt-Stammverzeichnis.

### Weg C: Obtainium / F-Droid / IzzyOnDroid
Fertige Metadaten und Konfigurationen liegen in `release/obtainium/netmaxpro-obtainium.json`, `release/fdroid/com.aistudio.netmaxpro.wgx7kp.yml` sowie `fastlane/metadata/android/`.

---

## Schnellstart-Anleitung & FAQ

> Das vollständige Offline-Benutzerhandbuch mit allen Screens, Workflows und Fehlerlösungen findest du in **[`docs/MANUAL_DE.md`](docs/MANUAL_DE.md)** (Deutsch) und **[`docs/MANUAL_EN.md`](docs/MANUAL_EN.md)** (English) sowie direkt in der App über **`?`**.

1. **Profil importieren:** Im Tab **Dashboard** per `.conf`, Offline-`QR-Code` (FRITZ!Box) oder `Einfügen` importieren.
2. **Tunnel optimieren:** Im Tab **Optimizer** Netzprofil + Overhead (`80 B` empfohlen) wählen → *„Wissenschaftliche Analyse starten“* → *„Anwenden“*.
3. **DNS-Schutz nutzen:** Im Tab **Blackhole** Modus (*Wissenschaftlich*, *KI-Strikt*, *Kill-Switch*) & DoH-Upstream wählen oder Domains direkt im Offline-Tester prüfen.
4. **Handshake-FAQ (FRITZ!Box Heim-WLAN):** Im eigenen FRITZ!Box-WLAN blockieren viele Router das interne Zurückleiten (**NAT-Loopback**), weshalb *„Kein Handshake“* dort normal ist. Zum echten Test WLAN am Smartphone kurz **AUS** (5G/LTE), Tunnel starten und kurz eine Webseite laden → Anzeige springt auf **`vor 1 s`**.
5. **Verbindung im Standby stabil halten:** Im Tab **System** → *„Akku-Optimierung freigeben“* → *Nicht einschränken* sowie im Optimizer `PersistentKeepalive = 25 s` aktivieren.

---

## Datenschutz, Hash-Prüfung & Projekt-Dokumente

### SHA-256 Integritätsprüfung
```bash
sha256sum -c SHA256SUMS.txt
```
```powershell
Get-FileHash .\NetMaxPro-Android-debug.apk -Algorithm SHA256
```

### Alle Tests, Privacy-Sanitizer & Release-Checks lokal ausführen
```bash
./gradlew :app:testDebugUnitTest
python3 tools/github-clean/clean_for_github.py
python3 release/verify_android_release.py
```

### Dokumentation, Recht, Privacy-Sanitizer & Release-Dateien
- Benutzerhandbücher: [`docs/MANUAL_DE.md`](docs/MANUAL_DE.md) · [`docs/MANUAL_EN.md`](docs/MANUAL_EN.md)
- Datenschutz & Recht: [`legal/PRIVACY.md`](legal/PRIVACY.md) · [`legal/EULA_AND_DISCLAIMER_DE_EN.md`](legal/EULA_AND_DISCLAIMER_DE_EN.md) · [`legal/SECURITY.md`](legal/SECURITY.md) · [`legal/THIRD_PARTY_NOTICES.md`](legal/THIRD_PARTY_NOTICES.md) · [`legal/IMPRINT_TEMPLATE_DE.md`](legal/IMPRINT_TEMPLATE_DE.md)
- GitHub-Daten-Säuberung & Secret-Scan: [`tools/github-clean/clean_for_github.py`](tools/github-clean/clean_for_github.py) · [`tools/github-clean/CLEAN_FOR_GITHUB.bat`](tools/github-clean/CLEAN_FOR_GITHUB.bat) · [`.gitleaks.toml`](.gitleaks.toml)
- Multi-Plattform-Release-Paket: [`release/PLATFORM_DESCRIPTIONS_DE_EN.md`](release/PLATFORM_DESCRIPTIONS_DE_EN.md) · [`release/GITHUB_REPO_META.md`](release/GITHUB_REPO_META.md) · [`release/UPLOAD_SAFETY_CHECKLIST.md`](release/UPLOAD_SAFETY_CHECKLIST.md) · [`release/verify_android_release.py`](release/verify_android_release.py)
- Projekt-Historie & Mitwirkung: [`CHANGELOG.md`](CHANGELOG.md) · [`CONTRIBUTING.md`](CONTRIBUTING.md) · [`LICENSE`](LICENSE)

---

## Lizenz & Markenhinweis
- **Lizenz & Copyright:** `MIT © 2026 Tiktakticus` (vollständiger Text in [`LICENSE`](LICENSE)).
- **Markenhinweis:** Kein offizielles WireGuard®-Produkt · WireGuard ist eine eingetragene Marke von Jason A. Donenfeld. Android™ und Google Play sind Marken der Google LLC. FRITZ!Box® ist eine eingetragene Marke der AVM GmbH.
- **Haftungsausschluss:** Nutzung auf eigene Gefahr (keine Gewährleistung gemäß MIT-Lizenz).
- **Entwickler-Avatar (optional):** Lege ein Bild (`96×96 px`, `.webp`/`.png`) als `app/src/main/res/drawable/tiktakticus_avatar.webp` ab – die App zeigt es automatisch im Footer und Info-Dialog an.
