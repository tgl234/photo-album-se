# AI_USAGE – Einsatz von KI im Projekt FrameVault

Pro Fall: Werkzeug, Ziel, was übernommen und was verworfen wurde, wie wir geprüft haben. Prompts und Ergebnisse werden nicht blind übernommen; jede Änderung läuft über PR, Review und CI.

## Übersicht

| # | Datum | Person | Werkzeug | Ziel | Übernommen | Verworfen / geändert | Eigene Prüfung |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 21.10.2026 | Tom | Claude (Anthropic) | Maven-Gerüst für den Build-Check (Block 4) | `pom.xml`, Wrapper, CI-Datei, Paketstruktur, `AlbumName` mit Tests | JaCoCo 0.8.12 aus der Vorlage → 0.8.14, weil 0.8.12 das lokale JDK 25 nicht instrumentieren konnte (in der Übung selbst festgestellt) | `mvnw verify` aus frischem Clone, CI auf drei Systemen |
| 2 | 05.11.2026 | Tom | Claude (Anthropic) | Entwurf Datenvertrag v1.0 | JSON-Format, IDs, Bildpfade aus Foto-ID, Ports | **Verworfen:** Löschablauf „erst JSON-Eintrag entfernen, dann Bild löschen“ – verletzt AK-08.5 (bei fehlgeschlagener Löschung wäre der Eintrag schon weg). Im Teamreview erkannt (Robin, Lennart), ersetzt durch Lennarts Journal-Ablauf (D6). Außerdem `%APPDATA%` → `%LOCALAPPDATA%` und Jackson 2.18.2 → BOM 2.21.8 (Lennart). | Abstimmung mit allen fünf, Freigabetabelle D1–D6 |
| 3 | 06.11.2026 | Tom | Claude (Anthropic) | PL-02: Domänentypen, `TextRegeln`, `Bestand`, `AlbumService` mit Tests | Klassen und JUnit-Tests nach Datenvertrag | Testfall mit fester Reihenfolge bei gleichem Erstellzeitpunkt korrigiert (Reihenfolge hängt dann laut D4 von der ID ab) | Tests lokal ausgeführt, Review durch Joseph |
| 4 | 06.11.2026 | Robin | Claude (Anthropic), ChatGPT (OpenAI) | PL-03: JSON-Persistenz, Bildablage und Tests | KI-gestützt erstellte Speicherklassen, Jackson 2.21.8 und JUnit-Tests | Löschen und Recovery (D6) bewusst nicht umgesetzt | `.\mvnw.cmd verify` unter Windows erfolgreich; drei GitHub-CI-Checks grün; PR #9 gemergt |
| 5 | 06.11.2026 | Niklas | Codex | PL-05: erste Navigation (Übersicht, Album öffnen, zurück) | `AlbumNavigation`, `NavigationTestdaten` | **Verworfen:** vorläufiger eigener Service-/Repository-Vertrag, weil er PL-02/03/04 vorweggenommen hätte | Maven-Verify, Sichtprüfung im Fenster, Teamreview |
| 6 | 07.11.2026 | Niklas | Codex (GPT-6; parallele Code-/Testprüfung durch Agenten) | PL-05 an vorhandenen AlbumService/JSON-Speicher anbinden | ID-Navigation, Hintergrundladen, Fehler-/Leerzustände, Tests und Dokumentation | Keine eigenen Formulare, kein Ersatzservice, kein JSON-Seed; Fotoanzahl erst im geöffneten Album statt vollständigem Laden je Übersichtszeile | `verify`: je 91 Tests unter JDK 25 und nach Nachinstallation/Neukompilierung unter JDK 21 bestanden; Agenten-Fensterstart/Accessibility unter JDK 25, manueller Start unter JDK 21 von Niklas bestätigt; vollständige Bedienung/Review/CI offen |
| 7 | 09.11.2026 | Lennart | Codex (OpenAI) | Nur lesender Bildanzeige-Dienst nach Teamvertrag | `BildAnzeige`, `BildAnzeigeService`, Fehlerart und Tests | Keine zweite Dateiprüfung; Main-/UI-Anbindung bis zum vorhandenen Übergabepunkt zurückgestellt | Mac/JDK 21: 120 Tests grün, davon 20 neu; manueller UI-Nachweis und fremdes Review offen |
| 8 | 09.11.2026 | Tom | Claude (Anthropic) | Doku-PR: ARCHITECTURE mit Diagrammen, ADR-002/003, README (Team, Vorgehen), CHANGELOG, Archiv | Diagramme und Texte nach Abgleich mit dem Code auf `main` und dem Datenvertrag | **Korrigiert:** Die ADR-002-Vorlage begründete die Ablehnung von Gson mit „weniger Record-Unterstützung“ – sachlich falsch, Gson unterstützt Records; Begründung auf `Instant`-Unterstützung und strenge Einleseregeln umgestellt. Löschablauf im Sequenzdiagramm bewusst als „geplant“ markiert, da noch nicht implementiert. | Mermaid-Diagramme lokal gerendert, Klassen und Methoden gegen den Quellcode geprüft, Review im Team |
| 9 | 10.11.2026 | Niklas | Codex (OpenAI) | Konflikte von PR #13 mit aktuellem main lokal auflösen | Beide AGENTS-Ergänzungen und beide KI-Nachweise erhalten; Toms Nachweis auf Nr. 8 umnummeriert | Pauschale Übernahme nur einer Konfliktseite verworfen, weil dadurch Dokumentation oder aktueller Bildanzeige-Stand verloren gingen | `verify` mit JDK 21.0.12.1: 120 Tests bestanden; Veröffentlichung und menschliches Review offen |
| 10 | 10.11.2026 | Lennart | Codex (OpenAI) | CI-Actions aus #14 aktualisieren | checkout v7.0.1, setup-java v6.2.0 und Prüfdokumentation | Versionsangaben aus dem Plan erneut offiziell geprüft; keine Anwendungs-/Build-Abhängigkeiten geändert; lokale AGENTS aus dem Commit ausgeschlossen | Workflow-Inhalt bis auf beide Versionen identisch; Mac/JDK 21: `clean verify`, 120 Tests bestanden; tatsächliche CI-Ergebnisse separat im PR, fremdes Review erforderlich |
| 11 | 10.11.2026 | Tom | Claude (Anthropic) | Java-Vertrag des Änderungskoordinators (D6) mit Fake und Tests | Schnittstelle, Ergebnistypen, `InMemoryAenderungskoordinator`, Beschreibung im Datenvertrag | **Verworfen:** Claudes erster Vorschlag, den Import in v1.0 ohne Koordinator mit zwei Bedingungen zuzulassen (nur bei sicherem Fehlschlag verwerfen, verwaiste Kopien als bekannte Einschränkung) – nach Lennarts Einwand (Prozessabbruch ohne Rollback-Code, scheiterndes Verwerfen, unklarer Commit) nicht übernommen. **Geändert:** Prüfung und Änderung über einen Planer unter derselben Sperre statt eines vorab berechneten Bestands, damit gleichzeitige Änderungen nicht auf veraltetem Stand beruhen. | Kompiliert mit `-Werror`, Regel- und Fake-Tests ausgeführt; Review Lennart fand entweichenden `SpeicherFehler` im Fake (Commitpunkt) → Neuladen und Vergleich alt/neu ergänzt, fünf Regressionstests |
| 12 | 10.11.2026 | Tom | Claude (Anthropic) | PL-02: Albumformulare (Erstellen/Umbenennen) mit UI-Modell und Tests | `AlbumFormularModell`, Dialog `AlbumFormular`, Buttons in der Übersicht, `nachAenderungLaden` im Navigationsmodell | **Verworfen:** Längen- und Leerprüfung zusätzlich in der Oberfläche (z. B. Button deaktivieren ab 51 Zeichen) – hätte Regel GR-01 doppelt und mit Abweichungsrisiko (Codepoints vs. UTF-16) in die UI gebracht; Prüfung bleibt allein im `AlbumService`. | Kompiliert mit `-Werror`, 131 Tests lokal grün; manuelle Prüfung im Fenster (I-02) durch Tom offen |

## Einzelnachweise

### 10.11.2026 – CI-Actions (Lennart)

- **Auftrag / Prompt (gekürzt):** CI-Paket aus dem Arbeitsplan umsetzen; aktuelle offizielle Action-Releases und Kompatibilität prüfen. Java 21, Maven-Wrapper, drei Betriebssysteme und verpflichtende Checknamen erhalten. TESTING/AI_USAGE nachführen, fachlicher Branch, Commit/Push/PR als „Teil von #14“, Review bei Robin, CI verfolgen; kein Merge und keine parallelen Funktionsänderungen.
- **Übernommen / Entscheidung:** Zwei Versionsänderungen im Workflow nach Prüfung der offiziellen Release-Seiten, versionierten READMEs und `action.yml` (Node 24). Exakte Release-Tags statt beweglicher Major-Tags gewählt. Die neue Checkout-Absicherung betrifft andere Ereignistypen; unser Workflow bleibt bei `push`/`pull_request`. Keine zusätzlichen Action-Eingaben erforderlich.
- **Tatsächlich geprüft:** Unveränderter Workflow-Inhalt außerhalb der zwei Versionen, unveränderte lokale AGENTS, `git diff --check`; Maven/JDK-Version und sauberer Mac-Build mit 120 bestandenen Tests. Doppelte generierte Klassen im ersten Lauf durch Neuaufbau beseitigt, ohne Quellen anzupassen; Cache-Zugriff für `clean verify` nötig. Details und Grenzen in TESTING.md. Die GitHub-Läufe werden im PR belegt; dies ersetzt kein unabhängiges Review und keinen UI-Nachweis.

### 10.11.2026 – Lokale Konfliktlösung von PR #13 (Niklas)

- **Auftrag / Prompt v1 (gekürzt):** Prüfen, ob Codex den Konflikt von Toms PR #13 selbst beheben kann; vorhandene Arbeitsdateien bewahren. Die bisherige Vorgabe zu Commit/Push durch die PR-Autoren gilt bis zu einer neuen Freigabe weiter.
- **Erweiterter Auftrag / Prompt v2 (10.11.):** Nach gelösten Konflikten PR #13 veröffentlichen und bei erfüllten Voraussetzungen freigeben/mergen, das lokale Repository aktualisieren sowie PR #19 erneut prüfen. Damit sind Commit, Push und Merge für diese Konfliktlösung ausdrücklich beauftragt; vorhandene Arbeitsdateien bleiben erhalten.
- **Umsetzung:** Separater Worktree auf PR-Head `2b54eeb`, main `2f8fde9` ohne Commit eingearbeitet. AGENTS-Kopfhinweis mit den neuen Regeln und dem Bildanzeige-Stand kombiniert; in AI_USAGE beide Tabellenzeilen erhalten und eindeutig nummeriert. Die automatisch zusammengeführte Architektur bewahrt sowohl D6-Sperrregel als auch Bildanzeige-Abschnitt. Keine Codeänderung gegenüber main.
- **Bewertung / Entscheidung:** Keine vollständige Datei durch nur eine Konfliktseite ersetzt. Lennarts bestehende Nr. 7 bleibt stabil; Toms Doku-Nachweis erhält Nr. 8. Der Verweis in der PR-Beschreibung ist entsprechend anzupassen. KI-Unterstützung ersetzt keine erneute menschliche Reviewfreigabe des anschließend veröffentlichten Commits.
- **Tatsächlich geprüft:** `.\mvnw.cmd -version`, danach `.\mvnw.cmd verify` unter Oracle JDK 21.0.12.1 und Maven 3.9.11, Windows 11 amd64: 120 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen. Kein neuer Test und kein GUI-/Recovery-Test. Lokale Konfliktlösung vorbereitet; noch kein Commit/Push und keine GitHub-CI für diese Zusammenführung.

### 09.11.2026 – Bildanzeige-Paket (Lennart)

- **Auftrag / Prompt v1 (gekürzt):** AGENTS/Requirements vollständig lesen, aktuellen Git-/Vertragsstand prüfen. BildAnzeige mit nicht erlaubten Nullwerten und Pfad genau bei VORHANDEN; nur lesenden BildAnzeigeService mit `bildFuer(PhotoId)`/`bilderVon(AlbumId)` implementieren. Bestand für die Liste einmal laden, bestehende Bildstatusprüfung wiederverwenden, unbekannte IDs fachlich ablehnen. Alle vier Zustände, keine Speicherung und Originalschutz mit Fakes und echter JSON-/Datei-Integration testen. Main nur bei vorhandenem UI-Übergabepunkt anbinden; keine parallele Galerie. Eigener Branch, `verify`, Dokumentation und PR; kein Merge.
- **Werkzeug / Ergebnis:** Codex (OpenAI); zwei Anwendungstypen, ergänzte `FOTO_NICHT_GEFUNDEN`-Fehlerart, drei Testklassen und unmittelbar betroffene Dokumentation. Bestehendes Issue #14 deckt den Platzhalterweg ab; kein zusätzliches Issue angelegt.
- **Abgleich / Entscheidung:** Die API folgt der ausdrücklichen Teamabstimmung. Josephs gemeldete lokale Fehlerart war auf dem abgerufenen main und in seinem offenen BildAnalyse-PR noch nicht vorhanden; hier einmalig ergänzt, später wiederzuverwenden. Keine eigene Datei-/Dekodierprüfung eingebaut. Eine ungenutzte Main-Verdrahtung wurde nicht aufgenommen: `FrameVaultApp` akzeptiert bisher nur AlbumService/Executor. Dienst und Tests sind fertig, UI-Übergabe und echte Anbindung bleiben explizit offen (docs/BILDANZEIGE.md).
- **Tatsächlich geprüft:** Mac/JDK 21.0.8, Maven 3.9.11, `./mvnw -o verify`: 120 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen; 20 neue Testausführungen einschließlich echter JSON-/PNG-Neuladung. Diff- und eigener Codeabgleich mit Vertrag/AK; keine unabhängige menschliche Prüfung dadurch ersetzt. Kein GUI-Test und keine globale Java-Änderung. Details in TESTING.md.

### 06.11.2026 – PL-03, JSON-Persistenz und Bildablage (Robin)

- **Aufgabe:** Umsetzung der JSON-Persistenz und lokalen Bildablage für FrameVault. Datenbestand speichern und laden, Datenordner verwalten und zugehörige Tests durchführen.
- **Werkzeug:** Claude (Anthropic): Erstellung der Speicherklassen und Tests nach Datenvertrag v1.0. ChatGPT (OpenAI): Unterstützung bei lokaler Entwicklungsumgebung, Testausführung und GitHub.
- **Ergebnis:** JSON-Persistenz, lokale Bildablage, Datenordnerverwaltung und zugehörige JUnit-Tests. Jackson 2.21.8 eingebunden; PR #9 erfolgreich in `main` integriert.
- **Bewertung und Entscheidung:** Die KI-gestützte Umsetzung wurde nach dem Datenvertrag v1.0 übernommen. Die zunächst erfolgreichen Tests deckten jedoch nicht alle Ladefehler ab: Bei der späteren PL-05-Anbindung fand und korrigierte Niklas laut seinem Einzelnachweis zwei Probleme im Speicheradapter – die unzuverlässige Unterscheidung zwischen fehlenden und nicht lesbaren Dateien mit `Files.exists` sowie eine technische Null-Ausnahme bei JSON-Inhalt `null`. Diese Fälle zeigen eine Lücke der ursprünglichen Implementierung und Testabdeckung; grüne Tests allein waren kein ausreichender Nachweis für die vollständige Fehlerbehandlung. Die Korrekturen und zusätzlichen Regressionstests stammen aus Niklas’ Arbeit. Löschen und Recovery (D6) bleiben für eine separate Umsetzung offen.
- **Eigene Prüfung:** `.\mvnw.cmd verify` unter Windows erfolgreich ausgeführt. Alle drei GitHub-CI-Checks erfolgreich. Integration über Pull Request #9.

### 09.11.2026 – D6-Bestandsprüfung und UI-Abhängigkeiten (Niklas, historischer Prüfstand)

> Rückblick auf `origin/main` bei `0c941a2`. Die Aussagen zu damals fehlender Dokumentation und offenen Abstimmungen sind keine aktuelle Bestandsauskunft; D6-Präzisierungen liegen inzwischen in Requirements v2.3 und Datenvertrag auf `main` bei `d137446` vor.

- **Auftrag / Prompt, Version 4 (gekürzt):** Repository und aktuellen `origin/main` prüfen, AlbumService-Anbindung und formalen PR-Status auseinanderhalten; vier vereinbarte D6-Ergebnisse, Sperrstatus und Start-/Vorgangsübergabe mit vorhandenem Code abgleichen. Nur bei vorhandenen Schnittstellen und gemergtem bisherigem PR auf neuem Branch `feature/pl-05-speicherstatus` anbinden. Bei fehlenden Verträgen zuerst Befund berichten, keine eigenen Ergebnistypen oder Recovery bauen. Vier Zustände und erneut scheiternden Bereinigungsstart mit Testdoubles prüfen, soweit die Schnittstellen vorhanden sind; `verify`, Java-Version, TESTING/AI_USAGE und offene Nachweise ehrlich dokumentieren. Commit/Push übernimmt Niklas.
- **Werkzeug:** Codex (GPT-6), lokale Datei-/Shell-Werkzeuge und zwei parallele Agenten für lesende Dokumentations- und Codeprüfung; GitHub-Connector für PR-Metadaten (Zugriff fehlgeschlagen). Keine Teamnachrichten, kein Commit/Push, kein Fensterstart.
- **Befund:** Arbeitsbranch `feature/pl-05-albumservice` bei `c335a17`, anfangs sauber. Nach Fetch enthält `origin/main` (`0c941a2`) die vorhandene AlbumService-Anbindung samt Reviewfix. Der formale PR-Status blieb unbestätigt; Niklas wurde gefragt. Die neue Vereinbarung steht bereits auf `origin/docs/d6-ergebniszustaende` (`45a435c`), aber noch nicht auf dem geprüften `main`. Dieser Branch ändert nur Datenvertrag und Requirements. Koordinator, Journal, vier Änderungszustände und Sperr-/Startstatus fehlen im Code; die UI bietet bislang ausschließlich lesende Navigation.
- **Bewertung / Entscheidung:** Keine abhängige UI-Implementierung und kein neuer Speicherstatus-Branch. Eigene Ergebnis-Enums, Sperrheuristiken und UI-Recovery verworfen, weil sie die fehlenden gemeinsamen Verträge ersetzen würden. `UNKLARER_ZUSTAND` bleibt als bestehender Ladefehler eingeordnet; erfolgreiches Lesen ist keine fachliche Schreibfreigabe. Die Dokumentation von Tom/Robin nicht dupliziert oder selbst umgeschrieben. Nur TESTING/AI_USAGE und AGENTS um Befund, Teamfragen und geplante Prüfungen ergänzt.
- **Tatsächliche Prüfung:** `.\mvnw.cmd verify` unter Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11 amd64: **96 Tests bestanden**, 09.11.2026, 12:00 Uhr Europe/Berlin. Zuvor Sandbox-Versuch vor Testbeginn am Maven-Cache gescheitert; erfolgreicher Lauf mit Benutzer-Cache. Bestehende Modelltests prüfen Ladefehler/Wortgrenze, keine D6-Ergebnisse. Details und manuelle Prüffolge in TESTING.md. Keine neuen Tests, Crash-, Recovery-, Prozessneustart- oder manuellen UI-Nachweise; menschliches Review dieses Befunds steht aus.

**Dokumentationspflege am 10.11.2026:** Auf Niklas' ausdrücklichen Auftrag kennzeichnet Codex diese bisherigen lokalen Ergänzungen als historischen Prüfstand und fasst AGENTS/AI_USAGE/TESTING in einem lokalen Dokumentationscommit zusammen. Die historischen Testergebnisse bleiben unverändert; geprüft wird der Dokumentationsdiff, ohne erneuten Maven- oder UI-Test.

**Reviewkorrektur am 12.11.2026:** Niklas beauftragt die Bearbeitung von Toms offenen Punkten auf demselben PR-Branch, Commit/Push und erneute Review-Anfrage; die neue KI-Ablage erst nach dem Merge von #28 verwenden. Codex (GPT-6) gleicht die datierten Fragen mit main `1ee5452`, Toms Review, den Vertragstypen aus #24 und Formular-/AlbumService-Aufrufen aus #25 ab; keine Subagenten. Aktuelles main wird ohne Konflikt eingearbeitet. TESTING erhält den heutigen Stand zu #12/#24/#25 und die weiterhin offene Dateikoordinator-/Sperranbindung, interne Werkzeugdetails werden dort gekürzt. Die historischen Befunde, Tests und Grenzen werden nicht überschrieben; die bereits geklärten Fragen werden nicht als weiterhin offen ausgegeben. Geprüft werden relative Links, der Dokumentationsdiff und der Erhalt der früheren Nachweise; keine lokalen Maven-/Fenster-/Crash-/Wiederanlauftests erneut ausgeführt. Bis zum Merge von #28 bleibt dieser Nachweis hier; anschließend vollständig einschließlich der Nachträge nach `docs/ai-usage/pl-05-d6-bestandspruefung.md` übertragen. Tom prüft den neuen Commit; der Merge bleibt bei Niklas.

### 09.11.2026 – Toms Review-Anmerkungen zu PL-05 (Niklas)

- **Auftrag / Prompt, Version 3 (gekürzt):** Auf dem bestehenden PR-Branch Elternordnerprüfung aus `JsonBestandSpeicher.laden()` auslagern, Datei-statt-Ordner von Erststart und Lesefehlern unterscheiden, Team-Verweise in Fehlertexten durch passende Nutzerhinweise ersetzen; NFA-01 und Fehlercodes bewahren. Gezielt testen, `verify` ausführen, TESTING/AI_USAGE aktualisieren. Commit und Push übernimmt Niklas.
- **Werkzeug:** Codex, lokale Datei-/Shell-Werkzeuge; keine Subagenten, keine Teamnachrichten oder Git-Veröffentlichung.
- **Ergebnis:** `pruefeDatenordner()` prüft nach fehlgeschlagenem Dateilesen die Ordner von der Wurzel zum Datenordner. Fehlende Unterordner bleiben zulässig; Ordnerkonflikte und echte IO-Fehler werden nicht zu leeren Beständen. Ein finaler Fehlersubtyp mit festem Text erhält `NICHT_LESBAR` und macht den Grund auch in der UI sichtbar. Bestehende Schreib-/Recovery-Logik unverändert.
- **Bewertung/Entscheidung:** Beliebige technische Ausnahmeinhalte nicht an die UI durchreichen. Bei beschädigten/unklaren Beständen Schließen und Erhalt der Dateien empfehlen; Neustart ausdrücklich nicht als Reparatur ausgeben. Nur unerwartete Fehler verweisen auf den vorhandenen Wiederholen-Button und gegebenenfalls Neustart. Kein neuer Fehlercode und keine automatische Wiederherstellung zugesagt.
- **Nachweis:** `.\mvnw.cmd verify` unter Oracle JDK 21.0.12.1 und Maven 3.9.11: 96 Tests bestanden, keine Fehler/Fehlschläge/übersprungen. Temporäre Dateisystemtests und UI-Modelltests erweitert, Wortgrenze der betroffenen Meldungen geprüft; `git diff --check` erfolgreich. Keine manuelle Sichtprüfung der neuen Meldungen und keine erneute Review-Freigabe behauptet; Details in TESTING.md.

### 07.11.2026 – PL-05, Service-Anbindung (Niklas)

- **Aufgabe:** Vorhandenen Arbeitsbranch und ungewöhnliche unversionierte Datei prüfen, Remote-Stand abrufen, Architektur/Verträge lesen und den kleinsten vollständigen Navigationsschritt mit vorhandenen Diensten umsetzen. Keine Löschung als Anwendungsfunktion und keine v1.1-Funktionen. Commit/Push zunächst ausgeschlossen, nach erfolgreichem manuellem Starttest von Niklas ausdrücklich beauftragt; PR bleibt bei Niklas.
- **Werkzeuge:** Codex, lokale Shell-/Dateiwerkzeuge, Agenten für Schnittstellenprüfung, JDK-Suche, Tests, Code-Review und unmittelbar betroffene Dokumentation; Computer-Use-Skill (`computer-use`, Fassung 26.1103.31037) für den Fenstercheck. Keine Kommunikation an Teammitglieder oder externe Dienste mit Projektinhalten.
- **Befund:** PL-02 und PL-03 bereits in `origin/main`, Arbeitsbranch identisch. Datei `icht und Navigation mit Testqq` enthält 723 Byte Git-Diffstat mit ANSI-Codes, als versehentliche Terminalausgabe ausschließlich diese Datei gelöscht. Keine anderen anfänglichen lokalen Änderungen. Der im IDE-Kontext geöffnete Datenvertragsentwurf außerhalb des Repositorys ist älter als `docs/DATENVERTRAG.md` und blieb unverändert.
- **Übernommen:** Gemeinsamer `AlbumService`, `Album`/`Photo` und `JsonBestandSpeicher` mit `Datenordner`; Verdrahtung in `Main.Start`. UI-Modell mit getrennten Hintergrund-/UI-Executors, Album-ID-Auswahl, eindeutigen Lade-/Fehler-/Leerzuständen und Schutz vor verspäteten Ergebnissen. Zwei gefundene Ladeprobleme im vorhandenen Adapter korrigiert: `Files.exists` unterschied nicht zuverlässig zwischen fehlend und nicht lesbar; JSON `null` führte zu einer technischen Null-Ausnahme.
- **Bewertung/Abgrenzung:** Fehlende Albumformulare nicht durch eigene Formulare ersetzt (Tom). Keine Seed-Beispielalben als echte Daten; `NavigationTestdaten` entfernt. Keine Anzahl pro Album in der Übersicht, da die API diese nicht liefert und `fotosVon` jedes Mal den gesamten Bestand liest. Keine Speicher-/Fachvertragsänderung oder D6-Entscheidung vorweggenommen. Bildzugriff über Foto-ID bleibt mit Robin/Joseph abzustimmen.
- **Tatsächlich geprüft:** Repository-/Branch-/Remoteprüfung und Fetch, JDK-/Maven-Versionen, `.\mvnw.cmd verify` mit 91 bestandenen Tests einschließlich 17 neuer Navigations- und vier Speicher-Regressionen, `git diff --check`, zusätzlicher Agenten-Codecheck. Ein Test-Compilefehler wurde vor dem erfolgreichen Lauf korrigiert. Echter JSON-Neuladetest in temporärem Ordner, kein erfolgreicher manueller Anlegen-/Neustartlauf. Details einschließlich fehlgeschlagener Versuche stehen in `TESTING.md`.
- **Fenstercheck:** Getrennter Testordner, JavaFX gestartet; Accessibility-Leerzustand bestätigt. Screenshot-/Aktivierungsprobleme verhinderten eine zuverlässige Sicht-/Klickprüfung. Keine menschliche Prüfung als Agentenergebnis ausgegeben.
- **Nachprüfung nach Nutzerhinweis:** Niklas bestätigte die anfänglich fehlende JDK-21-Installation und installierte sie selbst nach. Codex ermittelte `C:\Program Files\Java\jdk-21.0.12.1`, prüfte `java`, `javac` und die tatsächlich von Maven verwendete Version und setzte `JAVA_HOME` ausschließlich für den Buildprozess. Nach Prüfung des erzeugten Buildordners: `.\mvnw.cmd clean`, dann `.\mvnw.cmd verify` mit Oracle 21.0.12.1 (`21.0.12.1+1-LTS-4`); vollständige Neukompilierung und **91 Tests bestanden**, 07.11.2026, 10:05 Uhr Europe/Berlin. Dokumentation nachgeführt, keine Quellcodeänderung oder dauerhafte Windows-Konfiguration.
- **Manuelle Rückmeldung und Git-Auftrag:** Niklas meldet nach der JDK-21-Startanleitung „Der test hat funktioniert“ und beauftragt Commit und Push auf den bestehenden Arbeitsbranch. Starttest als Nutzerrückmeldung dokumentiert; keine pauschale Abnahme aller Klick-/Fehler-/Neustartszenarien abgeleitet. PR und Auswahl von Lennart als Reviewer übernimmt Niklas. Die Teamnachricht wird nur als Entwurf bereitgestellt, nicht versendet.
- **Offen:** Vollständige manuelle Bedienung unter JDK 21, macOS, Teamreview/CI dieses Standes und Integration von Toms Formular. Agentenprüfung ersetzt kein fremdes menschliches Review.

#### Verwendeter Nutzerauftrag (Prompt, Version 2; gekürzte Arbeitsfassung)

> Im bestehenden Branch feature/pl-05-albumservice im Repository photo-album-se arbeiten.
> Repository, Remote, Branch und Status sowie Größe/Inhalt von „icht und Navigation mit Testqq“ prüfen;
> nur diese Datei bei leerem Inhalt oder versehentlichen Terminaleingaben löschen, andere Änderungen bewahren.
> AGENTS, REQUIREMENTS, Umsetzungsplan, Entwicklungs-, Architektur- und Vertragsdokumente lesen;
> git fetch origin, nur zulässigen Fast-Forward, kein Reset/Force-Push.
> Albumübersicht an den vorhandenen AlbumService anbinden, Öffnen und Auswahl über stabile ID,
> Auswahl beim Zurückkehren erhalten, leeren Bestand und Ladefehler unterscheiden,
> langsames Laden außerhalb des JavaFX-Threads, gemeinsame Foto-Schnittstellen nutzen.
> Bestehende Modelle/Dienste/Speicher verwenden; keine Beispielalben als Nutzerdaten,
> keine eigenen Formulare (Tom), keine Löschung (D6 offen), keine v1.1-Funktionen.
> Tatsächliches Maven-JDK prüfen, vorhandenes JDK 21 nutzen, verify ausführen,
> gezielte Tests und unmittelbar betroffene Dokumentation, TESTING und AI_USAGE aktualisieren.
> Nur ausgeführte Prüfungen dokumentieren; manuelle Prüffolge einschließlich Neustart
> nach Anlage über vorhandene Anwendungsfunktion und fehlende Schnittstellen nennen.
> Commit, Push und Pull Request übernimmt Niklas.

### 06.11.2026 – PL-05, erste Navigation (Niklas)

- **Aufgabe:** Niklas' erster Schritt für UC-02/FA-06: Übersicht, Album öffnen, Fotoeinträge sehen, zurückkehren; leeres Album berücksichtigen.
- **Werkzeug:** Codex; lokale Datei-/Shell-Werkzeuge und Computer-Use-Skill zur Sichtprüfung. Keine Produkt-KI.
- **Ergebnis:** `FrameVaultApp` bindet `AlbumNavigation` mit separaten `NavigationTestdaten` ein. Keine Anwendungsdienste im Branch vorgefunden, keine gemeinsamen Schnittstellen ergänzt. Build erfolgreich mit zehn vorhandenen Tests; Grenzen der Fensterprüfung stehen in `TESTING.md`.
- **Bewertung und Entscheidung:** Testdaten nur im Arbeitsspeicher und sichtbar gekennzeichnet, weil echte Dienste fehlen. Einen vorläufigen gemeinsamen Service-/Repository-Vertrag verworfen, da dies den vereinbarten Umfang und die Abstimmung mit PL-02/03/04 vorwegnehmen würde. Noch keine Abnahme von AK-06.1 mit gespeicherten Daten. Menschliche Prüfung durch Niklas und Teamreview stehen aus; kein Commit oder Push durch den Agenten.
- **Historische Nutzung:** `AGENTS.md` dokumentiert frühere KI-Unterstützung zu Quellen, Requirements und Diagrammen. Diese wurde in diesem Schritt nicht erneut durchgeführt; der vorliegende Eintrag ersetzt nicht die noch zu vervollständigenden Kursnachweise.

#### Verwendeter Nutzerauftrag (Prompt, Version 1)

> Ich bin Niklas und bearbeite PL-05 in FrameVault. Lies zuerst AGENTS.md,
> REQUIREMENTS.md, docs/UMSETZUNGSPLAN.md und docs/ENTWICKLUNG.md.
> Prüfe den aktuellen Quellcode, insbesondere FrameVaultApp.java.
>
> Setze als ersten kleinen Schritt die Navigation um. Ich möchte eine
> Albumübersicht sehen, ein Album öffnen, dessen Fotoeinträge sehen und
> zurück zur Übersicht wechseln können. Berücksichtige auch ein leeres Album.
>
> Verwende bereits vorhandene, abgestimmte Anwendungsdienste, falls sie
> inzwischen im Branch verfügbar sind. Andernfalls nutze klar getrennte
> Testdaten. Die Testdaten sollen später leicht ersetzbar sein und dürfen
> nicht als echte Nutzerdaten gespeichert werden.
>
> Tom übernimmt die Albumformulare. Beschränke diesen Schritt auf die
> Navigation und die Anzeige. Halte Import, Speicherung, Löschung, Tags
> und neue gemeinsame Schnittstellen aus dieser Änderung heraus.
>
> Führe den Maven-Verify-Build aus. Erkläre mir anschließend die geänderten
> Dateien und wie ich den Ablauf im Fenster selbst prüfen kann.
> Commit und Push übernehme ich nach meiner Prüfung.
