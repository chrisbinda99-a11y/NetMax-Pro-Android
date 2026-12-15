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

### Deutsch (Kurzbeschreibung, <= 80 Zeichen)
`WireGuard VPN-Optimizer & Offline AI DNS-Blackhole – Zero-Phone-Home.`

### English (Short Description, <= 80 chars)
`WireGuard VPN Optimizer & Offline AI DNS-Blackhole – Zero-Phone-Home.`
