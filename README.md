# NetMax Pro Android // WireGuard Edition (v2.2.0)

Native Android-App (**Kotlin + Jetpack Compose + Material 3**) – mit echter WireGuard-VPN-Engine (`com.wireguard.android:tunnel` / `GoBackend`), wissenschaftlichem Path-MTU-/Config-Optimizer, integriertem **Event Horizon AI DNS-Blackhole** (100 % Offline-KI, Zero-MITM, Zero-Breakage) und echtem Android Anti-Doze Guard.

---

## Datenschutz & Grundprinzipien
- **Zero-Phone-Home:** `0` automatische Internet-Aufrufe beim App-Start oder im Leerlauf (kein Tracking, keine Analytics, kein automatischer IP-Check).
- **Manuelle IP-Telemetrie:** `api.ipify.org` wird ausschließlich nach explizitem Tippen auf **„Telemetrie prüfen“** abgefragt.
- **Lokaler AES-256-GCM Tresor:** Alle WireGuard-Profile & Backups liegen verschlüsselt im Android Keystore (`vault/profiles.enc`) – komplett ohne Cloud-Backup (`allowBackup="false"`). Temporäre Export-Caches werden beim Start und beim Löschen eines Profils automatisch bereinigt.
- **Strikte Key-Maskierung:** `PrivateKey`, `PresharedKey` und `PublicKey` werden in der UI, in Vorher/Nachher-Diffs, in der Live-Diagnose-Konsole und beim Kopieren in die Zwischenablage **immer** als `[REDACTED]` maskiert.
- **Keine Fake-Funktionen:** Ausschließlich echte, technisch wirksame Android-APIs (`GoBackend` `VpnService`, `ConnectivityManager.NetworkCallback`, `PowerManager.isIgnoringBatteryOptimizations()`, `Settings.ACTION_VPN_SETTINGS`, ICMP DF-Flag PMTUD).

---

## 3-Schritte-Anleitung: APK aufs Android-Smartphone installieren

### Weg A: Vollautomatisch über GitHub Actions (ohne lokales Android Studio!)
1. **Repository auf GitHub hochladen:** Pushe dieses Projekt in dein eigenes GitHub-Repository.
2. **APK herunterladen:** Öffne auf GitHub den Tab **Actions → Build NetMax Pro Android APK → neuester Lauf** (oder klicke rechts auf *Run workflow*) und lade unten das Artifact **`NetMaxPro-Android-debug-apk`** herunter (entpacke die ZIP → `NetMaxPro-Android-debug.apk`).
3. **Auf Android installieren:** Kopiere `NetMaxPro-Android-debug.apk` auf dein Smartphone (z. B. per USB oder lokalem WLAN), tippe die Datei an und erlaube einmalig *„Aus dieser Quelle installieren“*.

### Weg B: Lokal unter Windows (1-Klick-Skript)
1. Stelle sicher, dass **Java 21 (Temurin JDK)** und das **Android SDK** installiert sind.
2. Doppelklicke auf **`1_KLICK_BUILD_APK.bat`** im Projekt-Stammverzeichnis (prüft Java & Android SDK, führt alle Tests aus und baut die APK).
3. Nach dem erfolgreichen Durchlauf liegt die fertige **`NetMaxPro-Android-debug.apk`** direkt neben dem Skript.

---

## Bedienungsanleitung (Kurzfassung – auch in der App über `?`)

### 1. WireGuard-`.conf` oder FRITZ!Box-QR-Code importieren
- Im Tab **Dashboard** auf **`.conf`** (Android Storage Access Framework, ohne Speicherberechtigung), **`QR-Code`** (100 % Offline-Kamera oder QR-Screenshot per Photo Picker) oder **`Einfügen`** tippen.
- Über **`Export .conf`** oder **`Teilen`** kannst du optimierte Konfigurationen jederzeit auch in der offiziellen WireGuard-App nutzen.

### 2. Wissenschaftlichen VPN-Optimizer anwenden (PMTUD & MTU)
- Im Tab **VPN-Optimizer** das Zielprofil (*Auto-PMTUD*, *Mobilfunk 5G/LTE*, *Heim-WLAN/PPPoE* oder *Ethernet/Standard*) sowie den Overhead (*IPv4 60 B* oder *Dual-Stack / IPv6-Reserve 80 B*) wählen.
- Auf **„Wissenschaftliche Analyse starten“** tippen → prüft Path-MTU (`ping -M do` mit Interface-MTU-Fallback), `PersistentKeepalive` (`25 s` gegen Mobilfunk-CGNAT), `PresharedKey`, DNS- & IPv6-Konflikte sowie `AllowedIPs` und zeigt Score (`0–100`) samt `[REDACTED]`-Diff.
- Mit **„Wissenschaftliche Optimierung anwenden“** übernehmen (ein verschlüsseltes Backup wird automatisch angelegt und lässt sich mit 1 Tippen wiederherstellen).

### 3. Android Anti-Doze & Always-On VPN aktivieren
- Im Tab **System & Konsole**:
  - **Akku-Optimierung freigeben:** Öffnet die Android-Akku-Ausnahme (`PowerManager`), damit der VPN-Tunnel im Standby nicht durch Doze-Mode pausiert wird.
  - **Android VPN-Menü:** Öffnet direkt `Settings.ACTION_VPN_SETTINGS` für *Durchgehend aktives VPN (Always-On)* und *Verbindungen ohne VPN blockieren (Kill-Switch)*.

### 4. Handshake-FAQ (FRITZ!Box & Heim-WLAN)
Wenn du zu Hause direkt im WLAN deiner eigenen **FRITZ!Box** bist und gleichzeitig den WireGuard-Tunnel zu genau dieser FRITZ!Box startest, blockieren viele Router das interne Zurückleiten (**NAT-Loopback**). *„Kein Handshake“* ist im eigenen Heim-WLAN daher völlig normal.

**Echter Tunnel-Test in 5 Sekunden:**
1. **WLAN am Smartphone kurz AUS** schalten (auf **5G / LTE** wechseln).
2. In NetMax Pro auf **Tunnel starten** (oder **Neustart**) tippen.
3. Kurz eine Webseite öffnen – die Handshake-Anzeige springt auf **`vor 1 s`**.

### 5. Event Horizon AI DNS-Blackhole (Tab „Blackhole“)
- **Lokaler RFC-1035 DNS-Proxy (Zero-MITM, kein Root):** Antwortet auf gesperrte Tracker/Malware verzögerungsfrei mit `0.0.0.0` (A) / `::` (AAAA) inkl. **RFC 8914 Extended DNS Error** (`15 Blocked` / `17 Filtered`). Erlaubte Anfragen werden auf Wunsch verschlüsselt via **RFC 8484 DoH** (Quad9 / Mullvad / Cloudflare) weitergeleitet und auf verstecktes **CNAME-Cloaking** geprüft.
- **Sub-Millisekunden Reversed-Domain-Trie & Zero-Breakage-Whitelist:** Schützt Online-Banking, OCSP/CRL-Zertifikatsprüfungen, NTP-Zeitserver, Core-Logins sowie lokale Netze (`fritz.box`, `*.local`, RFC 1918) automatisch vor Fehlblockaden.
- **100 % Offline On-Device KI (< 2 ms, Zero-Phone-Home):** Analysiert Domains direkt auf dem Gerät via Shannon-Entropie $H(X)$ (DGA-Malware), lexikalischem N-Gramm-Modell, periodischem Beaconing-Detektor, Levenshtein Typo-Squatting & Punycode (`xn--`) sowie adaptivem Anti-Breakage-Lernen.
- **WireGuard-Drop Kill-Switch:** Bei unerwartetem Abbruch des WireGuard-Tunnels sperrt Event Horizon automatisch alle DNS-Anfragen (`* → 0.0.0.0`) und entsperrt nach sauberer Wiederverbindung.
- **1-Tap Moduswahl & 5-Minuten-Pause:** Wechsel zwischen *Wissenschaftlich (Zero-Breakage)*, *KI-Strikt* und *Notfall-Kill-Switch* sowie deutsche KI-Erklärung + 1-Klick-Whitelist/Blacklist direkt im Live-Feed.

---

## Projektstruktur & Tests
- `app/src/main/java/com/example/core/`: `KeyRedactor`, `WireGuardConfigParser`, `MtuOptimizerEngine`, `SecureProfileStorage`, `DiagnosticLogger`, `ZeroPhoneHomeGuard`, `NetworkTelemetryCollector`
- `app/src/main/java/com/example/dnsblackhole/`: `DnsWireCodec` (RFC 1035 + RFC 8914 EDE), `ReversedDomainTrie` & `BuiltInBlackholeRules`, `AiDomainAnalyzer` (100 % Offline-KI), `EventHorizonEngine` (UDP-Proxy, DoH, CNAME-Cloaking, WireGuard-Kill-Switch)
- `app/src/main/java/com/example/vpn/`: `WireGuardController` (`GoBackend`), `NetMaxTunnelService` (Foreground-Status-Notification), `QrCodeDecoder` (100 % offline ZXing)
- `app/src/main/java/com/example/ui/`: Material 3 Navy/Slate Theme, `NetMaxViewModel`, `DashboardScreen`, `OptimizerScreen`, `EventHorizonScreen`, `SystemConsoleScreen`, `HelpFaqBottomSheet`, `QrScannerDialog`
- `.github/workflows/build-android-apk.yml`: Automatischer Test-, SBOM-, SHA256-, Attestation- & APK-Builder auf GitHub Actions
- `legal/`: Komplettes DE/EN Rechts- & Compliance-Paket (`PRIVACY.md`, `EULA_AND_DISCLAIMER_DE_EN.md`, `THIRD_PARTY_NOTICES.md`, `SECURITY.md`, `IMPRINT_TEMPLATE_DE.md`)
- `release/` & `fastlane/metadata/android/`: Upload-Pakete für F-Droid/IzzyOnDroid, Obtainium, Google Play (Data Safety & Store Kit), Portale (`pad_android_metadata.xml`), `UPLOAD_SAFETY_CHECKLIST.md` & `verify_android_release.py`
- `1_KLICK_BUILD_APK.bat`: Lokales Build-Skript (reines ASCII + CRLF)
- Alle Unit- & Robolectric-UI-Tests ausführen: `./gradlew :app:testDebugUnitTest`
- Release- & Compliance-Check ausführen: `python3 release/verify_android_release.py`

---

## Lizenz, Marken- & Open-Source-Hinweise
- **Lizenz & Copyright:** `MIT © 2026 Tiktakticus` (vollständiger Lizenztext siehe [`LICENSE`](LICENSE)).
- **Markenhinweis:** Kein offizielles WireGuard®-Produkt · WireGuard ist eine eingetragene Marke von Jason A. Donenfeld.
- **Haftungsausschluss:** Nutzung auf eigene Gefahr (keine Gewährleistung gemäß MIT-Lizenz).
- **Verwendete Open-Source-Bibliotheken (Apache-2.0):**
  - `com.wireguard.android:tunnel` (WireGuard GoBackend)
  - Android Jetpack Compose & Material 3
  - AndroidX CameraX
  - ZXing Core (100 % Offline-QR-Decodierung)
- **Entwickler-Avatar (optional):** Lege dein Avatar-Bild (empfohlen `96×96 px`, `.webp` oder `.png`) als `app/src/main/res/drawable/tiktakticus_avatar.webp` ab – die App lädt es automatisch im Copyright-Footer (`22 dp`) und im Info-&-Lizenz-Bereich (`60 dp`).
