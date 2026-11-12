# KI-Nachweise: Datenvertrag

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Entwurf des Datenvertrags (Tom, 05.11.2026)

- **Datum:** 05.11.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic)
- **Aufgabe / Ziel:** Entwurf Datenvertrag v1.0
- **Übernommen:** JSON-Format, IDs, Bildpfade aus Foto-ID, Ports
- **Verworfen / geändert:** **Verworfen:** Löschablauf „erst JSON-Eintrag entfernen, dann Bild löschen“ – verletzt AK-08.5 (bei fehlgeschlagener Löschung wäre der Eintrag schon weg). Im Teamreview erkannt (Robin, Lennart), ersetzt durch Lennarts Journal-Ablauf (D6). Außerdem `%APPDATA%` → `%LOCALAPPDATA%` und Jackson 2.18.2 → BOM 2.21.8 (Lennart).
- **Eigene Prüfung:** Abstimmung mit allen fünf, Freigabetabelle D1–D6
