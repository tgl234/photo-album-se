# PL-01 – JaCoCo-Auswertung je Schicht

18.11.2026 · Lennart · Teil von #14 · Basis main `9017bca44a5cbbb3157e7456e186c2805681fe63`.

[Gemeinsame Regeln](../../AI_USAGE.md) · [Ergebnis und offene Folgeprüfungen](../COVERAGE.md)

## Auftrag und Promptfassung 1

Nutzerentscheidung: Mac-Performance-Diagnose bis zum Abschluss der relevanten UI-PRs #36/#38 zurückstellen. Stattdessen „JaCoCo pro Schicht auswerten und relevante Testlücken erfassen“. Anschließender Auftrag: „Alles klar, dann beginn erstmal mit Schritt 1. Verfasse mir davor aber bitte eine kurze Nachricht für Niklas mit der bitte seine Changes umzusetzen damit ich weitermachen kann“.

Die gewünschte Nachricht wurde im Arbeitschat vor der Analyse als abschickbarer Text entworfen, nicht versandt. Umfang dieser Arbeit: bestehende Tests ausführen, getrennte Coverage-Datensätze auswerten, fachlich relevante Lücken am Code und den Tests prüfen, Prioritäten und zuständige Pakete vorschlagen. Keine zusätzliche Feature-/Testimplementierung, keine eigene Galerie-/Importänderung oder Performance-Messung.

Werkzeuge: OpenAI Codex (konkrete Modellkennung nicht gesondert verifiziert), lokale Datei-/Git-/Python-Prüfung, Maven/JDK 21/JUnit/JaCoCo/JavaFX und GitHub-CLI. Offizielle JaCoCo-Dokumentation zu Counterdefinitionen und Agent-Append gelesen. Keine Skills, Subagenten oder zusätzlichen Bibliotheken für dieses Paket.

## Verfahren und kritisch bewertete Entscheidungen

- Frisch vom tatsächlichen main 9017bca auf `docs/jacoco-schichtenanalyse` begonnen, fremde offene PRs nicht übernommen. Aktives Doku-Paket #43 separat belassen. Lokale AGENTS und vorhandene NFA-Bestände erhalten; generierte Klassen/Compilerstatus/alte Berichte und Ausführungsdaten vorab gesichert statt `clean` auszuführen.
- Zwei komplette Testprofile auf identischem Quellenstand, mit jeweils frischer Ausführungsdatei: Standard und explizit aktivierte JavaFX-Suite mit getrennten Forks. Innerhalb der JavaFX-Suite Append für die einzelnen Test-JVMs aktiv; Standarddaten vor dem zweiten Lauf gesichert und aus dem aktiven Ziel verschoben. XML/Surefire/HTML/CSV/exec/Logs pro Profil erhalten und Hashes dokumentiert.
- **Verworfen:** alte `jacoco.exec` weiterverwenden oder beide Profile zusammenführen. Das würde die Herkunft der abgedeckten UI-Pfade verschleiern. Ebenso keine Klassen-/Zweigausschlüsse zur kosmetischen Verbesserung und kein einheitlicher Prozentwert als Freigabe der ganzen App.
- **Verworfen:** jeden roten/grauen Bereich als Produktfehler oder gleich wichtige Testaufgabe einstufen. Ergebnisse stattdessen mit aktuellem Code und bereits vorhandenen Tests abgeglichen. Defensive/OS-spezifische Fälle, Komfortfabriken und echtes Datenverlust-/Recovery-Risiko getrennt bewertet. Keine vorhandenen Journal-/Rollbacktests pauschal als fehlend dargestellt.
- COV-01 bis COV-08 sind konkrete vorgeschlagene Folgeprüfungen mit erwarteter Beobachtung und zuständigen Paketen, keine Teamzusagen. Vor allem D6-Metadatenfehler rund um den Commitpunkt, scheiternder Rollback und Journal-Integritätsabwehr priorisiert. Keine Reparatur oder zweite Transaktionslogik implementiert.

## Tatsächlich geprüft und Grenzen

macOS 26.6.2 arm64, JetBrains JDK 21.0.8 prozesslokal, Maven 3.9.11, JaCoCo 0.8.14, JavaFX 21.0.6. Standard: 343 bestanden, elf Opt-in-/Desktop-Definitionen ausgelassen (354), null Fehler, BUILD SUCCESS. JavaFX: 361 bestanden, zwei separate Mess-Opt-ins ausgelassen (363), null Fehler, BUILD SUCCESS. Die tatsächliche Bildschirmkalibrierung und das Generator-/Serienwerkzeug wurden nicht aktiviert. Rohdaten und Zeiten in [COVERAGE.md](../COVERAGE.md), [TESTING.md](../../TESTING.md#18112026--pl-01-jacoco-auswertung-je-schicht-teil-von-14) und der verlinkten CSV/Evidenz-JSON.

Paket-/Gesamtzähler gegengeprüft, Quell- und Bestandsdateihashes unverändert. Eigene Code-/Testlektüre erklärt die Zahlen, ersetzt aber weder unabhängiges Review noch neue fachliche Fehlerproben. Keine neuen Tests geschrieben, keine Produktfehler reproduziert, keine Windows-Coverage, manuelle Abnahme oder vollständige D6-/NFA-05-/Release-Freigabe. Erfasste Lücken bleiben offen; spätere UI-/Start-Integration erneut bewerten. Veröffentlichung als eigener PR mit `ai-assisted`, Teil von #14 und fremdem Review; lokale AGENTS nicht committen, kein eigenmächtiger Merge.


## Reviewkorrektur zu PR #44

Auftrag im Arbeitschat: Reviewfeedback zur bestehenden `.tmp`-Schreibfehlerabdeckung in COV-01 und zur Quelle der Klassen-IDs einarbeiten. Codex hat den Test mit den beiden unveränderten Mac-XML-Berichten abgeglichen und die archivierten Ausführungsdaten mit JaCoCo 0.8.14 (`ExecFileLoader`) ausgewertet. Die vorige XML-Prüfung verglich fehlende Klassen-ID-Attribute und konnte daher keine Übereinstimmung der IDs nachweisen. Der erneute Vergleich belegt übereinstimmende IDs für alle 75 gemeinsam erfassten Produktionsklassen. Der allgemeine `IOException`-Catch ist in beiden Profilen abgedeckt. Die P1-Folgeprüfungen für die offenen Commitpfade und das fehlende atomische Ersetzen bleiben bestehen. Das Ergebnis steht in [COVERAGE.md](../COVERAGE.md) und den verlinkten Evidenzdaten. Die Nachprüfung beruht auf den archivierten Testläufen.

### Ergänzung zu den Bildtestdaten und Mac-Berichten

Auftrag im Arbeitschat: Robins offene Rückfragen beantworten, COV-06 mit konkreten synthetischen Testdaten beschreiben und die Mac-Berichte als ZIP bereitstellen. Codex prüfte die Beispiele mit JDK 21 am vorhandenen Analysepfad. Zwei gültige Kontrollbilder wurden akzeptiert, drei gezielte Formatvarianten als `KEIN_BILD` abgelehnt und alle Eingabebytes erhalten. Die Probe und das vorhandene Verhalten begründen die Testvorschläge für #17. Die archivierten XML-Berichte wurden anhand ihrer SHA-256-Werte geprüft und bytegleich gepackt. Die Logkopien ersetzen den lokalen Projekt- und Maven-Cache-Pfad. Weitergabeumfang, Prüfsummen und Befunde stehen in [COVERAGE.md](../COVERAGE.md) und [TESTING.md](../../TESTING.md).
