# EULA & Haftungsausschluss / End-User License Agreement & Disclaimer (DE / EN)

**Projekt:** NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole (v2.2.0)  
**Lizenz:** MIT-Lizenz (`Copyright (c) 2026 Tiktakticus`) – vollständiger Lizenztext in [`../LICENSE`](../LICENSE).

> **Rechtlicher Hinweis (Vorlage):** Dieses Dokument stellt eine sorgfältig ausgearbeitete Open-Source-Compliance-Vorlage dar und ersetzt keine individuelle Rechtsberatung. Vor einer gewerblichen Veröffentlichung sollte der Text anwaltlich geprüft werden.

---

## Deutsch (DE)

### 1. Bestimmungsgemäße, 100 % defensive Nutzung (§§ 202a–202c StGB)
Diese Software ist ausschließlich für den **defensiven Eigenschutz auf eigenen Android-Geräten** bestimmt:
- Aufbau und Optimierung eigener WireGuard®-VPN-Verbindungen (`VpnService`).
- Lokale DNS-Filterung (`127.0.0.1`) zur Abwehr von Werbung, Tracking, CNAME-Cloaking und Malware-Domains auf dem eigenen Gerät.
- Die App führt **keinerlei** Scans, Angriffe, Manipulationen oder unautorisierte Zugriffe auf fremde Netzwerke, Server oder Drittgeräte aus.

### 2. Keine HTTPS-Aufbrechung (Zero-MITM)
Die Anwendung installiert **keine** lokalen Root-Zertifikate und entschlüsselt **keinen** HTTPS-/TLS-Verkehr. Alle Ende-zu-Ende-verschlüsselten Verbindungen bleiben vollständig intakt.

### 3. Kein Ersatz für vollständige Sicherheitslösungen & keine Erkennungsgarantie
Das Event Horizon AI DNS-Blackhole sowie der Offline-KI-Klassifikator bieten eine zusätzliche, wissenschaftlich fundierte Schutzschicht auf DNS-Ebene, ersetzen jedoch weder Android-Systemupdates noch gesundes Sicherheitsbewusstsein. Es besteht **keine Gewähr**, dass 100 % aller Tracker, Phishing-Seiten oder Schadsoftware-Domains erkannt werden.

### 4. Reversibilität & Zero-Breakage-Prinzip
Kritische Endpunkte (Online-Banking, OCSP/CRL-Zertifikatsprüfungen, NTP-Zeitserver, Core-Logins sowie lokale Netze wie `fritz.box` / `*.local`) werden standardmäßig geschützt. Alle Änderungen an WireGuard-Profilen legen automatisch ein lokales verschlüsseltes Backup an; der lokale DNS-Proxy lässt sich jederzeit mit einem Tippen pausieren (5 Min.) oder vollständig stoppen.

### 5. Haftungsausschluss (gemäß MIT-Lizenz)
Die Software wird **„WIE BESEHEN“ („AS IS“)** ohne ausdrückliche oder stillschweigende Gewährleistung bereitgestellt. Die Nutzung erfolgt auf eigene Gefahr. Soweit gesetzlich zulässig, haften der Autor (`Tiktakticus`) und Mitwirkende nicht für direkte oder indirekte Schäden, Datenverluste oder Verbindungsunterbrechungen.

---

## English (EN)

### 1. Intended 100% Defensive Local Use (CFAA / EU Cyber Law)
This software is strictly designed for **defensive privacy and network protection on devices owned or authorized by the user**:
- Managing and optimizing user-owned WireGuard® VPN tunnels via the official Android `VpnService` API.
- Filtering local DNS queries (`127.0.0.1`) to block trackers, ads, CNAME cloaking, and malicious domains on the local device.
- The app performs **no** unauthorized scanning, intrusion, or modification of third-party networks or systems.

### 2. Zero HTTPS Interception (Zero-MITM)
The application does **not** install custom Root CA certificates and never decrypts HTTPS/TLS traffic. End-to-end transport encryption remains 100% untouched.

### 3. No Warranty & Detection Limitations
The Event Horizon AI DNS-Blackhole and offline domain classifier are defense-in-depth tools and do not guarantee 100% detection of all threats. Use does not replace timely Android OS security updates.

### 4. Disclaimer of Liability (MIT License)
THIS SOFTWARE IS PROVIDED **"AS IS"**, WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED. Use is at your own risk. See [`../LICENSE`](../LICENSE) for full terms.
