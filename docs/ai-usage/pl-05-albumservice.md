# KI-Nachweise: PL-05 – AlbumService-Anbindung

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Anbindung vorhandener Dienste (Niklas, 07.11.2026)

- **Datum:** 07.11.2026
- **Person:** Niklas
- **Werkzeug:** Codex (GPT-6; parallele Code-/Testprüfung durch Agenten)
- **Aufgabe / Ziel:** PL-05 an vorhandenen AlbumService/JSON-Speicher anbinden
- **Übernommen:** ID-Navigation, Hintergrundladen, Fehler-/Leerzustände, Tests und Dokumentation
- **Verworfen / geändert:** Keine eigenen Formulare, kein Ersatzservice, kein JSON-Seed; Fotoanzahl erst im geöffneten Album statt vollständigem Laden je Übersichtszeile
- **Eigene Prüfung:** `verify`: je 91 Tests unter JDK 25 und nach Nachinstallation/Neukompilierung unter JDK 21 bestanden; Agenten-Fensterstart/Accessibility unter JDK 25, manueller Start unter JDK 21 von Niklas bestätigt; vollständige Bedienung/Review/CI offen

## Übernommene Einzelnachweise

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
