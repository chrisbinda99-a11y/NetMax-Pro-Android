# Contributing to NetMax Pro Android

Thank you for contributing to **NetMax Pro Android // WireGuard Edition**!

## Core Engineering Rules (Mandatory)
1. **Zero-Phone-Home:** Never add automatic network requests, analytics, crash reporters, or cloud AI calls during app launch or idle state. `ZeroPhoneHomeGuard.automaticCallsCount` must remain `0`.
2. **Strict Key Redaction:** Never log, display, or copy raw WireGuard keys (`PrivateKey`, `PresharedKey`, `PublicKey`). Route all logs through `DiagnosticLogger` / `KeyRedactor`.
3. **Zero-MITM & Least-Privilege:** Never add Root CA installation, HTTPS interception, or broad storage permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_*`).
4. **SPDX License Header:** Every Kotlin, Python, YAML, and Batch source file must start with:
   ```kotlin
   // SPDX-License-Identifier: MIT
   // Copyright (c) 2026 Tiktakticus
   ```
5. **No Platform Cross-Contamination:** Keep this repository 100% native Android (Kotlin / Jetpack Compose / Gradle).

## Local Verification Before Opening a PR

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
python3 release/verify_android_release.py
```
