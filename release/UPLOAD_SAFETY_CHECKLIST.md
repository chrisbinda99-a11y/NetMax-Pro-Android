# Android Upload-Safety & Anti-Rejection Checklist

Run `python3 release/verify_android_release.py` before every public release or store upload.

## 1. Legal & Compliance Files
- [ ] `LICENSE` present (MIT, `Copyright (c) 2026 Tiktakticus`)
- [ ] `legal/EULA_AND_DISCLAIMER_DE_EN.md` present
- [ ] `legal/PRIVACY.md` present (Zero-Telemetry, DSGVO/TDDDG, EU AI Act Transparency)
- [ ] `legal/THIRD_PARTY_NOTICES.md` present (all Gradle deps, fonts, blocklists, WireGuard® trademark)
- [ ] `legal/SECURITY.md` present (Responsible Disclosure & SHA-256 verification)
- [ ] `legal/IMPRINT_TEMPLATE_DE.md` filled in before publishing a companion website

## 2. Privacy, Zero-Phone-Home & Google Play Policy
- [ ] `ZeroPhoneHomeGuard.automaticCallsCount == 0` verified by automated Robolectric UI test
- [ ] `android:allowBackup="false"` set in `AndroidManifest.xml`
- [ ] Zero broad storage permissions (`READ_EXTERNAL_STORAGE` / `READ_MEDIA_*` absent; SAF & Photo Picker used)
- [ ] Zero HTTPS MITM / Root CA installation
- [ ] Zero hardcoded secrets, real WireGuard keys, or private DynDNS addresses

## 3. Supply-Chain Integrity & Signing
- [ ] All unit & Robolectric tests pass (`./gradlew :app:testDebugUnitTest`)
- [ ] `SHA256SUMS.txt` generated for APK / AAB artifacts
- [ ] Machine-readable SBOMs generated (`sbom.cdx.json` + `sbom.spdx.json`)
- [ ] GitHub Build Provenance Attestation enabled in `.github/workflows/build-android-apk.yml`
- [ ] For Google Play / F-Droid release builds: sign with your dedicated release keystore (stored exclusively in GitHub Secrets, never committed to Git)
- [ ] Optional: Verify APK hash on VirusTotal before publishing to third-party portals
