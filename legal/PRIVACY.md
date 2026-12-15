# Datenschutzerklärung / Privacy Policy (DSGVO / TDDDG / GDPR)

**App:** NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole (v2.2.0)  
**Verantwortlicher / Maintainer:** `[DEIN NAME / PROJEKTNAME – z. B. Tiktakticus]`  
**Kontakt:** `[DEINE E-MAIL-ADRESSE]`

---

## Deutsch (DE)

### 1. Null-Telemetrie- & Zero-Phone-Home-Garantie
- **Keine Datenerhebung durch den Entwickler:** Die App erhebt, speichert extern oder überträgt **keinerlei** personenbezogene Daten, Nutzungsstatistiken, Absturzberichte, Werbe-IDs oder DNS-Verläufe an den Entwickler oder Dritte.
- **0 automatische Internet-Aufrufe:** Beim App-Start und im Leerlauf erfolgen **0 ausgehende Netzwerkverbindungen**.
- **Keine Cloud-KI:** Die KI-Domain-Analyse (Shannon-Entropie, N-Gramme, Beaconing, Typo-Squatting/Punycode) läuft **zu 100 % offline direkt auf deinem Smartphone**.

### 2. Vollständige Liste aller technisch möglichen ausgehenden Verbindungen
Ausgehende Verbindungen entstehen ausschließlich auf direkte Nutzeraktion bzw. im aktiven Tunnel-/Proxy-Betrieb:
1. **Dein eigener WireGuard®-Server:** Nur wenn du aktiv ein eigenes WireGuard-Profil startest (verschlüsselt via `com.wireguard.android:tunnel`).
2. **Manuelle IP-Prüfung (`https://api.ipify.org`):** Ausschließlich nach deinem expliziten Tippen auf *„Telemetrie prüfen“*.
3. **Wissenschaftlicher PMTUD-Test:** Ausschließlich nach deinem expliziten Tippen auf *„Wissenschaftliche Analyse starten“* (ICMP-Probe gegen deinen eigenen VPN-Endpoint bzw. dein lokales Gateway).
4. **Verschlüsselter DoH-Upstream (RFC 8484):** Ausschließlich wenn du den lokalen Event-Horizon-DNS-Proxy aktiv startest und eine erlaubte, nicht-lokale DNS-Anfrage weitergeleitet wird – wählbar zwischen **Quad9** (`https://dns.quad9.net/dns-query`), **Mullvad DNS** (`https://dns.mullvad.net/dns-query`) oder **Cloudflare** (`https://cloudflare-dns.com/dns-query`).

### 3. Lokale Datenspeicherung & Datenminimierung (Art. 5 DSGVO / § 25 TDDDG)
- **WireGuard-Profile:** Ausschließlich lokal im Android Keystore per **AES-256-GCM** verschlüsselt (`allowBackup="false"`, kein Google-Cloud-Backup).
- **Schlüssel-Maskierung:** `PrivateKey`, `PresharedKey` und `PublicKey` werden in der Oberfläche, in Diffs, in der Diagnose-Konsole und beim Kopieren stets als `[REDACTED]` maskiert.
- **Event Horizon Live-Feed:** Verbleibt ausschließlich im **flüchtigen Arbeitsspeicher (RAM-Ringpuffer, max. 80 Einträge)**, wird beim Schließen der App verworfen und lässt sich jederzeit per **1-Klick-Löschbutton** sofort leeren.
- **Nutzer-Whitelist / Blacklist:** Ausschließlich lokal in privaten App-Einstellungen gespeichert, um deine gewählten Ausnahmen zu behalten.

### 4. EU AI Act & Human-in-the-Loop-Transparenz
Die lokale KI dient ausschließlich dem defensiven Schutz vor Tracking, Phishing und Malware und fällt nicht unter verbotene oder Hochrisiko-KI-Systeme. Dennoch setzt die App volle KI-Transparenz um:
- Jede KI-Entscheidung ist klar als `[KI-BLOCK]` oder `[KI-AUDIT]` markiert.
- Ein Tippen auf den Eintrag zeigt die exakten mathematischen Gründe (KI-Score, Shannon-Entropie $H(X)$, erkannte Merkmale) auf Deutsch.
- **Human-in-the-Loop:** Du kannst jede Entscheidung sofort mit einem Tippen überstimmen (*„Whitelist“* / *„Blacklist“*) oder den Filter für 5 Minuten pausieren.

### 5. Berechtigungen (Datensparsamkeit / Least-Privilege)
- **VPN-Dienst (`BIND_VPN_SERVICE`):** Nur für den lokalen WireGuard-Tunnel.
- **Kamera (`CAMERA`, optional zur Laufzeit):** Nur wenn du den 100 % lokalen Offline-QR-Scanner für FRITZ!Box-/WireGuard-Codes öffnest. QR-Screenshots nutzen den berechtigungsfreien Android Photo Picker.
- **Benachrichtigungen (`POST_NOTIFICATIONS`, Android 13+):** Nur für die permanente Status-Anzeige des laufenden VPN-Tunnels.
- **Kein Speicherzugriff:** Import/Export nutzt das berechtigungsfreie Android Storage Access Framework (SAF).

---

## English (EN)

### 1. Zero-Telemetry & Zero-Phone-Home Guarantee
- **Zero Data Collection:** NetMax Pro Android collects, transmits, or shares **zero** personal data, analytics, crash telemetry, advertising IDs, or browsing/DNS histories with the developer or third parties.
- **0 Background Calls:** On launch and while idle, the app makes **0 outbound internet connections**.
- **100% On-Device AI:** All domain classification (Shannon entropy, N-grams, beaconing, typo-squatting/Punycode) executes locally on-device with zero cloud AI calls.

### 2. Exhaustive List of Possible Outbound Connections
Outbound network traffic occurs **only** when explicitly initiated by the user:
1. User-configured WireGuard® VPN endpoint when the tunnel is active.
2. `https://api.ipify.org` strictly upon tapping *"Telemetrie prüfen"*.
3. ICMP Path-MTU probe strictly upon tapping *"Wissenschaftliche Analyse starten"*.
4. Encrypted RFC 8484 DoH upstream (**Quad9**, **Mullvad**, or **Cloudflare**) strictly for allowed, non-local queries while the local Event Horizon DNS proxy is running.

### 3. Local-Only Storage & Deletion
WireGuard profiles are encrypted locally via Android Keystore (AES-256-GCM) with Android cloud backup disabled (`allowBackup="false"`). The Event Horizon live feed resides strictly in a volatile in-memory RAM ring buffer (max 80 entries) with a 1-tap clear action. All cryptographic keys are redacted as `[REDACTED]` in UI, logs, and clipboard exports.
