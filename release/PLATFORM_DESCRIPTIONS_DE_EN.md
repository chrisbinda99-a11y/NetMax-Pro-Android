# Offizielle Programmbeschreibungen in allen Plattform-Standardlängen (DE & EN)

**App:** NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole (`v2.2.0`)  
**Lizenz:** MIT (`Copyright (c) 2026 Tiktakticus`)  
Alle nachfolgenden Texte sind 1:1 aus dem geprüften Android-Quellcode abgeleitet und unverändert in `release/GITHUB_REPO_META.md`, `release/portals/pad_android_metadata.xml`, `release/google-play/DATA_SAFETY_AND_STORE_KIT_DE_EN.md` sowie `fastlane/metadata/android/` übernommen.

---

## Deutsch (DE)

### 45 Zeichen (Ultra-Kurz-Tagline)
`WireGuard VPN-Optimizer & AI DNS-Blackhole`

### 80 Zeichen (Kurzbeschreibung / Store / Verzeichnisse)
`WireGuard VPN-Optimizer & 100 % Offline AI DNS-Blackhole für Android (MIT).`

### 160 Zeichen (Meta-Beschreibung / ShortDescription)
`Native Android WireGuard-VPN-App mit wissenschaftlichem Path-MTU-Optimizer, Event Horizon Offline-KI DNS-Blackhole, AES-256-Tresor & Zero-Phone-Home.`

### 350 Zeichen (GitHub Repository „About“)
`NetMax Pro Android (v2.2.0): Native Kotlin/Compose WireGuard-VPN-App mit offiziellem GoBackend, wissenschaftlichem Path-MTU-/Keepalive-Optimizer, 100 % lokalem Event Horizon AI DNS-Blackhole (RFC 1035/8914, DoH, CNAME-Cloaking, WireGuard-Kill-Switch), AES-256-GCM Keystore-Tresor und strikter Zero-Phone-Home-Garantie (MIT).`

### 450 Zeichen (Kurz-Vorstellung für Stores & Portale)
`NetMax Pro Android vereint eine echte WireGuard®-VPN-Engine (com.wireguard.android:tunnel), einen wissenschaftlichen Path-MTU- & Config-Optimizer sowie das 100 % offline laufende Event Horizon AI DNS-Blackhole in einer datensparsamen Open-Source-App. Profile liegen AES-256-GCM-verschlüsselt im Android Keystore, Schlüssel bleiben stets [REDACTED], und beim Start oder im Leerlauf erfolgen exakt 0 ausgehende Internet-Aufrufe (Zero-Phone-Home).`

### 1.500–2.000 Zeichen (Ausführliche Plattform-Beschreibung)
NetMax Pro Android // WireGuard Edition (v2.2.0) ist eine native Open-Source-App (Kotlin, Jetpack Compose, Material 3) für datenschutzbewusste Android-Nutzer, die eigene WireGuard®-Tunnel (z. B. zur heimischen FRITZ!Box oder einem eigenen VPN-Server) stabil betreiben, wissenschaftlich optimieren und zusätzlich vor Tracking sowie Malware-Domains schützen möchten – komplett ohne Werbung, ohne Telemetrie und ohne Cloud-Abhängigkeit.

Die App setzt strikt auf Zero-Phone-Home: Beim App-Start und im Leerlauf erfolgen exakt 0 automatische Internet-Aufrufe. Alle WireGuard-Konfigurationen und Backups werden lokal per AES-256-GCM im Android Keystore verschlüsselt (`allowBackup="false"`), während PrivateKey, PresharedKey und PublicKey in UI, Diffs, Konsole und Zwischenablage durchgehend als `[REDACTED]` maskiert bleiben. Der Import funktioniert berechtigungsfrei per `.conf` (Storage Access Framework), 100 % offline per CameraX/ZXing-QR-Scanner oder per Android Photo Picker.

Der integrierte Wissenschaftliche VPN-Optimizer misst per ICMP-DF-Flag (mit Interface-MTU-Fallback) die reale Path-MTU, berechnet transparente 60-Byte-(IPv4)- bzw. 80-Byte-(Dual-Stack/IPv6)-Formeln, prüft `PersistentKeepalive` (`25 s` gegen Mobilfunk-CGNAT), `PresharedKey` sowie DNS-Konflikte und legt vor jeder Änderung ein verschlüsseltes 1-Klick-Rollback-Backup an.

Mit dem Modul „Event Horizon AI DNS-Blackhole“ bietet die App zusätzlich einen lokalen RFC-1035-DNS-Proxy (`127.0.0.1:5353`, Zero-MITM, kein Root), der Tracker verzögerungsfrei mit `0.0.0.0`/`::` und RFC 8914 Extended DNS Error blockiert, erlaubte externe Anfragen über DoH (Quad9, Mullvad, Cloudflare) auf CNAME-Cloaking prüft und per 100 % Offline-KI (< 2 ms) Shannon-Entropie (DGA), Beaconing sowie Typo-Squatting/Punycode erkennt. Eine Zero-Breakage-Whitelist schützt Banking, OCSP, NTP und `fritz.box`, während der WireGuard-Drop-Kill-Switch bei Tunnel-Abbrüchen sofort absichert.

---

## English (EN)

### 45 Characters (Ultra-Short Tagline)
`WireGuard VPN Optimizer & AI DNS-Blackhole`

### 80 Characters (Short Description / Store / Directories)
`WireGuard VPN Optimizer & 100% Offline AI DNS-Blackhole for Android (MIT).`

### 160 Characters (Meta / ShortDescription)
`Native Android WireGuard VPN app with scientific Path-MTU optimizer, Event Horizon 100% offline AI DNS-Blackhole, AES-256 vault, and strict Zero-Phone-Home.`

### 350 Characters (GitHub Repository "About")
`NetMax Pro Android (v2.2.0): Native Kotlin/Compose WireGuard VPN app powered by official GoBackend, scientific Path-MTU/Keepalive optimizer, 100% local Event Horizon AI DNS-Blackhole (RFC 1035/8914, DoH, CNAME cloaking, WireGuard kill-switch), AES-256-GCM Keystore vault, and strict Zero-Phone-Home privacy (MIT).`

### 450 Characters (Short Overview for Stores & Portals)
`NetMax Pro Android combines an official WireGuard® VPN engine (com.wireguard.android:tunnel), a scientific Path-MTU & config optimizer, and the 100% offline Event Horizon AI DNS-Blackhole inside one lightweight open-source app. Profiles stay AES-256-GCM encrypted in Android Keystore, cryptographic keys remain [REDACTED] everywhere, and the app makes 0 outbound network requests on launch or while idle (Zero-Phone-Home).`

### 1,500–2,000 Characters (Detailed Platform Description)
NetMax Pro Android // WireGuard Edition (v2.2.0) is a native open-source Android application (Kotlin, Jetpack Compose, Material 3) built for privacy-focused users who run their own WireGuard® tunnels (such as a home FRITZ!Box or self-hosted VPN server) and want reliable mobile handovers, scientific MTU optimization, and local DNS-level tracker defense—with zero ads, zero telemetry, and zero cloud dependencies.

Strict Zero-Phone-Home is enforced at the architectural level: on launch and while idle, the app performs 0 automatic internet connections. WireGuard profiles and optimization backups are encrypted locally with AES-256-GCM via Android Keystore (`allowBackup="false"`), while PrivateKey, PresharedKey, and PublicKey are permanently masked as `[REDACTED]` across the UI, diffs, live diagnostic console, and clipboard exports. Import works without storage permissions via Android Storage Access Framework (`.conf`), an offline CameraX/ZXing QR scanner, or the zero-permission Android Photo Picker.

The Scientific VPN Optimizer probes real Path-MTU via ICMP DF-flag (with local interface MTU fallback), applies transparent 60 B (IPv4) or 80 B (Dual-Stack/IPv6) overhead formulas, audits `PersistentKeepalive` (`25 s` against mobile CGNAT drops), `PresharedKey`, and DNS rules, and saves an automatic encrypted 1-tap rollback backup before applying changes.

The integrated Event Horizon AI DNS-Blackhole adds a local RFC 1035 UDP DNS proxy (`127.0.0.1:5353`, Zero-MITM, no root) answering blocked domains instantly with `0.0.0.0`/`::` and RFC 8914 Extended DNS Error codes, forwarding allowed non-local queries over encrypted RFC 8484 DoH (Quad9, Mullvad, Cloudflare) with CNAME-cloaking inspection, and classifying unknown domains 100% offline (< 2 ms) via Shannon entropy (DGA), N-grams, periodic beaconing, and typo-squatting/Punycode detection. A Zero-Breakage Whitelist protects banking, OCSP, NTP, and `fritz.box`, while the WireGuard-Drop Kill-Switch locks down DNS automatically if the VPN drops unexpectedly.
