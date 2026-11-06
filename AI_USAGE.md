# AI_USAGE – Einsatz von KI im Projekt FrameVault

Pro Fall: Werkzeug, Ziel, was übernommen und was verworfen wurde, wie wir geprüft haben. Prompts und Ergebnisse werden nicht blind übernommen; jede Änderung läuft über PR, Review und CI.

| # | Datum | Werkzeug | Ziel | Übernommen | Verworfen / geändert | Eigene Prüfung |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | 21.10.2026 | Claude (Anthropic) | Maven-Gerüst für den Build-Check (Block 4) | `pom.xml`, Wrapper, CI-Datei, Paketstruktur, `AlbumName` mit Tests | JaCoCo 0.8.12 aus der Vorlage → 0.8.14, weil 0.8.12 das lokale JDK 25 nicht instrumentieren konnte (in der Übung selbst festgestellt) | `mvnw verify` aus frischem Clone, CI auf drei Systemen |
| 2 | 05.11.2026 | Claude (Anthropic) | Entwurf Datenvertrag v1.0 | JSON-Format, IDs, Bildpfade aus Foto-ID, Ports | **Verworfen:** Löschablauf „erst JSON-Eintrag entfernen, dann Bild löschen“ – verletzt AK-08.5 (bei fehlgeschlagener Löschung wäre der Eintrag schon weg). Im Teamreview erkannt (Robin, Lennart), ersetzt durch Lennarts Journal-Ablauf (D6). Außerdem `%APPDATA%` → `%LOCALAPPDATA%` und Jackson 2.18.2 → BOM 2.21.8 (Lennart). | Abstimmung mit allen fünf, Freigabetabelle D1–D6 |
| 3 | 06.11.2026 | Claude (Anthropic) | PL-02: Domänentypen, `TextRegeln`, `Bestand`, `AlbumService` mit Tests | Klassen und JUnit-Tests nach Datenvertrag | Testfall mit fester Reihenfolge bei gleichem Erstellzeitpunkt korrigiert (Reihenfolge hängt dann laut D4 von der ID ab) | Tests lokal ausgeführt, Review durch Joseph |
