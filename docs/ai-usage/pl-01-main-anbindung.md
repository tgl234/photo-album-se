# PL-01 – Main-Anbindung der Bildanzeige

## 19.11.2026 – Mac-Gegenprobe zum integrierten Fotoimport

- **Auftrag und Werkzeuge:** Lennart beauftragte die Planung, Durchführung und
  Nachkontrolle der Mac-Gegenprobe zu #38. Codex, Git/GitHub, Maven/JavaFX und
  lokale Prüfskripte für künstliche Testbilder sowie Hash-, Zeit- und JSON-Vergleiche;
  CUA zur Fenstererfassung versucht.
- **Übernommen und verworfen:** Drei echte Main-Starts in einem isolierten Checkout
  und mit eigenen synthetischen Dateien. CUA konnte das Java-Fenster nicht erfassen.
  Lennart bediente und bestätigte die sichtbaren Schritte im nativen Fenster;
  Rechnerprüfungen und Nutzerbeobachtungen sind getrennt dokumentiert. Keine
  Anwendungskorrektur aus der beobachteten Abweichung abgeleitet.
- **Prüfung und Bewertung:** Unabhängiger Abgleich von Originalen, Bestand und
  Kopien je Phase. Nach Rückgabe der Testkopie stimmt der Dateibestand wieder mit
  dem Importstand überein. JavaFX-Verify mit JDK 21: 388 bestanden, zwei
  Mess-Opt-ins, keine Fehler. Die sichtbare Dialogreihenfolge weicht vom Bericht ab
  und bleibt als konkreter UC-05-Befund festgehalten.
  [Mac-Prüfprotokoll](../pruefprotokolle/PL-01_Import_macOS_2026-11-19.md).

## 12.11.2026 – Umsetzung und Prüfung, Teil von #14

**Verantwortung:** Lennart. **Werkzeug:** Codex; genaue Modellversion nicht separat ermittelt. Verwendet: lokale Datei-/Codeprüfung, Patch-/Shellwerkzeuge, Maven/JUnit/JavaFX; CUA-Erfassungsversuch für das Main-Fenster. Keine Skill-Nutzung für dieses Implementierungspaket. [Gemeinsame Regeln](../../AI_USAGE.md).

### Auftrag / Promptfassung 1 (12.11.2026, gekürzt)

> Übernimm Lennarts Implementierungsarbeit im vorbereiteten Worktree `framevault-main-anbindung`, Branch `feature/pl-01-main-bildanzeige`, Basis `331e838`. Beginne mit Main, keine erneute allgemeine Planung. Lies AGENTS/REQUIREMENTS, Bildanzeige-/Entwicklungs-/Architekturunterlagen und persönlichen Plan. Bestimme den Datenordner einmal; übergib dieselbe JsonBestandSpeicher-Instanz an AlbumService und BildAnzeigeService sowie DateiBildAblage im selben Ordner. Verwende `FrameVaultApp(alben, bilder, hintergrund)` und erhalte Executor/Schließen. Teste mit JDK 21, JavaFX-Opt-in und getrennten Forks. Prüfe AK-IMG-01 über tatsächlichen Main-Start mit zwei künstlichen Bildern und externen Originalen: schließen, Kopie entfernen, neu starten, Galerie/Einzelansicht und Metadatenerhalt; zusätzlich Dekodierfehler. Trenne automatisierte Ergebnisse, eigene Beobachtungen und Nutzerbestätigungen. Pflege TESTING und Paket-KI-Nachweis. Keine schreibenden Git-Aktionen, Änderungen am Hauptcheckout, Teamnachrichten oder fachfremde Implementierungen. Übergabe an Koordinationschat mit „Teil von #14“; Issue nicht schließen.

Der vollständige Nutzerauftrag und die drei gezielten Sichtprüfungsantworten liegen im Arbeitschat. Die obige Fassung ist ausdrücklich eine Kürzung, kein nachträglich behaupteter Originalwortlaut des gesamten Auftrags.

### Übernommenes Ergebnis und kritische Prüfung

- `Main.Start` erzeugt beide Dienste am bestehenden Verdrahtungsort. Derselbe Speicher und Datenordner; bisheriger Hintergrund-Executor und `stop()` bleiben erhalten. Keine Änderung an Galerie, Anzeigeverträgen oder Infrastrukturimplementierung.
- Der reale Git-Stand enthält bereits PR #30 (`bd3f3a5` als Vorfahr), entgegen der vorsichtigen Ausgangsannahme im Auftrag. Bestehenden Importcode nur als Bestand behandelt, nicht in diesem Paket weiterimplementiert.
- Die bestehenden Fensterprüfungen instanziieren die Oberfläche direkt. Sie würden den alten Main-Aufruf nicht erkennen. Deshalb eine gezielte Regression für `Main.Start` einschließlich tatsächlicher Bilddekodierung und Executor-Ende ergänzt; keine Tests allein für die Testanzahl.
- Die CUA-Erfassung konnte das Java-Fenster nicht erfassen. Daraus wird kein visueller Erfolg abgeleitet. Drei echte Main-Prozesse vorbereitet; Lennart bestätigt die normalen Bilder, den Platzhalter nach Kopieverlust/Neustart und den zusätzlichen Dekodierfehler jeweils in Galerie und Einzelansicht. Daten-/Originalerhalt zusätzlich maschinell geprüft.
- Architektur-/Entwicklungstexte auf den jetzt vorhandenen Main-Aufruf berichtigt. Historische Testabschnitte erhalten; neue Ergebnisse gesondert ergänzt. Es gab keinen zusätzlich erzeugten und anschließend verworfenen KI-Lösungsvorschlag; die Bewertung betrifft die konkrete Umsetzung und die Nachweisgrenzen.

### Tatsächlich ausgeführte Prüfungen

macOS 26.6.2/arm64, JBR/JDK 21.0.8, Maven 3.9.11, JavaFX 21.0.6; JAVA_HOME prozesslokal. Erster Sandbox-Verify scheitert am JavaFX-Native-Cache sowie nativen Test-JVM-Abbrüchen. Vollständiger Desktop-Verify anschließend **285 erfolgreich**; nach neuem Main-Test vollständiger abschließender Verify **286 Tests, 0 Fehler/Fehlschläge/übersprungen**, darunter acht JavaFX-Fensterausführungen. Befehl: `./mvnw -B verify -Dframevault.javafxTests=true -DreuseForks=false`. Kein Test deaktiviert.

Drei tatsächliche Main-Starts mit getrenntem künstlichem Testbestand, jeweils regulär geschlossen (Exit 0). Nutzer bestätigt beide Bilder, fehlende Kopie nach Neustart und Dekodierfehler; JSON, Kontrollkopie und externe Originale nach SHA-256 und Änderungszeit unverändert. [Detailliertes Prüfprotokoll](../pruefprotokolle/PL-01_main-anbindung_macOS_2026-11-12.md), [TESTING](../../TESTING.md).

### Entscheidung und offene Grenzen

Diff lokal zur fremden Prüfung vorbereiten. Keine Commits, Pushes, PRs oder Teamnachrichten durch diesen Chat; lokale AGENTS-Regeln erhalten und vom Funktionspaket ausschließen. Keine eigene visuelle Agentenabnahme behauptet. CI und fremdes Review des später veröffentlichten Stands, weitere Plattformen, NFA-05 und weitere Aufgaben aus #14 bleiben offen. Keine Koordinator-/Recovery-/Import-/v1.1-Erweiterung in diesem Paket.
