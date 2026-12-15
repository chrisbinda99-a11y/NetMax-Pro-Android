# GitHub Repository Metadata & Release Notes (Copy-Ready)

## GitHub "About" Description (EN, <= 350 chars)
```text
NetMax Pro Android (v2.2.0): Native Kotlin/Compose WireGuard VPN app powered by official GoBackend, scientific Path-MTU/Keepalive optimizer, 100% local Event Horizon AI DNS-Blackhole (RFC 1035/8914, DoH, CNAME cloaking, WireGuard kill-switch), AES-256-GCM Keystore vault, and strict Zero-Phone-Home privacy (MIT).
```

## GitHub "About" Description (DE, <= 350 chars)
```text
NetMax Pro Android (v2.2.0): Native Kotlin/Compose WireGuard-VPN-App mit offiziellem GoBackend, wissenschaftlichem Path-MTU-/Keepalive-Optimizer, 100 % lokalem Event Horizon AI DNS-Blackhole (RFC 1035/8914, DoH, CNAME-Cloaking, WireGuard-Kill-Switch), AES-256-GCM Keystore-Tresor und strikter Zero-Phone-Home-Garantie (MIT).
```

## GitHub Topics (14)
`android`, `kotlin`, `jetpack-compose`, `material3`, `wireguard`, `vpn`, `mtu-optimizer`, `dns-blackhole`, `doh`, `privacy`, `zero-telemetry`, `offline-ai`, `fritzbox`, `open-source`

---

## GitHub Release Notes – `v2.2.0`

### NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole (`v2.2.0`)

**Highlights:**
- **Echte WireGuard®-VPN-Engine (`com.wireguard.android:tunnel`):** AES-256-GCM Keystore-Tresor (`allowBackup="false"`), strikte `[REDACTED]`-Schlüsselmaskierung, Offline-QR-Scanner (CameraX + ZXing), Auto-Reconnect (Wi-Fi ↔ 5G/LTE) und Anti-Doze Guard.
- **Wissenschaftlicher VPN-Optimizer:** Path-MTU-Messung (`ping -M do` + Interface-Fallback), 60 B IPv4 / 80 B Dual-Stack-Formel, Keepalive- (`25 s`), PSK- & DNS-Audit inkl. verschlüsseltem 1-Klick-Rollback-Backup.
- **Event Horizon AI DNS-Blackhole (NEU):** Lokaler RFC-1035-DNS-Proxy (`127.0.0.1:5353`, Zero-MITM, kein Root) mit `0.0.0.0`/`::` + RFC 8914 EDE, verschlüsseltem DoH-Upstream (Quad9/Mullvad/Cloudflare), CNAME-Cloaking-Erkennung, Zero-Breakage-Whitelist (`fritz.box`, Banking, OCSP, NTP), 100 % Offline-KI (< 2 ms), automatischem WireGuard-Drop-Kill-Switch, 5-Minuten-Pause und 1-Klick-RAM-Feed-Löschung.
- **Supply-Chain & Compliance:** Vollständiges `/legal/`-Paket (DE/EN), Offline-Handbücher (`docs/MANUAL_DE.md`, `docs/MANUAL_EN.md`), CycloneDX- & SPDX-SBOM, `SHA256SUMS.txt` und GitHub Build Provenance Attestation.

**Download & SHA-256 Prüfung:**
```bash
sha256sum -c SHA256SUMS.txt
```
> Lizenz: MIT © 2026 Tiktakticus · Kein offizielles WireGuard®-Produkt (WireGuard ist eine eingetragene Marke von Jason A. Donenfeld).
