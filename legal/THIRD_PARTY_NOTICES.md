# Third-Party Notices, Open-Source Licenses & Trademarks

**Project:** NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole (v2.2.0)  
**Own License:** MIT License (`Copyright (c) 2026 Tiktakticus`)

---

## 1. Open-Source Libraries Included via Gradle

| Component | Artifact / Coordinates | License | Upstream Project |
| :--- | :--- | :--- | :--- |
| WireGuard Android Tunnel | `com.wireguard.android:tunnel` | Apache-2.0 | https://www.wireguard.com/ |
| AndroidX Core, Lifecycle, Activity | `androidx.core`, `androidx.lifecycle`, `androidx.activity` | Apache-2.0 | https://developer.android.com/jetpack |
| Jetpack Compose & Material 3 | `androidx.compose.*`, `androidx.compose.material3` | Apache-2.0 | https://developer.android.com/jetpack/compose |
| AndroidX CameraX | `androidx.camera:camera-*` | Apache-2.0 | https://developer.android.com/training/camerax |
| ZXing Core | `com.google.zxing:core` | Apache-2.0 | https://github.com/zxing/zxing |
| Kotlin & Coroutines | `org.jetbrains.kotlin.*`, `org.jetbrains.kotlinx:*` | Apache-2.0 | https://kotlinlang.org/ |
| Android Desugar JDK Libs | `com.android.tools:desugar_jdk_libs` | GPL-2.0-with-classpath-exception | https://github.com/google/desugar_jdk_libs |
| Robolectric (Test-only) | `org.robolectric:robolectric` | MIT / Apache-2.0 | https://robolectric.org/ |
| JUnit 4 (Test-only) | `junit:junit` | EPL-1.0 | https://junit.org/junit4/ |

---

## 2. Bundled Fonts (`app/src/main/res/font/`)

- **Space Grotesk** — SIL Open Font License 1.1 (OFL-1.1)
- **Inter** — SIL Open Font License 1.1 (OFL-1.1)
- **JetBrains Mono** — SIL Open Font License 1.1 (OFL-1.1)

---

## 3. Built-In Curated DNS Rule References & Attribution

Event Horizon AI DNS-Blackhole ships a compact, self-authored offline baseline of well-known public ad-tech, telemetry, and CNAME-cloaking domains plus a Zero-Breakage Whitelist. It does **not** copy unlicensed third-party full lists into source control. For users who reference or extend rules with community filter projects, credit goes to the respective ecosystems:
- **HaGeZi DNS Blocklists** (GPL-3.0) — https://github.com/hagezi/dns-blocklists
- **OISD Blocklists** — https://oisd.nl/
- **EasyPrivacy / EasyList** (GPL-3.0 / CC-BY-SA-3.0) — https://easylist.to/
- **URLHaus (abuse.ch)** (CC0-1.0) — https://urlhaus.abuse.ch/

Encrypted DoH Upstream Providers (selectable by user):
- **Quad9** (`https://dns.quad9.net/dns-query`) — Swiss non-profit foundation
- **Mullvad DNS** (`https://dns.mullvad.net/dns-query`) — No-logging privacy DNS
- **Cloudflare 1.1.1.1** (`https://cloudflare-dns.com/dns-query`)

---

## 4. Trademark Notices

- **WireGuard®** is a registered trademark of Jason A. Donenfeld. **NetMax Pro Android** is an independent open-source project and is **not** an official WireGuard® product.
- **Android™** and **Google Play** are trademarks of Google LLC.
- **FRITZ!Box®** is a registered trademark of AVM Computersysteme Vertriebs GmbH.
- All other product names, logos, and brands are property of their respective owners and are used solely for identification and compatibility descriptions.
