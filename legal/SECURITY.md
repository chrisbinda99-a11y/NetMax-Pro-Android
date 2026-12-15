# Security Policy & Responsible Disclosure (EU CRA Best Practices)

**Project:** NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole

## 1. Supported Versions

| Version | Security Updates Supported |
| :--- | :--- |
| `2.2.x` | Yes (Active) |
| `< 2.2.0` | No — please upgrade to the latest release |

## 2. Reporting a Vulnerability (Responsible Disclosure)

If you discover a security vulnerability (e.g., DNS parser boundary issue, key redaction bypass, VPN leak, or supply-chain defect):
1. **Do NOT open a public GitHub issue** with exploit details before a fix is available.
2. Report confidentially via GitHub Security Advisories (*Security → Advisories → Report a vulnerability*) or via email: `[SECURITY-E-MAIL EINTRAGEN]`.
3. Include affected version, reproduction steps, and expected vs. actual behavior.

### Target Response Timelines (CRA-aligned)
- **Acknowledgment:** within 72 hours
- **Triage & Severity Assessment:** within 7 days
- **Fix & Coordinated Disclosure:** within 30–90 days depending on severity

## 3. Security Architecture & Supply-Chain Integrity

- **Zero-Phone-Home:** Verified by automated tests (`ZeroPhoneHomeGuard.automaticCallsCount == 0` at startup and idle).
- **Zero-MITM:** No custom Root CA certificates; TLS traffic is never intercepted.
- **Strict Secret Redaction:** `KeyRedactor` masks `PrivateKey`, `PresharedKey`, and `PublicKey` as `[REDACTED]` in UI, diffs, console logs, and clipboard exports.
- **Encrypted Local Vault:** AES-256-GCM backed by Android Keystore with `android:allowBackup="false"`.
- **RFC 1035 Wire Safety:** DNS packet parser enforces strict packet bounds and a 32-hop compression-pointer loop guard.
- **Reproducible CI & SBOM:** GitHub Actions builds generate `SHA256SUMS.txt`, CycloneDX (`sbom.cdx.json`), SPDX (`sbom.spdx.json`), and GitHub Build Provenance Attestations.

## 4. Verifying Downloaded APK Integrity

Compare the downloaded APK against the `SHA256SUMS.txt` published alongside each release:

```bash
sha256sum -c SHA256SUMS.txt
```

On Windows PowerShell:

```powershell
Get-FileHash .\NetMaxPro-Android-debug.apk -Algorithm SHA256
```
