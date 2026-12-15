#!/usr/bin/env python3
# SPDX-License-Identifier: MIT
# Copyright (c) 2026 Tiktakticus

"""
Automated Android Release, Compliance, Supply-Chain & SBOM Verifier
for NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole.
"""

from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import pathlib
import re
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent

REQUIRED_FILES = [
    "LICENSE",
    "README.md",
    "CHANGELOG.md",
    "CONTRIBUTING.md",
    ".gitleaks.toml",
    "tools/github-clean/clean_for_github.py",
    "tools/github-clean/CLEAN_FOR_GITHUB.bat",
    "docs/MANUAL_DE.md",
    "docs/MANUAL_EN.md",
    ".github/ISSUE_TEMPLATE/bug_report.md",
    ".github/ISSUE_TEMPLATE/feature_request.md",
    "legal/EULA_AND_DISCLAIMER_DE_EN.md",
    "legal/PRIVACY.md",
    "legal/THIRD_PARTY_NOTICES.md",
    "legal/SECURITY.md",
    "legal/IMPRINT_TEMPLATE_DE.md",
    "release/PLATFORM_DESCRIPTIONS_DE_EN.md",
    "release/GITHUB_REPO_META.md",
    "release/UPLOAD_SAFETY_CHECKLIST.md",
    "release/fdroid/com.aistudio.netmaxpro.wgx7kp.yml",
    "release/obtainium/netmaxpro-obtainium.json",
    "release/google-play/DATA_SAFETY_AND_STORE_KIT_DE_EN.md",
    "release/portals/SUBMISSION_KIT_DE_EN.md",
    "release/portals/pad_android_metadata.xml",
    "fastlane/metadata/android/de-DE/title.txt",
    "fastlane/metadata/android/en-US/title.txt",
]

PLACEHOLDER_CHECK_FILES = [
    "README.md",
    "docs/MANUAL_DE.md",
    "docs/MANUAL_EN.md",
    "release/PLATFORM_DESCRIPTIONS_DE_EN.md",
    "release/GITHUB_REPO_META.md",
    "release/portals/pad_android_metadata.xml",
    "release/portals/SUBMISSION_KIT_DE_EN.md",
]

FORBIDDEN_PLACEHOLDERS = [
    "TODO",
    "[Beschreibung",
    "[Feature",
    "Lorem ipsum",
]

FORBIDDEN_MANIFEST_PERMS = [
    "android.permission.READ_EXTERNAL_STORAGE",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.READ_MEDIA_IMAGES",
    "android.permission.READ_MEDIA_VIDEO",
]


def check_required_files(errors: list[str]) -> None:
    for rel in REQUIRED_FILES:
        if not (ROOT / rel).is_file():
            errors.append(f"Missing required compliance/release file: {rel}")


def check_spdx_headers(errors: list[str]) -> None:
    skip_dirs = {".git", ".gradle", "build", "dist", "public"}
    for path in ROOT.rglob("*"):
        if any(part in skip_dirs for part in path.parts):
            continue
        if path.suffix in {".kt", ".bat", ".yml", ".py"} and path.name != "gradlew.bat":
            text = path.read_text(encoding="utf-8", errors="ignore")
            if "SPDX-License-Identifier: MIT" not in text or "Copyright (c) 2026 Tiktakticus" not in text:
                errors.append(f"Missing SPDX MIT header: {path.relative_to(ROOT)}")


def check_manifest_policy(errors: list[str]) -> None:
    manifest = ROOT / "app/src/main/AndroidManifest.xml"
    text = manifest.read_text(encoding="utf-8")
    if 'android:allowBackup="false"' not in text:
        errors.append('AndroidManifest.xml must set android:allowBackup="false"')
    for perm in FORBIDDEN_MANIFEST_PERMS:
        if perm in text:
            errors.append(f"Play-Policy violation: forbidden broad permission {perm} in AndroidManifest.xml")


def check_batch_script(errors: list[str]) -> None:
    for rel in ("1_KLICK_BUILD_APK.bat", "tools/github-clean/CLEAN_FOR_GITHUB.bat"):
        bat = ROOT / rel
        if not bat.is_file():
            continue
        raw = bat.read_bytes()
        non_ascii = sum(1 for b in raw if b > 127)
        if non_ascii > 0:
            errors.append(f"{rel} contains {non_ascii} non-ASCII byte(s)")
        if b"\r\n" not in raw:
            errors.append(f"{rel} must use CRLF line endings")


def check_github_sanitizer(errors: list[str]) -> None:
    sanitizer = ROOT / "tools/github-clean/clean_for_github.py"
    if not sanitizer.is_file():
        return
    proc = subprocess.run([sys.executable, str(sanitizer)], cwd=ROOT, capture_output=True, text=True)
    if proc.returncode != 0:
        errors.append(f"GitHub Privacy & Secret Sanitizer failed:\n{proc.stdout.strip()}")


def extract_app_version() -> tuple[str, str]:
    gradle_text = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
    v_name = re.search(r'versionName\s*=\s*"([^"]+)"', gradle_text)
    v_code = re.search(r'versionCode\s*=\s*(\d+)', gradle_text)
    return (v_name.group(1) if v_name else "2.2.0", v_code.group(1) if v_code else "220")


def extract_gradle_components() -> list[dict[str, str]]:
    toml = (ROOT / "gradle/libs.versions.toml").read_text(encoding="utf-8")
    versions: dict[str, str] = {}
    in_versions = False
    for line in toml.splitlines():
        stripped = line.strip()
        if stripped.startswith("["):
            in_versions = stripped == "[versions]"
            continue
        if in_versions and "=" in stripped:
            k, v = [p.strip() for p in stripped.split("=", 1)]
            versions[k] = v.strip('"')

    components: list[dict[str, str]] = []
    lib_pattern = re.compile(
        r'group\s*=\s*"([^"]+)"\s*,\s*name\s*=\s*"([^"]+)"(?:\s*,\s*version\.ref\s*=\s*"([^"]+)")?'
    )
    for match in lib_pattern.finditer(toml):
        group, name, vref = match.groups()
        ver = versions.get(vref, "managed-by-bom") if vref else "managed-by-bom"
        components.append({"group": group, "name": name, "version": ver})

    gradle_text = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
    for match in re.finditer(r'(?:implementation|coreLibraryDesugaring)\("([^":]+):([^":]+):([^"]+)"\)', gradle_text):
        group, name, ver = match.groups()
        components.append({"group": group, "name": name, "version": ver})

    # Deduplicate while preserving order
    seen: set[tuple[str, str]] = set()
    unique: list[dict[str, str]] = []
    for c in components:
        key = (c["group"], c["name"])
        if key not in seen:
            seen.add(key)
            unique.append(c)
    return unique


def emit_sbom_and_checksums(out_dir: pathlib.Path) -> None:
    out_dir.mkdir(parents=True, exist_ok=True)
    version_name, _ = extract_app_version()
    now_iso = dt.datetime.now(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")
    components = extract_gradle_components()

    cdx = {
        "bomFormat": "CycloneDX",
        "specVersion": "1.5",
        "version": 1,
        "metadata": {
            "timestamp": now_iso,
            "component": {
                "type": "application",
                "name": "NetMax Pro Android",
                "version": version_name,
                "licenses": [{"license": {"id": "MIT"}}],
            },
        },
        "components": [
            {
                "type": "library",
                "group": c["group"],
                "name": c["name"],
                "version": c["version"],
                "purl": f"pkg:maven/{c['group']}/{c['name']}@{c['version']}",
            }
            for c in components
        ],
    }
    (out_dir / "sbom.cdx.json").write_text(json.dumps(cdx, indent=2) + "\n", encoding="utf-8")

    spdx = {
        "spdxVersion": "SPDX-2.3",
        "dataLicense": "CC0-1.0",
        "SPDXID": "SPDXRef-DOCUMENT",
        "name": f"NetMaxPro-Android-{version_name}",
        "documentNamespace": f"https://github.com/OWNER/NetMax-Pro-Android/spdx/{version_name}",
        "creationInfo": {"created": now_iso, "creators": ["Tool: verify_android_release.py"]},
        "packages": [
            {
                "SPDXID": f"SPDXRef-Pkg-{idx}",
                "name": f"{c['group']}:{c['name']}",
                "versionInfo": c["version"],
                "downloadLocation": "NOASSERTION",
            }
            for idx, c in enumerate(components, start=1)
        ],
    }
    (out_dir / "sbom.spdx.json").write_text(json.dumps(spdx, indent=2) + "\n", encoding="utf-8")

    checksum_lines: list[str] = []
    for artifact in sorted(out_dir.iterdir()):
        if artifact.is_file() and artifact.suffix in {".apk", ".aab", ".json"}:
            digest = hashlib.sha256(artifact.read_bytes()).hexdigest()
            checksum_lines.append(f"{digest}  {artifact.name}")
    if checksum_lines:
        (out_dir / "SHA256SUMS.txt").write_text("\n".join(checksum_lines) + "\n", encoding="utf-8")


def check_no_placeholders(errors: list[str]) -> None:
    for rel in PLACEHOLDER_CHECK_FILES:
        path = ROOT / rel
        if not path.is_file():
            continue
        text = path.read_text(encoding="utf-8", errors="ignore")
        for token in FORBIDDEN_PLACEHOLDERS:
            if token in text:
                errors.append(f"Forbidden placeholder '{token}' found in {rel}")


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify NetMax Pro Android release readiness.")
    parser.add_argument("--emit-sbom", type=pathlib.Path, default=None, help="Output directory for SBOM & SHA256SUMS")
    args = parser.parse_args()

    errors: list[str] = []
    check_required_files(errors)
    check_spdx_headers(errors)
    check_manifest_policy(errors)
    check_batch_script(errors)
    check_no_placeholders(errors)
    check_github_sanitizer(errors)

    if errors:
        print("RELEASE VERIFICATION FAILED:")
        for err in errors:
            print(f"  - {err}")
        return 1

    if args.emit_sbom is not None:
        emit_sbom_and_checksums(args.emit_sbom)
        print(f"Generated CycloneDX/SPDX SBOM & SHA256SUMS in {args.emit_sbom}")

    print("RELEASE VERIFICATION PASSED (0 errors).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
