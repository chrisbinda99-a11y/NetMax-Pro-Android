#!/usr/bin/env python3
# SPDX-License-Identifier: MIT
# Copyright (c) 2026 Tiktakticus

"""
GitHub Data Sanitizer & Privacy Leak Scanner (Safe-by-Default Dry-Run)
for NetMax Pro Android // WireGuard Edition + Event Horizon AI DNS-Blackhole.

Usage:
  python3 tools/github-clean/clean_for_github.py                  # Safe Dry-Run scan (modifies nothing)
  python3 tools/github-clean/clean_for_github.py --export-clean-copy ../NetMaxPro-Clean
  python3 tools/github-clean/clean_for_github.py --apply          # Creates ZIP backup in temp dir first
"""

from __future__ import annotations

import argparse
import datetime as dt
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent.parent

SKIP_DIRS = {".git", ".gradle", "build", "dist", "public", "__pycache__", ".idea"}

JUNK_FILE_PATTERNS = {
    ".env",
    "local.properties",
}

JUNK_SUFFIXES = {
    ".conf",
    ".bak",
    ".key",
    ".pem",
    ".pfx",
    ".p12",
    ".jks",
    ".log",
    ".sqlite",
    ".db",
}

SECRET_PATTERNS: list[tuple[str, re.Pattern[str]]] = [
    ("GitHub Classic Token", re.compile(r"\bghp_[A-Za-z0-9]{20,}\b")),
    ("GitHub Fine-Grained Token", re.compile(r"\bgithub_pat_[A-Za-z0-9_]{20,}\b")),
    ("Google API Key", re.compile(r"\bAIza[0-9A-Za-z\-_]{35}\b")),
    ("OpenAI / Secret API Key", re.compile(r"\bsk-[A-Za-z0-9]{20,}\b")),
    ("AWS Access Key ID", re.compile(r"\bAKIA[0-9A-Z]{16}\b")),
    ("PEM Private Key Block", re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----")),
    ("Discord / Slack Webhook", re.compile(r"https://(?:discord(?:app)?\.com/api/webhooks|hooks\.slack\.com/services)/[^\s\"']+")),
]

PERSONAL_PATH_PATTERNS: list[tuple[str, re.Pattern[str]]] = [
    ("Absolute Windows User Path", re.compile(r"[A-Za-z]:\\Users\\[^\\\s\"'<>]+")),
    ("Absolute macOS User Path", re.compile(r"/Users/[A-Za-z0-9._-]+/")),
]

EMAIL_PATTERN = re.compile(r"\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b")
ALLOWED_EMAIL_DOMAINS = {
    "example.com",
    "example.org",
    "example.net",
    "beispiel.de",
    "users.noreply.github.com",
}

WIREGUARD_KEY_LINE = re.compile(
    r"^\s*(PrivateKey|PresharedKey)\s*=\s*([A-Za-z0-9+/]{42,44}={0,2})\s*$",
    re.MULTILINE,
)

# Unit/Robolectric tests intentionally use synthetic RFC-style test vectors
TEST_VECTOR_ALLOWED_PATHS = {
    "app/src/test/java/com/example/NetMaxCoreUnitTest.kt",
    "app/src/test/java/com/example/ExampleRobolectricTest.kt",
}


def iter_project_files() -> list[pathlib.Path]:
    result: list[pathlib.Path] = []
    for path in ROOT.rglob("*"):
        if any(part in SKIP_DIRS for part in path.parts):
            continue
        if path.is_file():
            result.append(path)
    return result


def scan_repository(personal_terms: list[str]) -> tuple[list[str], list[str], list[pathlib.Path]]:
    secret_findings: list[str] = []
    privacy_warnings: list[str] = []
    junk_files: list[pathlib.Path] = []

    for path in iter_project_files():
        rel = path.relative_to(ROOT).as_posix()

        # File hygiene check (keep managed debug.keystore & .env.example untouched)
        if path.name in JUNK_FILE_PATTERNS or (
            path.suffix.lower() in JUNK_SUFFIXES and path.name != "debug.keystore"
        ):
            junk_files.append(path)

        # Skip binary assets
        if path.suffix.lower() in {".png", ".jpg", ".jpeg", ".webp", ".ttf", ".jar", ".apk", ".aab", ".keystore", ".zip"}:
            continue

        text = path.read_text(encoding="utf-8", errors="ignore")

        for label, regex in SECRET_PATTERNS:
            if regex.search(text):
                secret_findings.append(f"[SECRET] {label} in {rel}")

        if rel not in TEST_VECTOR_ALLOWED_PATHS:
            if WIREGUARD_KEY_LINE.search(text):
                secret_findings.append(f"[SECRET] Raw WireGuard PrivateKey/PresharedKey in {rel}")

        for label, regex in PERSONAL_PATH_PATTERNS:
            if regex.search(text):
                privacy_warnings.append(f"[PATH] {label} in {rel}")

        for email in EMAIL_PATTERN.findall(text):
            domain = email.rsplit("@", 1)[-1].lower()
            if domain not in ALLOWED_EMAIL_DOMAINS:
                privacy_warnings.append(f"[EMAIL] Possible personal email '{email}' in {rel}")

        for term in personal_terms:
            if term and term.lower() in text.lower():
                privacy_warnings.append(f"[TERM] Custom personal term '{term}' in {rel}")

    return secret_findings, privacy_warnings, junk_files


def check_git_identity() -> list[str]:
    notes: list[str] = []
    try:
        proc = subprocess.run(
            ["git", "config", "user.email"],
            cwd=ROOT,
            capture_output=True,
            text=True,
            timeout=5,
        )
        email = proc.stdout.strip()
        if email and "users.noreply.github.com" not in email:
            notes.append(
                f"Git user.email is '{email}'. Consider GitHub No-Reply: <id>+<user>@users.noreply.github.com"
            )
    except Exception:
        pass
    return notes


def create_temp_backup() -> pathlib.Path:
    stamp = dt.datetime.now().strftime("%Y%m%d_%H%M%S")
    backup_zip = pathlib.Path(tempfile.gettempdir()) / f"NetMaxPro_Android_Backup_{stamp}.zip"
    with zipfile.ZipFile(backup_zip, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        for path in iter_project_files():
            zf.write(path, path.relative_to(ROOT))
    return backup_zip


def export_clean_copy(dest: pathlib.Path, junk_files: list[pathlib.Path]) -> None:
    junk_set = {p.resolve() for p in junk_files}
    if dest.exists():
        shutil.rmtree(dest)
    dest.mkdir(parents=True, exist_ok=True)
    for path in iter_project_files():
        if path.resolve() in junk_set:
            continue
        target = dest / path.relative_to(ROOT)
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(path, target)


def main() -> int:
    parser = argparse.ArgumentParser(description="GitHub Privacy Sanitizer & Secret Scanner (Dry-Run by default).")
    parser.add_argument("--export-clean-copy", type=pathlib.Path, default=None, help="Export a sanitized copy without .git or junk files")
    parser.add_argument("--apply", action="store_true", help="Remove detected junk files in-place after creating a ZIP backup in temp dir")
    parser.add_argument("--personal-terms", nargs="*", default=[], help="Optional extra personal terms to scan for")
    args = parser.parse_args()

    secrets, warnings, junk_files = scan_repository(args.personal_terms)
    git_notes = check_git_identity()

    print("=== NetMax Pro Android // GitHub Privacy & Secret Sanitizer ===")
    print(f"Secrets found: {len(secrets)} | Privacy warnings: {len(warnings)} | Junk files: {len(junk_files)}")

    for item in secrets:
        print(f"  ERROR: {item}")
    for item in warnings:
        print(f"  WARN : {item}")
    for jf in junk_files:
        print(f"  JUNK : {jf.relative_to(ROOT)}")
    for note in git_notes:
        print(f"  GIT  : {note}")

    if secrets:
        print("\nUPLOAD BLOCKED: Remove all detected secrets before pushing to GitHub.")
        print("If a secret was already committed to Git history, purge it with `git filter-repo` or a fresh orphan commit.")
        return 1

    if args.export_clean_copy is not None:
        export_clean_copy(args.export_clean_copy, junk_files)
        print(f"\nClean GitHub export created at: {args.export_clean_copy}")
    elif args.apply and junk_files:
        backup = create_temp_backup()
        print(f"\nBackup saved to: {backup}")
        for jf in junk_files:
            jf.unlink(missing_ok=True)
            print(f"  Removed: {jf.relative_to(ROOT)}")
    else:
        print("\nDRY-RUN COMPLETE (no files modified). Repository is clean for GitHub.")

    return 0


if __name__ == "__main__":
    sys.exit(main())
