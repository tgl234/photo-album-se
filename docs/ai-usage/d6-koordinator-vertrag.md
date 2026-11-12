# KI-Nachweise: D6 – Koordinatorvertrag und Fake

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

### Java-Vertrag des Änderungskoordinators (Tom, 10.11.2026)

- **Datum:** 10.11.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic)
- **Aufgabe / Ziel:** Java-Vertrag des Änderungskoordinators (D6) mit Fake und Tests
- **Übernommen:** Schnittstelle, Ergebnistypen, `InMemoryAenderungskoordinator`, Beschreibung im Datenvertrag
- **Verworfen / geändert:** **Verworfen:** Claudes erster Vorschlag, den Import in v1.0 ohne Koordinator mit zwei Bedingungen zuzulassen (nur bei sicherem Fehlschlag verwerfen, verwaiste Kopien als bekannte Einschränkung) – nach Lennarts Einwand (Prozessabbruch ohne Rollback-Code, scheiterndes Verwerfen, unklarer Commit) nicht übernommen. **Geändert:** Prüfung und Änderung über einen Planer unter derselben Sperre statt eines vorab berechneten Bestands, damit gleichzeitige Änderungen nicht auf veraltetem Stand beruhen.
- **Eigene Prüfung:** Kompiliert mit `-Werror`, Regel- und Fake-Tests ausgeführt; Review Lennart fand entweichenden `SpeicherFehler` im Fake (Commitpunkt) → Neuladen und Vergleich alt/neu ergänzt, fünf Regressionstests
