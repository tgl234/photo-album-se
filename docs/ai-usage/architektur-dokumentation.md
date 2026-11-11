# KI-Nachweise: Architektur und Projektdokumentation

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

Die unten erwähnten Nummern 7 und 8 bezeichnen die damalige zentrale Tabelle. Heute liegen Lennarts Bildanzeige-Nachweis in [pl-01-bildanzeige-service.md](pl-01-bildanzeige-service.md) und Toms Architektur-Nachweis in dieser Datei. Neue Verweise verwenden diese Pfade.

### Architektur, ADRs und README (Tom, 09.11.2026)

- **Datum:** 09.11.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic)
- **Aufgabe / Ziel:** Doku-PR: ARCHITECTURE mit Diagrammen, ADR-002/003, README (Team, Vorgehen), CHANGELOG, Archiv
- **Übernommen:** Diagramme und Texte nach Abgleich mit dem Code auf `main` und dem Datenvertrag
- **Verworfen / geändert:** **Korrigiert:** Die ADR-002-Vorlage begründete die Ablehnung von Gson mit „weniger Record-Unterstützung“ – sachlich falsch, Gson unterstützt Records; Begründung auf `Instant`-Unterstützung und strenge Einleseregeln umgestellt. Löschablauf im Sequenzdiagramm bewusst als „geplant“ markiert, da noch nicht implementiert.
- **Eigene Prüfung:** Mermaid-Diagramme lokal gerendert, Klassen und Methoden gegen den Quellcode geprüft, Review im Team

### Konfliktlösung für PR #13 (Niklas, 10.11.2026)

- **Datum:** 10.11.2026
- **Person:** Niklas
- **Werkzeug:** Codex (OpenAI)
- **Aufgabe / Ziel:** Konflikte von PR #13 mit aktuellem main lokal auflösen
- **Übernommen:** Beide AGENTS-Ergänzungen und beide KI-Nachweise erhalten; Toms Nachweis auf Nr. 8 umnummeriert
- **Verworfen / geändert:** Pauschale Übernahme nur einer Konfliktseite verworfen, weil dadurch Dokumentation oder aktueller Bildanzeige-Stand verloren gingen
- **Eigene Prüfung:** `verify` mit JDK 21.0.12.1: 120 Tests bestanden; Veröffentlichung und menschliches Review offen

## Übernommene Einzelnachweise

### 10.11.2026 – Lokale Konfliktlösung von PR #13 (Niklas)

- **Auftrag / Prompt v1 (gekürzt):** Prüfen, ob Codex den Konflikt von Toms PR #13 selbst beheben kann; vorhandene Arbeitsdateien bewahren. Die bisherige Vorgabe zu Commit/Push durch die PR-Autoren gilt bis zu einer neuen Freigabe weiter.
- **Erweiterter Auftrag / Prompt v2 (10.11.):** Nach gelösten Konflikten PR #13 veröffentlichen und bei erfüllten Voraussetzungen freigeben/mergen, das lokale Repository aktualisieren sowie PR #19 erneut prüfen. Damit sind Commit, Push und Merge für diese Konfliktlösung ausdrücklich beauftragt; vorhandene Arbeitsdateien bleiben erhalten.
- **Umsetzung:** Separater Worktree auf PR-Head `2b54eeb`, main `2f8fde9` ohne Commit eingearbeitet. AGENTS-Kopfhinweis mit den neuen Regeln und dem Bildanzeige-Stand kombiniert; in AI_USAGE beide Tabellenzeilen erhalten und eindeutig nummeriert. Die automatisch zusammengeführte Architektur bewahrt sowohl D6-Sperrregel als auch Bildanzeige-Abschnitt. Keine Codeänderung gegenüber main.
- **Bewertung / Entscheidung:** Keine vollständige Datei durch nur eine Konfliktseite ersetzt. Lennarts bestehende Nr. 7 bleibt stabil; Toms Doku-Nachweis erhält Nr. 8. Der Verweis in der PR-Beschreibung ist entsprechend anzupassen. KI-Unterstützung ersetzt keine erneute menschliche Reviewfreigabe des anschließend veröffentlichten Commits.
- **Tatsächlich geprüft:** `.\mvnw.cmd -version`, danach `.\mvnw.cmd verify` unter Oracle JDK 21.0.12.1 und Maven 3.9.11, Windows 11 amd64: 120 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen. Kein neuer Test und kein GUI-/Recovery-Test. Lokale Konfliktlösung vorbereitet; noch kein Commit/Push und keine GitHub-CI für diese Zusammenführung.
