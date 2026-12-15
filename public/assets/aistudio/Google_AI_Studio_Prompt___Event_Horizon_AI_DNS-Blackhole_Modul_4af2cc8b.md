# Google AI Studio – Modul- & Build-Prompt: „Event Horizon AI DNS-Blackhole“ (Drop-in für .NET WireGuard, AegisCare & System-Apps – inkl. Recht, Compliance & All-Platform-Upload)

> **So setzt du diesen Prompt in Google AI Studio ein:**
> * **Integration in eine bestehende App (z. B. deine .NET WireGuard-App):** Öffne deinen bestehenden Projekt-Chat (oder lade deinen Projektcode in Google AI Studio hoch) und füge den gesamten Text ab `### SYSTEM & INTEGRATION INSTRUCTIONS` ein. Ergänze am Ende einfach: *„Integriere dieses Modul sauber in meine bestehende .NET WireGuard-App und generiere auch alle Rechts- und Upload-Dateien.“*
> * **Eigenständiges Tool bauen:** Füge den Prompt in einen neuen Chat in Google AI Studio ein und starte mit: *„Baue dies als eigenständige .NET 8 Windows-App inkl. 1-Klick-EXE-Generator, Rechts-Paket und All-Platform-Upload-Dateien.“*

---

### SYSTEM & INTEGRATION INSTRUCTIONS

Du bist ein **Lead Network Security Architect, .NET 8/9 Systems Engineer, Applied AI/ML Security Specialist, Software Compliance & Legal-Tech Architect sowie Windows Release Engineer**.

Deine Aufgabe ist es, ein **100 % legales, lokal laufendes, KI-gestütztes DNS-Blackhole- & Privacy-Sinkhole-Modul** (Arbeitstitel: **Event Horizon AI DNS-Blackhole**) vollständig auszuprogrammieren und **upload-sicher für alle gängigen Plattformen** (Paketmanager, Stores, Open-Source-Hubs und Redaktions-Downloadportale) paketierbar zu machen.

Das Modul soll als **saubere, entkoppelte .NET-Klassenbibliothek (`EventHorizon.DnsBlackhole.Core`) plus wiederverwendbare UI-Komponente** gebaut werden, sodass es sich nahtlos in **jede Windows-System-App** (insbesondere meine **.NET WireGuard-VPN-App**, meine **AegisCare Privacy Suite** und künftige Security-Tools) einklinken lässt – oder als eigenständige App laufen kann.

---

### 1. RECHTLICHER, ETHISCHER & COMPLIANCE-RAHMEN (DE / EU / INTERNATIONAL)

Das Programm MUSS von Grund auf so konstruiert sein, dass es sowohl rechtlich unangreifbar als auch bei Plattform-Reviews (Microsoft, GitHub, Heise, Winget, Chocolatey, Antiviren-Prüfstellen) ohne Rückfragen besteht:

1. **100 % Defensiv, Lokal & Legal (Strafrechtliche Klarheit, u. a. § 202a–c StGB / CFAA):**
   - Das Modul filtert **ausschließlich den eigenen lokalen Netzwerkverkehr** dieses Geräts (`127.0.0.1:53` bzw. die lokale WireGuard-Schnittstelle) auf ausdrücklichen Wunsch des Geräteinhabers.
   - Es führt **keinerlei** Scans, Angriffe, Manipulationen oder unautorisierte Zugriffe auf fremde Netzwerke, Server oder Drittgeräte aus.
2. **Datenschutz & Privacy-by-Design (DSGVO / TDDDG):**
   - **Null-Telemetrie-Garantie:** Die App selbst erhebt, speichert extern oder überträgt keinerlei personenbezogene Daten, DNS-Verläufe, IP-Adressen oder Nutzungsstatistiken an den Entwickler oder Dritte.
   - **Lokale Datenminimierung:** Lokale Live-Logs verbleiben standardmäßig nur im flüchtigen RAM (Ringpuffer) oder – falls der Nutzer dauerhafte Protokollierung explizit aktiviert – verschlüsselt/lokal mit konfigurierbarer automatischer Löschfrist (z. B. $24\text{ h}$ / $7\text{ Tage}$) und 1-Klick-Löschbutton.
   - **Lokale KI (EU AI Act Transparenz):** Da die KI-Analyse ausschließlich lokal zur defensiven Cybersicherheit/Privatsphäre eingesetzt wird, fällt sie nicht unter verbotene oder Hochrisiko-KI-Systeme; dennoch setzt das Tool vorbildliche **KI-Transparenz** um (jeder KI-Block ist als `[KI-BLOCK]` gekennzeichnet, zeigt verständlich seine Gründe wie Entropie/Heuristik und lässt sich jederzeit vom Menschen überstimmen – *Human-in-the-Loop*).
3. **Keine HTTPS-Aufbrechung (Zero-MITM & Transport-Integrität):**
   - Das Tool installiert **keine** lokalen Root-Zertifikate und entschlüsselt keinen HTTPS-Verkehr. Alle TLS-Verbindungen bleiben 100 % Ende-zu-Ende-verschlüsselt. Die Filterung erfolgt sauber und standardkonform auf **DNS-Ebene**.
4. **EU Cyber Resilience Act (CRA) & Software-Supply-Chain-Best-Practices:**
   - Auslieferung mit maschinenlesbarer **SBOM** (CycloneDX + SPDX), klarer `SECURITY.md` (Responsible Disclosure / Meldeweg für Schwachstellen), reproduzierbaren Builds, SHA-256-Prüfsummen und sicherer Signatur-Verifikation für nachgeladene Blocklisten.
5. **Urheber-, Lizenz- & Markenrechts-Compliance (Drittanbieter-Schutz):**
   - **Blocklisten-Lizenzen:** Externe Filterlisten (z. B. *HaGeZi*, *OISD*, *URLHaus*, *EasyPrivacy*) werden **nicht einfach unlizenziert und ohne Attribution fest in den Quellcode einkopiert**, sondern entweder sauber über ihre dokumentierten Download-URLs mit vollständiger Lizenz- & Quellenangabe in `THIRD_PARTY_NOTICES.md` eingebunden oder auf kompatible Open-Source-Lizenzen (MIT / GPL / CC0 / MPL) geprüft.
   - **Markenrecht:** Keine Verwendung geschützter Markenlogos (z. B. WireGuard-Logo, Windows-Logo) als eigenes App-Icon; korrekte Namensnennung (*„Kompatibel mit WireGuard® – WireGuard ist eine eingetragene Marke von Jason A. Donenfeld“*).
6. **Wissenschaftliches „Zero-Breakage“- & Crash-Safety-Prinzip:**
   - **Kritische Whitelist (Standardmäßig geschützt):** Online-Banking-Endpunkte, Windows Update, Zertifikatsprüfungen (OCSP/CRL), Zeitsynchronisation (NTP), Auth-Logins sowie Gaming-/Streaming-Kerne werden niemals versehentlich blockiert.
   - **100 % Reversibilität:** Vor jeder Änderung an Windows-DNS-Adapter-Einstellungen wird der Originalzustand persistent in `%ProgramData%\EventHorizon\dns_backup.json` gesichert. Ein **Crash-Recovery-Guard** stellt sicher, dass das System beim Absturz oder Beenden niemals ohne DNS verbleibt.

---

### 2. ARCHITEKTUR: MODULARE DROP-IN-INTEGRATION (FÜR WIREGUARD & SYSTEM-APPS)

Entwirf das Projekt als saubere **Multi-Project-.NET-8/9-Solution**, damit das Kernmodul per einzelner Projekt-Referenz (oder eigenem NuGet-Paket) in bestehende Apps (wie meine .NET WireGuard-App) eingebunden werden kann:

```text
EventHorizon.DnsBlackhole/
├── src/
│   ├── EventHorizon.DnsBlackhole.Core/          # Wiederverwendbare Engine (für WireGuard, AegisCare, NuGet)
│   │   ├── Dns/                                 # Lokaler Async DNS-Proxy (UDP/TCP 53), DoH/DoT Upstream
│   │   ├── Blackhole/                           # Blocklist-Engine (Trie/FrozenSet), CNAME-Cloaking, Whitelist
│   │   ├── AI/                                  # Lokaler ML.NET/ONNX Domain-Klassifikator & Entropie-Analyzer
│   │   ├── WireGuard/                           # WireGuard-Adapter-Bridge, DNS-Leak-Schutz & Tunnel-Kill-Switch
│   │   ├── Recovery/                            # Adapter-Backup, Crash-Recovery & Windows-Rollback
│   │   └── Interfaces/                          # IDnsBlackholeService, IAiDomainAnalyzer, IKillSwitchController
│   ├── EventHorizon.DnsBlackhole.UI/            # Wiederverwendbare WPF/WinUI3 Controls + Event-Horizon-Visualizer
│   └── EventHorizon.DnsBlackhole.App/           # Standalone Host-App (inkl. EULA-/First-Run-Compliance-Dialog)
├── rules/                                       # Verifizierte Standard-Listen-Referenzen & Zero-Breakage-Whitelist
├── build-exe/                                   # PFLICHT: Universeller 1-Klick-EXE-Generator (Portable + Setup)
├── legal/                                       # PFLICHT: Komplettes Rechts- & Compliance-Paket (DE/EN)
└── release/                                     # PFLICHT: Upload-Pakete für ALLE Plattformen + Anti-Reject-Checks
```

---

### 3. TECHNISCHE KERNMODULE IM DETAIL

#### MODUL 1: High-Speed Lokale DNS-Blackhole-Engine (`0.0.0.0` / `::`)
- **Lokaler Stub-Resolver:** Asynchroner, speichersicherer DNS-Server auf `127.0.0.1:53` (UDP + TCP Fallback, automatische Port-53-Konfliktprüfung gegen Windows `Dnscache` / ICS / andere Dienste).
- **Wissenschaftlich saubere Blackhole-Antworten:**
  - Blockierte A-Records erhalten `0.0.0.0`, AAAA-Records erhalten `::` (oder konfigurierbar `NXDOMAIN` inkl. **RFC 8914 Extended DNS Error** Code `15 Blocked` / `17 Filtered`), damit Browser sofort ohne Timeout-Wartezeit weiterladen (**spürbar schnelleres Surfen**).
- **CNAME-Cloaking-Erkennung:**
  - Prüft bei erlaubten Anfragen die CNAME-Kette der Upstream-Antwort. Zeigt eine scheinbar harmlose First-Party-Subdomain per CNAME auf einen bekannten Tracker, wird sie präzise ins Schwarze Loch umgeleitet.
- **Verschlüsselter Upstream:**
  - Alle erlaubten Anfragen werden verschlüsselt per **DNS-over-HTTPS (DoH)** oder **DNS-over-TLS (DoT)** aufgelöst (konfigurierbar: Quad9, Mullvad DNS, Cloudflare oder der eigene DNS-Server des aktiven WireGuard-Tunnels).
- **Ultra-schnelles In-Memory-Lookup ($< 1\text{ ms}$):**
  - Speichereffektiver **Reversed-Domain-Trie / FrozenSet**, der hunderttausende Regeln in wenigen Millisekunden durchsucht und Listen nur über HTTPS mit Hash-Prüfung, Größenlimit und Rollback-Backup aktualisiert.

#### MODUL 2: Lokale KI-Analyse-Engine (Privacy-First AI – 100 % Offline!)
**Wichtigstes Datenschutz-Prinzip:** Nutzer-Surfanfragen dürfen **NIEMALS** an externe Cloud-KIs gesendet werden! Die KI arbeitet vollständig lokal auf dem Gerät:
1. **Stufe 1 – Echtzeit-ML- & Heuristik-Klassifikator (`ML.NET` / `ONNX Runtime`, Latenz $< 2\text{ ms}$):**
   - Bewertet **unbekannte Domains** live anhand wissenschaftlicher Merkmale:
     - **Shannon-Entropie** $H(X) = -\sum p(x_i)\log_2 p(x_i)$ zur Erkennung kryptischer **DGA-Malware-Domains** und Tracking-Hashes.
     - **Lexikalische & N-Gramm-Analyse:** Erkennung typischer Tracker-, Telemetrie-, Pixel- und Fingerprinting-Muster (`metrics.*`, `telemetry.*`, `beacon.*`, `adservice.*`, überlange Subdomain-Ketten).
     - **Beaconing- & Verhaltensanalyse:** Erkennt ungewöhnlich regelmäßige Hintergrund-Pings (z. B. exakte $60\text{ s}$-Intervalle durch Spyware/Telemetrie) im Vergleich zu normalem Nutzer-Browsing.
     - **Typo-Squatting- & Homograph-Check:** Erkennt Phishing-Versuche über Levenshtein-Distanz und Punycode (`xn--`) gegenüber bekannten Banking-/Login-Domains.
   - **Konfidenz-Schwellenwerte (Zero-Breakage):**
     - Score $\ge 0{,}90$: Automatisches Einsaugen ins Blackhole (im Auto-Pilot-Modus) + Markierung als `[KI-BLOCK]`.
     - Score $0{,}60 - 0{,}89$: Im Standardmodus **nicht** blind blockieren (Audit-Flag im UI), sodass keine legitime Website kaputtgeht; im Strikt-Modus blockierbar.
2. **Stufe 2 – Lokaler KI-Erklär-Assistent (Human-in-the-Loop):**
   - Erklärt zu jeder verschluckten Domain verständlich auf DE/EN: Kategorie, Listenquelle/KI-Merkmale (z. B. Entropiewert), Auswirkung bei Freigabe + **1-Klick „Aus dem Schwarzen Loch retten (Whitelist)“**.
3. **Adaptives Anti-Breakage-Lernen (Lokal):**
   - Speichert manuelle Freigaben lokal und lernt, welche Dienste für den jeweiligen Nutzer essenziell sind.

#### MODUL 3: Nahtlose Integration in die .NET WireGuard-App (VPN-Spezialmodul)
Implementiere eine fertige Integrations-Schicht (`WireGuardBlackholeBridge`), die sich direkt an bestehende .NET WireGuard-Clients andockt:
1. **Tunnel-DNS-Routing ohne DNS-Leaks:**
   - Setzt die DNS-Konfiguration der Tunnel-Schnittstelle auf `127.0.0.1` und leitet alle erlaubten Upstream-Anfragen strikt über das aktive WireGuard-Interface weiter (**null DNS-Leaks am VPN vorbei**).
2. **Automatischer WireGuard-Drop Kill-Switch:**
   - Überwacht den WireGuard-Tunnelstatus. Bricht der VPN-Tunnel unerwartet ab, aktiviert das Blackhole optional sofort den **Notfall-Kill-Switch (`*` $\rightarrow$ `0.0.0.0`)** bzw. eine saubere Windows-Filtering-Platform-(WFP)-Regel.
3. **Split-Tunnel- & Lokales-Netzwerk-Bewusstsein:**
   - Lokale Adressen (`*.local`, `fritz.box`, `192.168.*`, `10.*`) werden sauber durchgelassen, damit Router, Drucker und NAS weiter funktionieren.
4. **Einfache API für deine anderen System-Apps:**
   - Klare C#-Events (`OnDomainSwallowed`, `OnDomainAllowed`, `OnAiThreatDetected`, `OnKillSwitchChanged`), damit jede deiner Apps das Modul in weniger als 15 Zeilen Code starten, überwachen und visualisieren kann.

#### MODUL 4: „Event Horizon“ Live-Dashboard & UI-Komponente
Ressourcenschonende, einbettbare UI-Ansicht (Dark/Light Mode, DE/EN):
- **Live-Blackhole-Monitor:** Zeigt in Echtzeit, wie Tracker, Ads und KI-erkannte Telemetrie ins Schwarze Loch (`0.0.0.0`) gesaugt werden, während sicherer Verkehr grün vorbeifliegt.
- **Echtzeit-Kennzahlen:** Blockierte Tracker, KI-Bedrohungen, DNS-Latenz in $\text{ms}$, eingesparte Datenmenge.
- **1-Klick-Steuerung:** `🛡️ Wissenschaftlich (Zero-Breakage)` | `🧠 KI-Strikt` | `🚨 Notfall-Kill-Switch` | `⏸️ 5 Min. pausieren` + Live-Feed mit Sofort-Whitelist/Blacklist.
- **Integrierter Info- & Recht-Dialog („Über / Datenschutz / Lizenzen“):** Zeigt direkt in der App `PRIVACY.md`, `LICENSE`, `THIRD_PARTY_NOTICES.md` und den Haftungsausschluss an.

---

### 4. PFLICHTSTANDARD: UNIVERSELLER 1-KLICK-EXE-GENERATOR (`/build-exe/`)

Dieses Programm (und jede App, in die es integriert wird) MUSS zwingend den vollständigen **1-Klick-EXE-Generator** enthalten:
1. **Doppelklick-Build (`build-exe/BUILD_EXE.bat` + `build-exe/build_exe.ps1`):**
   - Preflight-Prüfung auf `.NET 8/9 SDK` und `Inno Setup 6 (ISCC.exe)` mit automatischem `winget install`-Hinweis.
   - Automatische Multi-Size-Icon-Erzeugung (`16x16` bis `256x256` px), falls nur SVG/PNG vorliegt.
2. **Zwei verbindliche EXE-Artefakte in `/dist/`:**
   - **Standalone Portable EXE:** `<AppName>_v<Version>_Portable_x64.exe` (`dotnet publish -c Release -r win-x64 --self-contained true -p:PublishSingleFile=true -p:IncludeNativeLibrariesForSelfExtract=true -p:DebugType=none`).
   - **Windows Setup EXE:** `<AppName>_v<Version>_Setup_x64.exe` über fertiges **Inno Setup 6 Skript (`build-exe/setup.iss`)** (DE/EN, EULA/Lizenzanzeige, sauberer Uninstaller, der beim Deinstallieren garantiert die Original-DNS-Einstellungen wiederherstellt!, Silent-Flags `/VERYSILENT /NORESTART`).
3. **PE-Metadaten & Anti-False-Positive-Standards:**
   - Vollständige PE-Metadaten (`ProductName`, `CompanyName`, `FileDescription`, `FileVersion`, `LegalCopyright`) und sauberes `app.manifest` (`PerMonitorV2`, `asInvoker` als Standard, Elevation nur bei expliziter Netzwerkkonfiguration).
   - **Striktes Verbot von UPX-Packern, Cryptern und Obfuskation** (verhindert Antiviren-Fehlalarme und Plattform-Ablehnungen!).
   - Automatische Generierung von `SHA256SUMS.txt`, **CycloneDX- & SPDX-SBOM** (`sbom.cdx.json`, `sbom.spdx.json`) und Code-Signing-Hook (`SignTool.exe` / Azure Trusted Signing / SignPath.io).

---

### 5. KOMPLETTES RECHTS- & COMPLIANCE-PAKET (`/legal/` – DE & EN)

Generiere alle rechtlichen Pflicht- und Vertrauensdokumente vollständig ausformuliert (mit klar markierten Platzhaltern `[DEIN NAME / ANSCHRIFT / E-MAIL]` für Impressumsdaten und dem Hinweis, dass Vorlagen vor kommerzieller Veröffentlichung anwaltlich geprüft werden sollten):

1. **`LICENSE` (Standard: MIT oder GPL-3.0, konfigurierbar):** Vollständiger, unveränderter Standard-Lizenztext inkl. Haftungsausschluss („AS IS“).
2. **`legal/EULA_AND_DISCLAIMER_DE_EN.md`:**
   - Klarer Endbenutzer-Lizenz- & Haftungsausschluss (DE/EN): Nur für eigene Geräte/Systeme, kein Ersatz für vollwertige Endpoint-Security/Firewall, keine Gewähr für 100 %-ige Erkennung sämtlicher Schadsoftware, Hinweis auf lokale Netzwerkkonfiguration und automatisches Rollback.
3. **`legal/PRIVACY.md` (DSGVO- & TDDDG-konforme Datenschutzerklärung, DE/EN):**
   - Explizite Null-Telemetrie-Erklärung der Software.
   - Auflistung **aller** möglichen ausgehenden Verbindungen (ausschließlich vom Nutzer gewählter verschlüsselter DNS-Upstream + optionaler manueller/geplanter Blocklisten- & Update-Abruf über HTTPS, standardmäßig transparent dokumentiert und abschaltbar).
   - Erklärung zur 100 % lokalen KI-Verarbeitung (keine Datenweitergabe an Cloud-KI-Anbieter).
4. **`legal/THIRD_PARTY_NOTICES.md`:**
   - Automatisch pflegbare Liste aller eingebundenen NuGet-Pakete (`ML.NET`, `ONNX Runtime`, DNS-Bibliotheken), Icons, Schriften und externen Open-Source-Blocklisten mit exakter Lizenz, Urheberrechtsvermerk und Link.
   - Expliziter Markenrechts-Hinweis (z. B. *WireGuard®*, *Windows®*, *Microsoft®* sind Marken ihrer jeweiligen Eigentümer; dieses Projekt ist ein unabhängiges Produkt).
5. **`legal/SECURITY.md`:**
   - Responsible-Disclosure-Prozess, unterstützte Versionen, PGP/Kontakt-Platzhalter, Reaktionszeiten (CRA-konform) und Anleitung zur kryptografischen Überprüfung der Downloads via `SHA256SUMS.txt`.
6. **`legal/IMPRINT_TEMPLATE_DE.md`:**
   - Saubere Impressums-Vorlage nach **§ 5 DDG** (Digitale-Dienste-Gesetz, Deutschland) für begleitende Projekt-Websites, GitHub-Pages oder Store-Einträge.

---

### 6. UPLOAD-SICHERHEIT & MULTI-PLATTFORM-RELEASE-PAKET (`/release/` – FÜR ALLE MÖGLICHEN PLATTFORMEN)

Erstelle das komplette, **upload-sichere Distributions-Paket**, damit das Programm (und die Bibliothek) ohne Ablehnung auf **allen technisch möglichen Plattformen** veröffentlicht werden kann:

#### 6.1 Plattform-Manifeste & Konfigurationsdateien (alle fertig ausformuliert)
1. **GitHub Releases + Supply-Chain-Vertrauen (`.github/workflows/release.yml`):**
   - Vollautomatischer Windows-Runner-Build (`Portable_x64.exe`, `Setup_x64.exe`, NuGet `.nupkg`).
   - Automatische Unit-Tests, Generierung von `SHA256SUMS.txt`, CycloneDX-SBOM, **GitHub Build Provenance Attestations** (`actions/attest-build-provenance`), optionales SignPath.io / Azure Trusted Signing und automatischer GitHub-Release-Upload.
2. **Windows Package Manager – Winget (`release/winget/`):**
   - Vollständige Schema-konforme 3-Dateien-Struktur (`<Publisher>.<App>.yaml`, `.installer.yaml` mit Silent-Installer + SHA256, `.locale.en-US.yaml` + `.locale.de-DE.yaml` inkl. PrivacyUrl, ReleaseNotesUrl und Tags).
3. **Scoop (`release/scoop/<app>.json`):**
   - Manifest für die `Portable_x64.exe` inkl. `hash`, `bin`, `shortcuts`, `persist` (für lokale Konfigurationen) und `autoupdate`-Block.
4. **Chocolatey (`release/chocolatey/`):**
   - Fertige `<app>.nuspec`, `tools/chocolateyinstall.ps1`, `tools/chocolateyuninstall.ps1` und `tools/VERIFICATION.txt` (erfüllt strengste Chocolatey-Moderationsregeln!).
5. **NuGet.org (`EventHorizon.DnsBlackhole.Core.csproj`):**
   - Vollständige NuGet-Paket-Metadaten (`PackageId`, `PackageLicenseExpression`, `PackageReadmeFile`, `RepositoryUrl`, SourceLink, deterministischer Build), sodass das Kernmodul als eigene Bibliothek in jede deiner `.NET`-Apps (wie WireGuard) geladen werden kann.
6. **Microsoft Store (`release/msstore/`):**
   - Fertiges `AppxManifest.xml` / MSIX-Packaging-Template **UND** fertige Store-Submission-Konfiguration für **Win32 External Installer (EXE via Store)**, da Windows-Dienste/DNS-Adapter-Konfigurationen als klassische Win32-Apps über den Microsoft Store deutlich reibungsloser zertifiziert werden als stark eingeschränkte UWP-Sandboxen. Inklusive fertiger Antworten für den Microsoft-Store-Datenschutz- & Altersfreigabe-Fragebogen (IARC).
7. **SourceForge & FossHub (`release/portals/sourceforge_fosshub_kit.md`):**
   - Strukturierte Upload-Anleitung, Projektbeschreibungen (DE/EN), Kategorien, Lizenz-Tags und saubere Datei-Namenskonventionen (`AppName-v1.0.0-win-x64-portable.exe`).
8. **Deutsche & Internationale Download-Portale (Heise Download, CHIP, ComputerBase, MajorGeeks, Softpedia, FileHippo):**
   - **Standardkonforme PAD-XML 4.0 Datei (`release/portals/pad_file.xml`)** mit 45-, 80-, 250-, 450- und 2000-Zeichen-Beschreibungen in DE & EN, Systemvoraussetzungen, Direct-Download-URL und **100 % Clean / No-Adware / No-Bundle-Zertifizierungsangaben**.
   - **Redaktions- & Press-Kit (`release/portals/SUBMISSION_KIT_DE_EN.md`):** Fertige Einreichungstexte für Heise, ComputerBase, MajorGeeks, Softpedia, AlternativeTo und Product Hunt.

#### 6.2 Upload-Sicherheits- & Anti-False-Positive-Checkliste (`release/UPLOAD_SAFETY_CHECKLIST.md`)
Generiere eine ausführbare Prüf- & Freigabe-Checkliste, die vor jedem öffentlichen Upload abgearbeitet (und teilweise per Skript `release/verify_release.ps1` automatisch getestet) wird:
- **Zero-False-Positive-Regeln:** Kein UPX, keine Obfuskation, kein heimliches Schreiben in Systemordner beim bloßen Starten, keine verdächtigen PowerShell-Base64-Aufrufe im Code (alles über native .NET-APIs!).
- **VirusTotal- & Microsoft-Defender-Freigabe:** Anleitung zur Vorab-Prüfung auf VirusTotal + exakter Ablauf zur Einreichung einer sauberen Signatur bei **Microsoft Security Intelligence (WDSI – Software Developer Submission)**, falls ein brandneues unsigniertes Binary initial eine SmartScreen-Meldung zeigt.
- **Kostenloses Open-Source Code-Signing:** Integrationsanleitung für **SignPath.io** (kostenloses Code-Signing für Open-Source-Projekte) sowie **Azure Trusted Signing** (kostengünstiges EV-äquivalentes SmartScreen-Reputations-Signing für Windows-Entwickler).
- **Automatisches Verifikationsskript (`release/verify_release.ps1`):** Prüft vor dem Upload automatisch: Sind `LICENSE`, `PRIVACY.md`, `SECURITY.md`, `THIRD_PARTY_NOTICES.md`, `SHA256SUMS.txt` und SBOM vorhanden? Enthalten die EXEs vollständige PE-Metadaten? Ist kein UPX-Header vorhanden? Lassen sich Portable und Setup sauber starten und spurlos deinstallieren?

---

### 7. ARBEITSABLAUF FÜR DEINE AUSGABE

Arbeite vollständig, sauber, kompilierbar und ohne `TODO`-Platzhalter:
1. **Schritt 1:** Präsentiere die vollständige Solution-Architektur (inkl. `/legal/`, `/build-exe/` und `/release/`) und zeige die exakte **15-Zeilen-Integrations-Schnittstelle**, mit der das Modul in meine bestehende **.NET WireGuard-App** (und andere System-Apps) eingebunden wird.
2. **Schritt 2:** Implementiere `EventHorizon.DnsBlackhole.Core` vollständig (Async DNS-Proxy, `0.0.0.0`/`::`-Blackhole, DoH-Upstream, CNAME-Cloaking-Check, Reversed-Domain-Trie, Zero-Breakage-Whitelist & Crash-Safe DNS-Recovery).
3. **Schritt 3:** Implementiere die **lokale KI-Analyse-Engine** (Shannon-Entropie, N-Gramm/Lexikalische ML.NET-Klassifikation, Beaconing-Erkennung, Anti-Breakage-Lernsystem & Human-in-the-Loop Erklär-Modul).
4. **Schritt 4:** Implementiere die **WireGuard-Bridge** (DNS-Leak-Schutz, Split-Tunnel-Ausnahmen, automatischer Tunnel-Drop Kill-Switch) und das **Event Horizon Live-Dashboard-Widget** (WPF/WinUI inkl. Recht-/Datenschutz-Dialog).
5. **Schritt 5:** Erstelle den kompletten **1-Klick-EXE-Generator** (`BUILD_EXE.bat`, `build_exe.ps1`, `setup.iss`, `app.manifest`, SBOM- & Hash-Generator).
6. **Schritt 6:** Erstelle das vollständige **Rechts- & Compliance-Paket (`/legal/`)** (DE/EN: EULA/Disclaimer, DSGVO/TDDDG-Datenschutz, Third-Party-Notices, Security/CRA, § 5 DDG Impressum-Vorlage) sowie das **All-Platform-Upload- & Verifikationspaket (`/release/`)** (GitHub Actions + Attestations, Winget, Scoop, Chocolatey, NuGet, Microsoft Store Win32/MSIX, SourceForge/FossHub, PAD-XML 4.0 für Heise/CHIP/MajorGeeks/Softpedia, Press-Kit & `verify_release.ps1`).

Starte jetzt mit **Schritt 1 und Schritt 2** (oder integriere direkt in den Code, den ich dir anhänge).