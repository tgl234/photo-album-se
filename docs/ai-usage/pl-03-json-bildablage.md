# KI-Nachweise: PL-03 – JSON-Persistenz und Bildablage

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Speicherklassen und Tests (Robin, 06.11.2026)

- **Datum:** 06.11.2026
- **Person:** Robin
- **Werkzeug:** Claude (Anthropic), ChatGPT (OpenAI)
- **Aufgabe / Ziel:** PL-03: JSON-Persistenz, Bildablage und Tests
- **Übernommen:** KI-gestützt erstellte Speicherklassen, Jackson 2.21.8 und JUnit-Tests
- **Verworfen / geändert:** Löschen und Recovery (D6) bewusst nicht umgesetzt
- **Eigene Prüfung:** `.\mvnw.cmd verify` unter Windows erfolgreich; drei GitHub-CI-Checks grün; PR #9 gemergt

## Übernommene Einzelnachweise

### 06.11.2026 – PL-03, JSON-Persistenz und Bildablage (Robin)

- **Aufgabe:** Umsetzung der JSON-Persistenz und lokalen Bildablage für FrameVault. Datenbestand speichern und laden, Datenordner verwalten und zugehörige Tests durchführen.
- **Werkzeug:** Claude (Anthropic): Erstellung der Speicherklassen und Tests nach Datenvertrag v1.0. ChatGPT (OpenAI): Unterstützung bei lokaler Entwicklungsumgebung, Testausführung und GitHub.
- **Ergebnis:** JSON-Persistenz, lokale Bildablage, Datenordnerverwaltung und zugehörige JUnit-Tests. Jackson 2.21.8 eingebunden; PR #9 erfolgreich in `main` integriert.
- **Bewertung und Entscheidung:** Die KI-gestützte Umsetzung wurde nach dem Datenvertrag v1.0 übernommen. Die zunächst erfolgreichen Tests deckten jedoch nicht alle Ladefehler ab: Bei der späteren PL-05-Anbindung fand und korrigierte Niklas laut seinem Einzelnachweis zwei Probleme im Speicheradapter – die unzuverlässige Unterscheidung zwischen fehlenden und nicht lesbaren Dateien mit `Files.exists` sowie eine technische Null-Ausnahme bei JSON-Inhalt `null`. Diese Fälle zeigen eine Lücke der ursprünglichen Implementierung und Testabdeckung; grüne Tests allein waren kein ausreichender Nachweis für die vollständige Fehlerbehandlung. Die Korrekturen und zusätzlichen Regressionstests stammen aus Niklas’ Arbeit. Löschen und Recovery (D6) bleiben für eine separate Umsetzung offen.
- **Eigene Prüfung:** `.\mvnw.cmd verify` unter Windows erfolgreich ausgeführt. Alle drei GitHub-CI-Checks erfolgreich. Integration über Pull Request #9.
