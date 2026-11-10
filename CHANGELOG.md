# Changelog

Alle nennenswerten Änderungen an FrameVault. Format angelehnt an [Keep a Changelog](https://keepachangelog.com/de/1.1.0/), Versionen nach [Semantic Versioning](https://semver.org/lang/de/). Noch ist keine Version veröffentlicht; `v0.1.0` folgt, sobald „Album anlegen → Neustart → Album wieder anzeigen“ über die Oberfläche funktioniert.

## [Unveröffentlicht]

### Hinzugefügt

- Domänenmodell mit Albumnamen-Regeln (1–50 Codepoints, Vergleich ohne Groß-/Kleinschreibung, einmaliger „1“-Anhang), Fotos, Bestand mit Kapazitäts- und Duplikatprüfung sowie `AlbumService` zum Anzeigen, Erstellen und Umbenennen von Alben (PL-02, #8).
- JSON-Speicherung `framevault-data.json` mit Jackson 2.21.8, lokale Bildablage mit Hash-Prüfung und plattformspezifischer Datenordner (PL-03, #9).
- JavaFX-Navigation: Albumübersicht, Album öffnen, zurück zur Übersicht; zunächst mit Testdaten (#7), danach an `AlbumService` und den JSON-Speicher angebunden, mit Laden im Hintergrund und verständlichen Fehlermeldungen (PL-05, #11).
- Maven-Gerüst mit Wrapper, JavaFX 21, JUnit 5, JaCoCo und CI auf Windows, macOS und Linux (PL-01, #3).
- Dokumentation: Requirements v2.1/v2.2 (#2, #4), Umsetzungsplan (#6), Datenvertrag v1.0 (#8), KI-Nachweise in `AI_USAGE.md` (#8, #10, #11), Architektur mit Diagrammen sowie ADR-002 und ADR-003 (dieser PR).
- Bildablage unterscheidet beim Prüfen einer Kopie: vorhanden, fehlt, keine reguläre Datei, nicht lesbar (PL-03, #20).
- Albumformulare: „Neues Album …“ und „Umbenennen …“ in der Übersicht, Hinweis bei angepasstem Namen, Meldung im Dialog bei ungültigem Namen oder Speicherfehler (PL-02).

### Geändert

- Requirements v2.3 und Datenvertrag: Löschen mit Commitpunkt und vier Ergebniszuständen (D6) (#12).
- Frühere Requirements-Entwürfe nach `docs/archiv/` verschoben.

### Noch nicht enthalten

- Fotoimport (PL-04), Album- und Fotolöschung mit Wiederherstellung (D6), Bildvorschauen.
