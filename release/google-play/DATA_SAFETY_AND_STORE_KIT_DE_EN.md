# Google Play Store Compliance, Data Safety & Store Listing Kit (DE / EN)

**Application ID:** `com.aistudio.netmaxpro.wgx7kp`  
**App Title (<= 30 chars, Play Policy compliant):** `NetMax Pro`  
**Version:** `2.2.0` (`versionCode = 220`)

---

## 1. Google Play Data Safety Form (Datensicherheit)

| Question | Answer | Rationale |
| :--- | :--- | :--- |
| Does your app collect or share any of the required user data types? | **No** | Zero-Phone-Home: 0 telemetry, 0 analytics, 0 ads, 0 developer servers. |
| Is all of the user data collected by your app encrypted in transit? | **N/A (No data collected)** | User-owned VPN tunnels use WireGuard encryption; DoH uses HTTPS (RFC 8484). |
| Do you provide a way for users to request that their data is deleted? | **N/A (Local-only)** | All data stays local; profiles & volatile RAM DNS feed can be wiped with 1 tap. |
| Committed to Play Families Policy? | **No (General Utility / Network Tool)** | Designed for adult/general network privacy management. |

---

## 2. Android Permissions & Play Policy Declarations

- **`VpnService` Declaration (Required by Google Play):**
  - *Core Purpose:* Establishes an encrypted, user-configured WireGuard® VPN tunnel (`com.wireguard.android:tunnel`) on explicit user action, with live MTU optimization and DNS leak protection.
  - *Zero-MITM / No Ad-Manipulation:* Does not decrypt HTTPS traffic or manipulate third-party ad traffic for monetization.
  - *Prominent Disclosure:* User explicitly imports their own `.conf` or QR profile and confirms the system Android VPN consent dialog (`GoBackend.VpnService.prepare()`).
- **Storage Permissions:** **None requested.** Uses zero-permission Android Storage Access Framework (`OpenDocument` / `CreateDocument`) and zero-permission Android Photo Picker (`PickVisualMedia`).
- **Camera Permission (`CAMERA`):** Optional runtime request solely for scanning user WireGuard/FRITZ!Box QR codes 100 % offline on-device.
- **Notifications (`POST_NOTIFICATIONS`):** Optional runtime request on Android 13+ for the active VPN foreground status notification.

---

## 3. IARC Content Rating Questionnaire

- Violence, Sexual Content, Profanity, Drugs, Gambling: **No**
- User-to-User Interaction / Location Sharing / Digital Purchases / Ads: **No**
- Expected Rating: **USK 0 / PEGI 3 / Everyone**

---

## 4. Store Descriptions (DE / EN)

### Deutsch (DE)
- **Titel (<= 30 Zeichen):** `NetMax Pro`
- **Kurzbeschreibung (<= 80 Zeichen):** `WireGuard VPN-Optimizer & 100 % Offline AI DNS-Blackhole für Android (MIT).`
- **Suchbegriffe:** `WireGuard, VPN, MTU Optimizer, DNS Blackhole, DoH, Privacy, FRITZ!Box, Open Source`
- **Langbeschreibung:**
  NetMax Pro Android // WireGuard Edition (v2.2.0) vereint eine echte WireGuard®-VPN-Engine (`com.wireguard.android:tunnel`), einen wissenschaftlichen Path-MTU- & Config-Optimizer sowie das 100 % offline laufende **Event Horizon AI DNS-Blackhole** in einer datensparsamen Open-Source-App ohne Werbung und ohne Telemetrie.
  - **Zero-Phone-Home:** 0 automatische Internet-Aufrufe beim App-Start oder im Leerlauf; manuelle IP-Prüfung nur auf dein Tippen.
  - **AES-256-GCM Tresor:** Lokale Verschlüsselung im Android Keystore (`allowBackup="false"`) und strikte `[REDACTED]`-Schlüsselmaskierung.
  - **Wissenschaftlicher VPN-Optimizer:** Path-MTU-Messung, 60 B IPv4 / 80 B Dual-Stack-Formel, Keepalive (`25 s`), PSK-/DNS-Audit und automatisches 1-Klick-Backup.
  - **Event Horizon AI DNS-Blackhole:** Lokaler RFC-1035/RFC-8914 DNS-Proxy (Zero-MITM, kein Root), DoH-Upstream (Quad9/Mullvad/Cloudflare), CNAME-Cloaking-Erkennung, 100 % Offline-KI (< 2 ms), Zero-Breakage-Whitelist (`fritz.box`, Banking, OCSP, NTP) & WireGuard-Drop-Kill-Switch.
  - **Markenhinweis:** Kein offizielles WireGuard®-Produkt (WireGuard ist eine eingetragene Marke von Jason A. Donenfeld).

### English (EN)
- **Title (<= 30 chars):** `NetMax Pro`
- **Short Description (<= 80 chars):** `WireGuard VPN Optimizer & 100% Offline AI DNS-Blackhole for Android (MIT).`
- **Keywords:** `WireGuard, VPN, MTU Optimizer, DNS Blackhole, DoH, Privacy, FRITZBox, Open Source`
- **Full Description:**
  NetMax Pro Android // WireGuard Edition (v2.2.0) combines an official WireGuard® VPN engine (`com.wireguard.android:tunnel`), a scientific Path-MTU & config optimizer, and the 100% offline **Event Horizon AI DNS-Blackhole** in one lightweight open-source app with zero ads and zero telemetry.
  - **Zero-Phone-Home:** 0 outbound internet requests on launch or while idle; manual IP check only on explicit tap.
  - **AES-256-GCM Vault:** Local encryption via Android Keystore (`allowBackup="false"`) and permanent `[REDACTED]` key masking.
  - **Scientific VPN Optimizer:** Path-MTU probing, 60 B IPv4 / 80 B Dual-Stack formulas, Keepalive (`25 s`), PSK/DNS audit, and encrypted 1-tap rollback backups.
  - **Event Horizon AI DNS-Blackhole:** Local RFC 1035/8914 DNS proxy (Zero-MITM, no root), encrypted DoH upstream (Quad9/Mullvad/Cloudflare), CNAME-cloaking detection, 100% offline AI classifier (< 2 ms), Zero-Breakage Whitelist (`fritz.box`, banking, OCSP, NTP), and automatic WireGuard-Drop Kill-Switch.
  - **Trademark Notice:** Not an official WireGuard® product (WireGuard is a registered trademark of Jason A. Donenfeld).

