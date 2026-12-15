# Benutzerhandbuch – NetMax Pro Android // WireGuard Edition (v2.2.0)

Dieses Offline-Handbuch erklärt alle vier Bereiche, Schalter, Algorithmen und Fehlerbehebungen von **NetMax Pro Android (v2.2.0)** inklusive des **Event Horizon AI DNS-Blackhole**-Moduls.

---

## 1. Übersicht & Architektur

NetMax Pro Android ist eine native Android-App (**Kotlin + Jetpack Compose + Material 3**, Android 7.0+ / API 24–36) mit vier Haupt-Tabs (auf Smartphones als untere Navigationsleiste, auf Tablets/Foldables ab `600 dp` als seitliche NavigationRail) und einer permanent sichtbaren **Status-Kopfzeile** (`TopStatusBar` mit Live-Verbindungsstatus, Ping, MTU, Handshake-Alter und `?`-Hilfe-Button).

- **Zero-Phone-Home:** Beim App-Start und im Leerlauf erfolgen **0 automatische Internet-Aufrufe**.
- **AES-256-GCM Tresor:** Alle WireGuard-Profile und Backups werden lokal im Android Keystore verschlüsselt (`vault/profiles.enc`, `android:allowBackup="false"`).
- **Strikte Schlüssel-Maskierung:** `PrivateKey`, `PresharedKey` und `PublicKey` erscheinen in der App, in Vorher/Nachher-Diffs, in der Diagnose-Konsole und in der Zwischenablage immer als `[REDACTED]`.

---

## 2. Tab 1: Dashboard (WireGuard-Tunnel & Tresor)

### 2.1 WireGuard-Profil importieren
Im Abschnitt **„WireGuard-Profile (Tresor)“** stehen drei berechtigungsfreie Importwege zur Verfügung:
1. **`.conf`:** Öffnet den Android-Dateimanager (Storage Access Framework – ohne Speicherberechtigung). Wähle eine gültige WireGuard-`.conf`-Datei.
2. **`QR-Code`:** Startet den 100 % lokalen Offline-QR-Scanner (CameraX + ZXing Core – ideal für FRITZ!Box). Alternativ kannst du über **„QR-Bild aus Galerie wählen (Photo Picker)“** einen QR-Screenshot ohne Speicherberechtigung einlesen.
3. **`Einfügen`:** Öffnet einen Dialog zum Einfügen einer WireGuard-Konfiguration aus der Zwischenablage (`[Interface]` / `[Peer]`).

### 2.2 Tunnel starten, stoppen & neu starten
- **Großer Power-Button (`Tunnel starten` / `Tunnel trennen`):** Startet bzw. beendet den WireGuard-Tunnel über die offizielle `com.wireguard.android:tunnel` (`GoBackend`)-Engine. Beim ersten Start fragt Android einmalig nach der System-VPN-Freigabe.
- **Neustart-Button:** Trennt den Tunnel sauber und verbindet ihn nach 250 ms neu (nützlich nach Netzwechseln oder MTU-Anpassungen).
- **Auto-Reconnect (Wi-Fi ↔ 5G/LTE):** Überwacht Netzwechsel via `ConnectivityManager.NetworkCallback` und stabilisiert den aktiven Tunnel automatisch.
- **Export `.conf` / Teilen:** Exportiert oder teilt die optimierte Konfiguration (z. B. zur Nutzung in der offiziellen WireGuard-App). Temporäre Export-Caches werden beim App-Start und beim Löschen eines Profils automatisch entfernt.

### 2.3 Manuelle IP-Telemetrie
- Tippe auf **„Telemetrie prüfen“**, um einmalig die aktuelle externe IPv4/IPv6-Adresse sowie Antwortzeit über `https://api.ipify.org` zu prüfen. Ohne dein Tippen erfolgt niemals ein automatischer IP-Check.

---

## 3. Tab 2: Optimizer (Wissenschaftlicher VPN-Optimizer)

Der Optimizer verbessert Durchsatz und Stabilität gegen Paketfragmentierung, CGNAT-Timeouts und IPv6-Overhead:

1. **Zielprofil wählen:**
   - *Auto-PMTUD (Gemessen)*
   - *Mobilfunk 5G / LTE* (typisch 1420 B Pfad-MTU durch 464XLAT/CGNAT)
   - *Heim-WLAN / PPPoE (DSL / FRITZ!Box)* (typisch 1492 B Pfad-MTU)
   - *Ethernet / Standard* (1500 B Pfad-MTU)
2. **Overhead-Modus wählen:**
   - *IPv4 (60 B)*: `20 B IPv4 + 8 B UDP + 32 B WireGuard`
   - *Dual-Stack / IPv6-Reserve (80 B, empfohlen)*: `40 B IPv6 + 8 B UDP + 32 B WireGuard`
3. **„Wissenschaftliche Analyse starten“:**
   - Führt eine ICMP-DF-Flag Path-MTU-Messung (`ping -M do`) gegen deinen VPN-Endpoint (mit lokalem Interface-MTU-Fallback) durch.
   - Berechnet die transparente MTU-Formel, bewertet `PersistentKeepalive` (`25 s` empfohlen gegen Mobilfunk-NAT-Drop), `PresharedKey`, DNS- & `AllowedIPs`-Einstellungen und vergibt einen Qualitäts-Score (`0–100`).
   - Zeigt alle Änderungen in einer `[REDACTED]` Vorher/Nachher-Diff-Ansicht.
4. **„Wissenschaftliche Optimierung anwenden“:**
   - Legt vor dem Überschreiben automatisch ein verschlüsseltes Backup des Originalprofils an.
   - Ist der Tunnel aktiv, wird er automatisch mit den neuen Werten neu gestartet.
   - Über **„Backup wiederherstellen“** kehrst du jederzeit mit 1 Tippen zur vorherigen Konfiguration zurück.

---

## 4. Tab 3: Blackhole (Event Horizon AI DNS-Blackhole)

Das Event Horizon Modul filtert unerwünschte Tracker, Werbung, CNAME-Cloaking und Malware **100 % lokal auf DNS-Ebene** – ohne Root und ohne HTTPS-Aufbrechung (Zero-MITM):

### 4.1 Steuerung & Modi
- **Proxy starten / stoppen:** Startet den lokalen RFC-1035 UDP DNS-Blackhole-Proxy auf `127.0.0.1:5353` (automatischer Ausweichport bei Belegung). Blockierte Domains erhalten sofort `0.0.0.0` (A) / `::` (AAAA) inkl. **RFC 8914 Extended DNS Error** (`15 Blocked` / `17 Filtered`).
- **5 Min. Pause / Fortsetzen:** Pausiert die Filterung temporär für 5 Minuten (Zero-Breakage-Bypass), falls eine Seite vorübergehend einen Tracker benötigt.
- **1-Tap Schutz-Modi:**
  - *Wissenschaftlich (Zero-Breakage):* Blockiert eindeutige Sperrlistentreffer, CNAME-Cloaking und KI-Bedrohungen ab Score `>= 90 %`; Graubereich (`60–89 %`) wird nur als `[KI-AUDIT]` markiert.
  - *KI-Strikt:* Blockiert KI-Verdachtsfälle bereits ab `60 %`.
  - *Kill-Switch:* Blockiert sofort sämtliche externen DNS-Anfragen auf `0.0.0.0` / `::`.
- **WireGuard-Drop Kill-Switch:** Wenn aktiviert, löst ein unerwarteter Abbruch des WireGuard-Tunnels sofort den Notfall-Kill-Switch aus und hebt ihn bei sauberer Wiederverbindung automatisch wieder auf.
- **DoH-Upstream (RFC 8484):** Verschlüsselte Weiterleitung erlaubter, nicht-lokaler Anfragen über **Quad9**, **Mullvad** oder **Cloudflare**. Lokale Namen (`fritz.box`, `*.local`, RFC 1918) verlassen das Gerät niemals Richtung externem DoH.

### 4.2 Offline KI-Analyzer, Live-Feed & 1-Klick-Rettung
- **Live-Test:** Gib eine beliebige Domain ein oder nutze die Schnelltest-Chips (`Tracker`, `DGA-Malware`, `Punycode`, `CNAME-Cloak`, `FRITZ!Box`, `Banking WL`).
- **Live-DNS-Feed (RAM-Ringpuffer, max. 80 Einträge):** Tippe auf jeden Eintrag für die deutsche KI-Erklärung (Kategorie, KI-Score, Shannon-Entropie $H(X)$, Latenz in µs) und rette Domains per **1-Klick-Whitelist** (inkl. lokalem adaptiven Anti-Breakage-Lernen) oder blockiere sie per **Blacklist**.
- **„Leeren“:** Löscht den flüchtigen RAM-Feed sofort mit einem Tippen.
- **„Recht“:** Öffnet den integrierten Datenschutz-, EU-AI-Act-, Marken- und Lizenz-Dialog.

---

## 5. Tab 4: System (Anti-Doze, Live-Telemetrie & Konsole)

- **Netzwerk-Telemetrie:** Zeigt aktuellen Transport (`WLAN`, `5G/LTE`), Interface-Name, System-MTU, Bandbreite, Gateway und DNS-Server direkt über `ConnectivityManager`.
- **Anti-Doze Guard:** Zeigt den echten `PowerManager.isIgnoringBatteryOptimizations()`-Status und öffnet mit einem Tippen die Android-Akku-Ausnahmen (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`).
- **Always-On VPN & System-Kill-Switch:** Öffnet direkt das native Android-VPN-Menü (`Settings.ACTION_VPN_SETTINGS`).
- **Diagnose-Konsole:** Echtzeit-Protokoll mit strikter `[REDACTED]`-Maskierung, 1-Klick-Kopieren und Leeren.

---

## 6. Typische Workflows & Fehlerbehebung (FAQ)

### Warum steht im Heim-WLAN „Kein Handshake“?
Wenn dein Smartphone im WLAN deiner eigenen **FRITZ!Box** hängt und gleichzeitig den WireGuard-Tunnel genau zu dieser FRITZ!Box aufbaut, blockieren viele Router das interne Zurückleiten (**NAT-Loopback**). **Lösung:** WLAN kurz ausschalten (auf **5G/LTE** wechseln), Tunnel starten und kurz eine Webseite laden → Anzeige springt auf `vor 1 s`.

### Verbindung bricht im Standby ab
Wechsle in den Tab **System**, tippe auf **„Akku-Optimierung freigeben“** und wähle für NetMax Pro **„Nicht einschränken“**. Aktiviere zusätzlich im Tab **Optimizer** die wissenschaftliche Optimierung (`PersistentKeepalive = 25 s`).

### App sauber zurücksetzen oder deinstallieren
- Einzelne Optimierungen lassen sich per **„Backup wiederherstellen“** rückgängig machen.
- Beim Deinstallieren über Android (*Einstellungen → Apps → NetMax Pro → Deinstallieren*) werden der lokale verschlüsselte Tresor, lokale Whitelist-/Blacklist-Einstellungen sowie das Android-VPN-Profil vollständig entfernt.
