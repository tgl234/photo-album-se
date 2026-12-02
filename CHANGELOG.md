# Changelog

Alle nennenswerten Änderungen an FrameVault. Format angelehnt an [Keep a Changelog](https://keepachangelog.com/de/1.1.0/), Versionen nach [Semantic Versioning](https://semver.org/lang/de/). Jede Version ist als Git-Tag `vX.Y.Z` mit GitHub-Release veröffentlicht.

## [Unveröffentlicht]

### Hinzugefügt

- Album löschen (UC-04): „Löschen …“ in der Übersicht mit Bestätigung (Albumname, Fotoanzahl, Hinweis auf erhaltene Originale); entfernt Album, Fotos und Anwendungskopien über den Änderungskoordinator (PL-02).

### Behoben

- Hinweis- und Fehlerdialoge zeigen ihren Text vollständig. Unter Windows bei 200 % Skalierung wurde z. B. „Das Foto wurde nicht entfernt …“ nach „Bitte …“ abgeschnitten (#65, NFA-01).
- Unklarer Speicherzustand beim Erstellen, Umbenennen, vor dem Löschen eines Albums oder vor einem Import sperrt jetzt wie „Wiederherstellung erforderlich“ alle weiteren Änderungen im gemeinsamen Änderungskoordinator, auch wenn die Datei ohne Neustart wieder lesbar wird; vorher blieben Albumformular und Dienste bedienbar (Befund aus #59, PL-02).

### Dokumentation

- ADR-004: Entwurf der KI-Komponente `DescriptionSuggester` (Port, Adapter, Freigabe, Eval-Set-Entwurf) mit Priorität Won't; keine Umsetzung (UD-08, NFA-04).
- Architektur: Schichtenbild, Pakettabelle und Klassendiagramm um Änderungskoordinator und Import ergänzt; KI-Review des Klassendiagramms dokumentiert.

### Geändert

- `AlbumService` schreibt nur noch über den Änderungskoordinator (Erstellen, Umbenennen, Löschen) und liefert `AenderungsErgebnis`; `Main` erzeugt den `DateiAenderungskoordinator` und prüft beim Start ein offenes Journal.
- Bei „Bereinigung ausstehend“ oder „Wiederherstellung erforderlich“ sind Neues Album, Umbenennen und Löschen gesperrt; die Übersicht zeigt den Grund (D6).

## [0.1.0] – 2026-11-11

Erste lauffähige Zwischenversion: Alben anlegen, umbenennen, anzeigen und nach einem Neustart wieder laden (I-02, manuell geprüft am 10.11.2026, siehe TESTING.md).

### Hinzugefügt

- Domänenmodell mit Albumnamen-Regeln (1–50 Codepoints, Vergleich ohne Groß-/Kleinschreibung, einmaliger „1“-Anhang), Fotos, Bestand mit Kapazitäts- und Duplikatprüfung sowie `AlbumService` zum Anzeigen, Erstellen und Umbenennen von Alben (PL-02, #8).
- JSON-Speicherung `framevault-data.json` mit Jackson 2.21.8, lokale Bildablage mit Hash-Prüfung und plattformspezifischer Datenordner (PL-03, #9).
- JavaFX-Navigation: Albumübersicht, Album öffnen, zurück zur Übersicht; zunächst mit Testdaten (#7), danach an `AlbumService` und den JSON-Speicher angebunden, mit Laden im Hintergrund und verständlichen Fehlermeldungen (PL-05, #11).
- Maven-Gerüst mit Wrapper, JavaFX 21, JUnit 5, JaCoCo und CI auf Windows, macOS und Linux (PL-01, #3).
- Dokumentation: Requirements v2.1/v2.2 (#2, #4), Umsetzungsplan (#6), Datenvertrag v1.0 (#8), KI-Nachweise in `AI_USAGE.md` (#8, #10, #11), Architektur mit Diagrammen sowie ADR-002 und ADR-003 (#13).
- Bildablage unterscheidet beim Prüfen einer Kopie: vorhanden, fehlt, keine reguläre Datei, nicht lesbar (PL-03, #20); nur lesender `BildAnzeigeService` (#22).
- Albumformulare: „Neues Album …“ und „Umbenennen …“ in der Übersicht, Hinweis bei angepasstem Namen, Meldung im Dialog bei ungültigem Namen oder Speicherfehler (PL-02, #25).
- Java-Vertrag des Änderungskoordinators (D6) mit In-Memory-Fake; Dateiimplementierung folgt (#24).

### Geändert

- Requirements v2.3 und Datenvertrag: Löschen mit Commitpunkt und vier Ergebniszuständen (D6) (#12).
- Frühere Requirements-Entwürfe nach `docs/archiv/` verschoben.

### Bekannte Einschränkungen

- Noch nicht enthalten: Fotoimport (PL-04), Album- und Fotolöschung mit Journal und Wiederherstellung (D6), Bildvorschauen in der Galerie.
- Alben werden noch direkt über den `BestandSpeicher` gespeichert, nicht über den Änderungskoordinator.
- Manuell geprüft nur unter Windows; macOS über CI und lokalen Build.
