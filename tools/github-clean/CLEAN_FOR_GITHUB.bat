@echo off
REM SPDX-License-Identifier: MIT
REM Copyright (c) 2026 Tiktakticus
REM NetMax Pro Android - Safe Dry-Run GitHub Privacy & Secret Sanitizer

setlocal
echo ========================================================================
echo   NetMax Pro Android // GitHub Privacy & Secret Sanitizer (Dry-Run)
echo ========================================================================
echo.

where python >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    set "PY_CMD=python"
) else (
    where python3 >nul 2>nul
    if %ERRORLEVEL% EQU 0 (
        set "PY_CMD=python3"
    ) else (
        echo [FEHLER] Python 3 wurde nicht gefunden. Bitte Python 3 installieren.
        pause
        exit /b 1
    )
)

%PY_CMD% "%~dp0clean_for_github.py" %*
set "EXIT_CODE=%ERRORLEVEL%"

echo.
if %EXIT_CODE% NEQ 0 (
    echo [WARNUNG] Pruefung mit Funden beendet (Exit-Code %EXIT_CODE%).
) else (
    echo [OK] Repository ist sauber fuer GitHub.
)
pause
exit /b %EXIT_CODE%
