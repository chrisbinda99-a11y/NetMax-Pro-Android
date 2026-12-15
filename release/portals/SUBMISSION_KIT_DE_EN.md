# Android Portal & Editorial Submission Kit (DE / EN)
**Targets:** GitHub Releases, F-Droid / IzzyOnDroid, Obtainium, Google Play, SourceForge, FossHub, Heise Download, ComputerBase, AlternativeTo

---

## Deutsch (DE) – Redaktionstext (Heise / ComputerBase / FossHub)

**Kurzbeschreibung (<= 250 Zeichen):**  
NetMax Pro Android (v2.2.0) kombiniert eine echte WireGuard®-VPN-Engine mit wissenschaftlichem Path-MTU-Optimizer und dem 100 % lokalen Event Horizon AI DNS-Blackhole – ohne Werbung, ohne Tracking und mit strikter Zero-Phone-Home-Garantie.

**Beschreibung:**  
NetMax Pro Android richtet sich an Datenschutz- und Netzwerk-Enthusiasten (z. B. mit eigener FRITZ!Box oder eigenem WireGuard-Server):
- **Echte WireGuard-VPN-Engine:** Nutzt das offizielle `com.wireguard.android:tunnel` (`GoBackend`), AES-256-GCM Keystore-Tresor und strikte `[REDACTED]`-Schlüsselmaskierung.
- **Wissenschaftlicher VPN-Optimizer:** Misst die Path-MTU per ICMP DF-Flag (mit Interface-Fallback), prüft `PersistentKeepalive`, `PresharedKey` und DNS-Einstellungen und erstellt vor jeder Änderung ein automatisches verschlüsseltes Backup.
- **Event Horizon AI DNS-Blackhole (100 % Offline):** Lokaler RFC-1035 DNS-Proxy mit RFC 8914 Extended DNS Error (`0.0.0.0` / `::`), verschlüsseltem DoH-Upstream (Quad9/Mullvad/Cloudflare), CNAME-Cloaking-Erkennung, Zero-Breakage-Whitelist (Banking, OCSP, NTP, `fritz.box`) und lokaler KI (Shannon-Entropie, Beaconing, Typo-Squatting/Punycode) inklusive WireGuard-Drop-Kill-Switch.
- **100 % Clean & Open Source (MIT):** Keine Werbung, kein Bundle, 0 ausgehende Verbindungen beim Start/Leerlauf, inklusive `SHA256SUMS.txt` und CycloneDX/SPDX-SBOM.

---

## English (EN) – Portal Pitch (FossHub / SourceForge / AlternativeTo / F-Droid)

**Short Summary (<= 250 chars):**  
NetMax Pro Android (v2.2.0) unites a native WireGuard® VPN engine, scientific Path-MTU optimizer, and 100% offline Event Horizon AI DNS-Blackhole with strict Zero-Phone-Home privacy, zero ads, and MIT open-source transparency.

**Highlights:**
- Official `com.wireguard.android:tunnel` (`GoBackend`) with local AES-256-GCM Android Keystore vault and automatic `[REDACTED]` key redaction.
- Scientific Path-MTU & config optimizer (60 B IPv4 / 80 B Dual-Stack overhead formula, CGNAT Keepalive tuning, encrypted rollback backup).
- Event Horizon AI DNS-Blackhole: RFC 1035 + RFC 8914 EDE local DNS proxy, Zero-MITM, encrypted RFC 8484 DoH upstream, CNAME-cloaking detection, Zero-Breakage Whitelist, 100% offline AI classifier (< 2 ms), and automatic WireGuard-Drop Kill-Switch.
- Supply-chain transparency: MIT license, reproducible GitHub Actions builds, `SHA256SUMS.txt`, CycloneDX & SPDX SBOM, and Build Provenance Attestations.
