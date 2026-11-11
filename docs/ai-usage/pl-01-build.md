# KI-Nachweise: PL-01 – Build-Gerüst

Übernommen aus `AI_USAGE.md` auf main `2845304`. Die folgenden Angaben
beschreiben den jeweils datierten Prüfstand; offene Punkte und damalige
Freigaben sind keine Aussage über den heutigen Stand. Bei der Umstellung
wurden keine damaligen Tests oder Reviews erneut ausgeführt.

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Übernommene Kurzangaben

Die Ablage unter PL-01 folgt dem Thema Build-Gerüst. Der ursprüngliche Nachweis nennt Block 4, aber keine ausdrückliche Arbeitspaket-ID.

### Maven-Gerüst und Buildprüfung (Tom, 21.10.2026)

- **Datum:** 21.10.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic)
- **Aufgabe / Ziel:** Maven-Gerüst für den Build-Check (Block 4)
- **Übernommen:** `pom.xml`, Wrapper, CI-Datei, Paketstruktur, `AlbumName` mit Tests
- **Verworfen / geändert:** JaCoCo 0.8.12 aus der Vorlage → 0.8.14, weil 0.8.12 das lokale JDK 25 nicht instrumentieren konnte (in der Übung selbst festgestellt)
- **Eigene Prüfung:** `mvnw verify` aus frischem Clone, CI auf drei Systemen
