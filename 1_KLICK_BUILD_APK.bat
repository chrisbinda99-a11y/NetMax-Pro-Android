@echo off
REM SPDX-License-Identifier: MIT
REM Copyright (c) 2026 Tiktakticus
setlocal enabledelayedexpansion
title NetMax Pro Android // 1-Klick APK Builder

echo ============================================================
echo   NetMax Pro Android // WireGuard Edition (v2.2.0)
echo   Lokaler Windows 1-Klick APK Builder
echo ============================================================
echo.

REM 1. Pruefe Java 21 (erforderlich fuer Gradle 9.3 / AGP 9.1)
where java >nul 2>&1
if errorlevel 1 (
    echo [FEHLER] Java wurde nicht im PATH gefunden.
    echo Bitte installiere Temurin JDK 21 oder setze JAVA_HOME.
    echo Download: https://adoptium.net/
    echo.
    pause
    exit /b 1
)

echo [INFO] Gefundene Java-Version:
java -version
echo.

REM 2. Pruefe Android SDK
if "%ANDROID_HOME%"=="" (
    if not "%ANDROID_SDK_ROOT%"=="" (
        set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
    ) else if exist "%LOCALAPPDATA%\Android\Sdk" (
        set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
        set "ANDROID_SDK_ROOT=%LOCALAPPDATA%\Android\Sdk"
    )
)

if "%ANDROID_HOME%"=="" (
    echo [FEHLER] Android SDK wurde nicht gefunden!
    echo Bitte setze ANDROID_HOME oder installiere die Android SDK Command-Line Tools.
    echo Tipp: Alternativ baut GitHub Actions die APK vollautomatisch im Browser.
    echo.
    pause
    exit /b 1
)
echo [OK] Android SDK: %ANDROID_HOME%

REM 3. Pruefe Gradle Wrapper
set "GRADLE_CMD=gradlew.bat"
if not exist "gradlew.bat" (
    where gradle >nul 2>&1
    if errorlevel 1 (
        echo [FEHLER] gradlew.bat und gradle wurden nicht gefunden.
        echo Bitte fuehre dieses Skript direkt im Projekt-Stammverzeichnis aus.
        echo.
        pause
        exit /b 1
    )
    set "GRADLE_CMD=gradle"
)

REM 4. Pruefe Debug-Keystore
if not exist "debug.keystore" (
    echo [INFO] Erstelle lokalen debug.keystore fuer Debug-Signatur ...
    keytool -genkeypair -v -keystore debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
    if errorlevel 1 (
        echo [FEHLER] Konnte debug.keystore nicht erstellen.
        echo.
        pause
        exit /b 1
    )
)

echo.
echo [SCHRITT 1/2] Starte Unit-Tests ...
call %GRADLE_CMD% :app:testDebugUnitTest
if errorlevel 1 (
    echo.
    echo [FEHLER] Unit-Tests sind fehlgeschlagen!
    pause
    exit /b 1
)

echo.
echo [SCHRITT 2/2] Baue installierbare Debug-APK ...
call %GRADLE_CMD% :app:assembleDebug
if errorlevel 1 (
    echo.
    echo [FEHLER] APK-Build fehlgeschlagen! Details siehe oben.
    pause
    exit /b 1
)

if exist "app\build\outputs\apk\debug\app-debug.apk" (
    copy /Y "app\build\outputs\apk\debug\app-debug.apk" "NetMaxPro-Android-debug.apk" >nul
    echo.
    echo ============================================================
    echo   [ERFOLG] APK erfolgreich erstellt!
    echo   Datei: %CD%\NetMaxPro-Android-debug.apk
    echo ============================================================
) else (
    echo [FEHLER] app-debug.apk wurde nach dem Build nicht gefunden.
    pause
    exit /b 1
)

echo.
pause
exit /b 0
