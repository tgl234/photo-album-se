# KI-Nachweise: PL-01 – CI-Actions

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Aktualisierung der CI-Actions (Lennart, 10.11.2026)

- **Datum:** 10.11.2026
- **Person:** Lennart
- **Werkzeug:** Codex (OpenAI)
- **Aufgabe / Ziel:** CI-Actions aus #14 aktualisieren
- **Übernommen:** checkout v7.0.1, setup-java v6.2.0 und Prüfdokumentation
- **Verworfen / geändert:** Versionsangaben aus dem Plan erneut offiziell geprüft; keine Anwendungs-/Build-Abhängigkeiten geändert; lokale AGENTS aus dem Commit ausgeschlossen
- **Eigene Prüfung:** Workflow-Inhalt bis auf beide Versionen identisch; Mac/JDK 21: `clean verify`, 120 Tests bestanden; tatsächliche CI-Ergebnisse separat im PR, fremdes Review erforderlich

## Übernommene Einzelnachweise

### 10.11.2026 – CI-Actions (Lennart)

- **Auftrag / Prompt (gekürzt):** CI-Paket aus dem Arbeitsplan umsetzen; aktuelle offizielle Action-Releases und Kompatibilität prüfen. Java 21, Maven-Wrapper, drei Betriebssysteme und verpflichtende Checknamen erhalten. TESTING/AI_USAGE nachführen, fachlicher Branch, Commit/Push/PR als „Teil von #14“, Review bei Robin, CI verfolgen; kein Merge und keine parallelen Funktionsänderungen.
- **Übernommen / Entscheidung:** Zwei Versionsänderungen im Workflow nach Prüfung der offiziellen Release-Seiten, versionierten READMEs und `action.yml` (Node 24). Exakte Release-Tags statt beweglicher Major-Tags gewählt. Die neue Checkout-Absicherung betrifft andere Ereignistypen; unser Workflow bleibt bei `push`/`pull_request`. Keine zusätzlichen Action-Eingaben erforderlich.
- **Tatsächlich geprüft:** Unveränderter Workflow-Inhalt außerhalb der zwei Versionen, unveränderte lokale AGENTS, `git diff --check`; Maven/JDK-Version und sauberer Mac-Build mit 120 bestandenen Tests. Doppelte generierte Klassen im ersten Lauf durch Neuaufbau beseitigt, ohne Quellen anzupassen; Cache-Zugriff für `clean verify` nötig. Details und Grenzen in TESTING.md. Die GitHub-Läufe werden im PR belegt; dies ersetzt kein unabhängiges Review und keinen UI-Nachweis.
