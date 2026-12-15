# Changelog

All notable changes to **NetMax Pro Android // WireGuard Edition** are documented in this file.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.2.0] - 2026-12-15

### Added
- **Event Horizon AI DNS-Blackhole (`Blackhole` tab):**
  - Local RFC 1035 UDP DNS-Blackhole proxy (`127.0.0.1:5353`, dynamic fallback port) with instant `0.0.0.0` / `::` + RFC 8914 Extended DNS Error (`15 Blocked` / `17 Filtered`) responses and zero HTTPS MITM.
  - Sub-millisecond `ReversedDomainTrie`, curated Zero-Breakage Whitelist (online banking, OCSP/CRL, NTP, core auth), and local Split-Tunnel protection (`fritz.box`, `*.local`, RFC 1918).
  - Encrypted RFC 8484 DoH upstream forwarding (Quad9, Mullvad, Cloudflare) with CNAME-cloaking detection and zero local hostname leaks.
  - 100% offline on-device AI domain analyzer (< 2 ms): Shannon entropy $H(X)$ DGA detection, lexical/N-gram classifier, periodic beaconing CV detector, Levenshtein typo-squatting & Punycode (`xn--`) detection, adaptive anti-breakage rescue learning, and German Human-in-the-Loop explanations.
  - Automatic WireGuard-Drop Kill-Switch (`* -> 0.0.0.0`) with auto-reset on clean reconnect, 5-minute pause timer, volatile RAM ring buffer with 1-tap wipe, and in-app Legal & Privacy compliance dialog.
- **Legal, Compliance & Multi-Platform Android Release Package:**
  - Complete `/legal/` documentation (`PRIVACY.md`, `EULA_AND_DISCLAIMER_DE_EN.md`, `THIRD_PARTY_NOTICES.md`, `SECURITY.md`, `IMPRINT_TEMPLATE_DE.md`).
  - Complete `/release/` and `/fastlane/metadata/android/` distribution kit (F-Droid/IzzyOnDroid recipe, Obtainium config, Google Play Data Safety & Store Kit, PAD-XML 4.0, DE/EN platform descriptions & submission kit, `verify_android_release.py`).
  - Upgraded GitHub Actions workflow generating `SHA256SUMS.txt`, CycloneDX (`sbom.cdx.json`), SPDX (`sbom.spdx.json`), and GitHub Build Provenance Attestations.
  - Offline DE & EN user manuals (`docs/MANUAL_DE.md`, `docs/MANUAL_EN.md`), `CONTRIBUTING.md`, and GitHub Issue Templates.

### Fixed
- Replaced deprecated `ConnectivityManager.allNetworks` and CameraX `setTargetResolution` with modern Android/CameraX APIs (0 Kotlin compiler warnings).
- Switched battery-exemption shortcut to Play-Policy-compliant `Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`.
- Added monochrome vector status bar notification icon (`ic_stat_netmax.xml`), Android 14+ `startForeground` guard, and `onDestroy()` coroutine cleanup in `NetMaxTunnelService`.

## [1.0.0] - 2026-12-10

### Added
- Native Android WireGuard VPN client built on `com.wireguard.android:tunnel` (`GoBackend`) with Kotlin, Jetpack Compose, and Material 3 dark engineering theme.
- Zero-Phone-Home enforcement (`0` automatic outbound internet requests at launch or idle) and manual IP telemetry via `api.ipify.org`.
- Local AES-256-GCM Android Keystore profile vault (`allowBackup="false"`) and strict `[REDACTED]` key masking across UI, diffs, console logs, and clipboard.
- Scientific Path-MTU & WireGuard config optimizer (`ping -M do` PMTUD with interface fallback, 60 B / 80 B overhead formulas, Keepalive/PSK/DNS audit, encrypted rollback backups).
- Offline CameraX + ZXing QR scanner, zero-permission Photo Picker QR import, SAF `.conf` import/export, Anti-Doze Guard status, and persistent VPN status notification.
