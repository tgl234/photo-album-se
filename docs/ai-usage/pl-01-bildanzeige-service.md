# KI-Nachweise: PL-01 – Bildanzeige-Service

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Nur lesender Bildanzeige-Dienst (Lennart, 09.11.2026)

- **Datum:** 09.11.2026
- **Person:** Lennart
- **Werkzeug:** Codex (OpenAI)
- **Aufgabe / Ziel:** Nur lesender Bildanzeige-Dienst nach Teamvertrag
- **Übernommen:** `BildAnzeige`, `BildAnzeigeService`, Fehlerart und Tests
- **Verworfen / geändert:** Keine zweite Dateiprüfung; Main-/UI-Anbindung bis zum vorhandenen Übergabepunkt zurückgestellt
- **Eigene Prüfung:** Mac/JDK 21: 120 Tests grün, davon 20 neu; manueller UI-Nachweis und fremdes Review offen

## Übernommene Einzelnachweise

### 09.11.2026 – Bildanzeige-Paket (Lennart)

- **Auftrag / Prompt v1 (gekürzt):** AGENTS/Requirements vollständig lesen, aktuellen Git-/Vertragsstand prüfen. BildAnzeige mit nicht erlaubten Nullwerten und Pfad genau bei VORHANDEN; nur lesenden BildAnzeigeService mit `bildFuer(PhotoId)`/`bilderVon(AlbumId)` implementieren. Bestand für die Liste einmal laden, bestehende Bildstatusprüfung wiederverwenden, unbekannte IDs fachlich ablehnen. Alle vier Zustände, keine Speicherung und Originalschutz mit Fakes und echter JSON-/Datei-Integration testen. Main nur bei vorhandenem UI-Übergabepunkt anbinden; keine parallele Galerie. Eigener Branch, `verify`, Dokumentation und PR; kein Merge.
- **Werkzeug / Ergebnis:** Codex (OpenAI); zwei Anwendungstypen, ergänzte `FOTO_NICHT_GEFUNDEN`-Fehlerart, drei Testklassen und unmittelbar betroffene Dokumentation. Bestehendes Issue #14 deckt den Platzhalterweg ab; kein zusätzliches Issue angelegt.
- **Abgleich / Entscheidung:** Die API folgt der ausdrücklichen Teamabstimmung. Josephs gemeldete lokale Fehlerart war auf dem abgerufenen main und in seinem offenen BildAnalyse-PR noch nicht vorhanden; hier einmalig ergänzt, später wiederzuverwenden. Keine eigene Datei-/Dekodierprüfung eingebaut. Eine ungenutzte Main-Verdrahtung wurde nicht aufgenommen: `FrameVaultApp` akzeptiert bisher nur AlbumService/Executor. Dienst und Tests sind fertig, UI-Übergabe und echte Anbindung bleiben explizit offen (docs/BILDANZEIGE.md).
- **Tatsächlich geprüft:** Mac/JDK 21.0.8, Maven 3.9.11, `./mvnw -o verify`: 120 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen; 20 neue Testausführungen einschließlich echter JSON-/PNG-Neuladung. Diff- und eigener Codeabgleich mit Vertrag/AK; keine unabhängige menschliche Prüfung dadurch ersetzt. Kein GUI-Test und keine globale Java-Änderung. Details in TESTING.md.
