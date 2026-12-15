# User Manual – NetMax Pro Android // WireGuard Edition (v2.2.0)

This offline manual documents every tab, control, algorithm, and troubleshooting workflow of **NetMax Pro Android (v2.2.0)** including the **Event Horizon AI DNS-Blackhole** module.

---

## 1. Architecture & Privacy Principles

NetMax Pro Android is a native Android application (**Kotlin + Jetpack Compose + Material 3**, Android 7.0+ / API 24–36) organized into four main tabs (`Dashboard`, `Optimizer`, `Blackhole`, `System`) with a persistent top telemetry card and adaptive layout (bottom `NavigationBar` on phones, side `NavigationRail` on tablets/foldables `>= 600 dp`).

- **Zero-Phone-Home:** `0` automatic outbound internet connections on app launch or while idle.
- **AES-256-GCM Local Vault:** WireGuard profiles and optimization backups are encrypted locally via Android Keystore (`vault/profiles.enc`) with cloud backup disabled (`android:allowBackup="false"`).
- **Strict Key Redaction:** `PrivateKey`, `PresharedKey`, and `PublicKey` are always masked as `[REDACTED]` across UI, diffs, console logs, and clipboard exports.

---

## 2. Tab 1: Dashboard (WireGuard Engine & Encrypted Vault)

- **Import `.conf`:** Uses zero-permission Android Storage Access Framework (`OpenDocument`).
- **Scan `QR-Code`:** 100% offline CameraX + ZXing QR scanner (ideal for FRITZ!Box WireGuard QR codes), plus a zero-permission **Android Photo Picker** option for QR screenshots.
- **Paste Config:** Paste raw `[Interface]` / `[Peer]` text directly into the encrypted vault.
- **Start / Stop / Restart Tunnel:** Runs the official `com.wireguard.android:tunnel` (`GoBackend`) `VpnService`, shows live handshake age, latency, and RX/TX traffic, and maintains an Android foreground notification with a 1-tap disconnect button.
- **Auto-Reconnect (Wi-Fi ↔ 5G/LTE):** Monitors network handovers via `ConnectivityManager.NetworkCallback` and restarts the active tunnel cleanly when switching networks.
- **Manual IP Telemetry:** Queries `https://api.ipify.org` strictly when you tap **„Telemetrie prüfen“**.

---

## 3. Tab 2: Optimizer (Scientific Path-MTU & Config Audit)

1. Choose a network preset (*Auto-PMTUD*, *5G/LTE Mobile*, *Home Wi-Fi/PPPoE*, *Ethernet*) and header overhead (*60 B IPv4* or *80 B Dual-Stack/IPv6*, recommended).
2. Tap **„Wissenschaftliche Analyse starten“** to probe Path-MTU (`ping -M do` with local interface MTU fallback), audit `PersistentKeepalive` (`25 s` against mobile CGNAT timeouts), `PresharedKey`, DNS, and `AllowedIPs`, and compute a `0–100` quality score with a `[REDACTED]` before/after diff.
3. Tap **„Wissenschaftliche Optimierung anwenden“** to save an automatic encrypted backup, apply the optimized config, and seamlessly restart the active tunnel. Tap **„Backup wiederherstellen“** at any time to roll back in 1 tap.

---

## 4. Tab 3: Blackhole (Event Horizon AI DNS-Blackhole)

A 100% local, zero-root, zero-MITM DNS sinkhole and offline AI analyzer:
- **Local RFC 1035 UDP Proxy (`127.0.0.1:5353`):** Replies instantaneously with `0.0.0.0` (A) / `::` (AAAA) + **RFC 8914 Extended DNS Error** (`15 Blocked` / `17 Filtered`) so pages load without tracker timeouts.
- **Zero-Breakage Whitelist & Local Split-Tunnel:** Protects online banking, OCSP/CRL certificate checks, NTP time servers, core logins, and LAN names (`fritz.box`, `*.local`, RFC 1918). Local hostnames are never forwarded to external DoH resolvers.
- **100% Offline On-Device AI (< 2 ms):** Combines Shannon entropy $H(X)$ (DGA malware), lexical/N-gram tracker scoring, periodic beaconing detection, Levenshtein typo-squatting + Punycode (`xn--`) checks, CNAME-cloaking detection, and local adaptive anti-breakage rescue learning.
- **Modes & WireGuard-Drop Kill-Switch:** Switch between *Wissenschaftlich (Zero-Breakage)*, *KI-Strikt*, and *Kill-Switch* in 1 tap, pause filtering for 5 minutes, or arm automatic DNS Kill-Switch lockdown whenever an active WireGuard tunnel drops unexpectedly.
- **Volatile RAM Live Feed:** Holds up to 80 recent entries in memory only, opens an AI explanation dialog on tap (with 1-tap Whitelist/Blacklist), clears in 1 tap via **„Leeren“**, and exposes the in-app **„Recht“** compliance dialog.

---

## 5. Tab 4: System (Anti-Doze Guard & Diagnostic Console)

- Displays live `ConnectivityManager` interface telemetry and `PowerManager.isIgnoringBatteryOptimizations()` status.
- Opens native Android Battery Optimization settings (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`) and native Android VPN settings (`Settings.ACTION_VPN_SETTINGS` for Always-On VPN & System Kill-Switch).
- Provides a real-time `[REDACTED]` diagnostic console with 1-tap anonymized copy and clear.

---

## 6. Troubleshooting FAQ

- **"Kein Handshake" on home Wi-Fi:** Many home routers (including FRITZ!Box) block NAT loopback when connecting to your own home VPN from inside the same Wi-Fi. Switch Wi-Fi off temporarily (5G/LTE), start the tunnel, and load a webpage — handshake updates within seconds.
- **Tunnel drops while screen is off:** Open the **System** tab, tap **„Akku-Optimierung freigeben“**, set NetMax Pro to *Unrestricted*, and enable `PersistentKeepalive = 25 s` in the **Optimizer** tab.
- **Clean Uninstall:** Uninstalling NetMax Pro via Android Settings removes the local encrypted vault, local whitelist/blacklist preferences, and VPN profile cleanly.
