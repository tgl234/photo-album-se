# Changelog

Alle nennenswerten Änderungen an FrameVault. Format angelehnt an [Keep a Changelog](https://keepachangelog.com/de/1.1.0/), Versionen nach [Semantic Versioning](https://semver.org/lang/de/). Jede Version ist als Git-Tag `vX.Y.Z` mit GitHub-Release veröffentlicht.

## [Unveröffentlicht]

### Behoben nach v1.1.0

- **Fototitel (#65):** Einzeiliges Titelfeld mit Speichern per Enter. Die Beschreibung bleibt mehrzeilig. Beim Abbrechen bleibt ein vorhandener mehrzeiliger Titel gespeichert.

## [1.1.0] – 2026-12-07

Change Request CR-1: Ein Foto kann in mehreren Alben liegen, Entfernen und Album löschen lassen Fotos als „nicht zugeordnet“ bestehen, nicht zugeordnete Fotos lassen sich endgültig löschen, Fotos bekommen Tags und Alben lassen sich nach Tag filtern. Bestehende v1.0-Daten werden ohne Umwandlung gelesen und beim ersten Speichern in Formatversion 2 geschrieben.

### Vor dem Update – bitte lesen

- **Datenordner sichern, bevor v1.1.0 zum ersten Mal startet:** FrameVault schließen und den Datenordner kopieren – Windows `%LOCALAPPDATA%\FrameVault`, macOS `~/Library/Application Support/FrameVault`, Linux `~/.local/share/FrameVault`.
- v1.1.0 liest v1.0-Daten (Formatversion 1) unverändert ein. **Beim ersten Speichern wird Formatversion 2 geschrieben; v1.0.0 kann diese Daten danach nicht mehr öffnen.** Zurück zu v1.0.0 geht nur mit der Sicherung: den aktiven Datenordner umbenennen, die vollständige Sicherung an seine Stelle kopieren, dann v1.0.0 starten. Die Sicherung nicht über den aktiven Ordner kopieren (siehe [Risikoanalyse §7.4](RISK_ANALYSIS.md)).
- Mehrfach vorhandene Alteinträge mit gleichem Bildinhalt werden nicht automatisch zusammengeführt.

### Hinzugefügt

- **Speicherformat 2** mit `albumIds` und `tags` je Foto; liest Formatversion 1 ohne Umschreiben, schreibt erst beim ersten Commit Version 2, Journal und Recovery decken den Übergang ab (Robin, #71, ADR-005).
- **CR-1.1 Mehrfachzuordnung (UC-13):** `ImportService.zuAlbumHinzufuegen` ordnet ein verwaltetes Foto ohne Datei und ohne neue Kopie einem weiteren Album zu; Ablehnung bei vollem Zielalbum oder gleichem Inhalt dort (AK-CR-1.5/1.6).
- **Import bereits verwalteter Inhalte:** legt nur eine weitere Zuordnung an statt einer zweiten Kopie (AK-CR-1.1). Bei mehreren v1.0-Einträgen gleichen Inhalts wird der mit der kleinsten Importposition gewählt (#68); `ImportErgebnis.Erfolg.neueKopie()` zeigt den Unterschied. Vorher wird die vorhandene Kopie geprüft (vorhanden, lesbar, gleicher SHA-256). Ist sie unbrauchbar, wird der Import mit `VERWALTETE_KOPIE_UNBRAUCHBAR` abgelehnt und das Zielalbum bleibt unverändert (Review #72).
- **CR-1.2 Endgültig löschen (UC-12):** `ImportService.loescheEndgueltig` löscht ein nicht zugeordnetes Foto samt Kopie über den Koordinator; zugeordnete Fotos werden mit `FOTO_NOCH_ZUGEORDNET` abgelehnt.
- `AlbumService.nichtZugeordnete()` und `Bestand.nichtZugeordnet()` für die Ansicht „Nicht zugeordnete Fotos“.
- **CR-1.3/1.4 Tags und Filter:** bis zu 5 Tags je Foto mit 1–20 Zeichen, Vergleich ohne Groß-/Kleinschreibung (auch ß/SS/ẞ); `ImportService.tagHinzufuegen/tagEntfernen`, `AlbumService.fotosVon(album, TagFilter)` und `tagsIn(album)` (Joseph, #70).
- **Oberfläche (Niklas, #74):** „Zu anderem Album hinzufügen …“, Ansicht „Nicht zugeordnete Fotos“ mit „Endgültig löschen …“, Tag-Bearbeitung, Tagfilter mit Trefferzahl und Zurücksetzen. Ein per Import wieder zugeordnetes Foto verschwindet sofort aus der offenen Ansicht „Nicht zugeordnete Fotos“ samt Löschaktion (Review #74).

### Geändert

- **GR-16 statt GR-15:** „Aus Album entfernen“ und „Album löschen“ entfernen nur Zuordnungen; keine Bildkopie wird mehr gelöscht. Warn- und Erfolgstexte in der Oberfläche entsprechend angepasst.
- Der Übergangsaccessor `Photo.albumId()` aus #71 ist entfernt; alle Aufrufer verwenden `albumIds()`.
- Koordinator: Test-Hook `vorCommit()` direkt vor dem Commitpunkt, damit auch reine Zuordnungsvorgänge im Wiederanlauf-Test unterbrochen werden können. Die 23 Recovery-Fälle aus #59 sind den neuen Abläufen zugeordnet (jetzt 27).

### Tests und Nachweise

- Impact Analysis vor der Umsetzung mit Rückblick ([CHANGE_REQUEST](CHANGE_REQUEST.md), #68); KI-Eval-Set für ADR-004 ([eval/describe-photo](eval/describe-photo/cases.md), #69).
- **Windows-Abnahme** am 06.12.2026 auf `0841121` ([Protokoll](docs/pruefprotokolle/V1.1_Windows_Abnahme_2026-12-06.md)): v1.0-Daten gelesen (Lesen allein bytegleich, erste Änderung schreibt Format 2), Zuordnen, Entfernen, endgültiges Löschen, Album löschen, Tags und Filter von Hand bestanden; D6-Speicherfehler bei laufender App ohne Änderung der Daten; Originale unverändert.
- `mvnw -B verify` auf Windows: **621 Tests, 0 Fehler, 41 begründet übersprungen**. JavaFX-Fenstertests (Opt-in) bei 200 %: **56 Tests, 0 Fehler, 2 übersprungen**.
- NFA-05 Windows: **8/10** (Median 1,80 s), siehe Bekannte Einschränkungen.
- **macOS-Abnahme** am 06.12.2026 auf demselben Commit ([Protokoll](docs/pruefprotokolle/V1.1_macOS_Abnahme_2026-12-06.md), #77): CR-1, v1.0-Datenübernahme und D6-Wiederanlauf bestanden; `verify` 582 bestanden, 39 übersprungen, 0 Fehler; NFA-05 **10/10** (Median 448 ms). Im JavaFX-Opt-in scheitert der native Tooltip-Test (635 bestanden, 1 Fehlschlag), siehe Bekannte Einschränkungen.

### Bekannte Einschränkungen

- **NFA-05 auf Windows nicht erfüllt:** Auf dem Windows-Referenzgerät waren in der gültigen Serie 8 von 10 Läufen unter 2 s (verlangt: 9 von 10), Median 1,80 s, langsamster Lauf 2,30 s. In v1.0.0 waren es 9 von 10. Die Ursache ist nicht untersucht ([Risikoanalyse R-02](RISK_ANALYSIS.md)).
- Enter im Titel- und Beschreibungsdialog fügt einen Zeilenumbruch ein und speichert nicht. Wird danach über „Speichern“ gespeichert, bleibt der Titel mehrzeilig (#65).
- Auf macOS scheitert im JavaFX-Opt-in der native Tooltip-Test beim Austritt zum Scrollbalken. Derselbe Ereignisweg war schon bei v1.0.0 offen; die CR-1-Abläufe sind davon nicht betroffen ([Risikoanalyse QG-2](RISK_ANALYSIS.md)).
- Keine KI-Funktion in der App (UD-08, ADR-004); Start über `mvnw javafx:run`, kein Installer; Linux nur über CI geprüft.

## [1.0.0] – 2026-12-02

Pflichtfunktionalität vollständig: Alben anlegen, anzeigen, umbenennen und löschen, Fotos importieren, anzeigen, betiteln, beschreiben und aus dem Album entfernen. Alle Änderungen laufen über einen Änderungskoordinator mit Journal und Wiederherstellung (D6). Abgenommen auf macOS (#63) und Windows (#64), NFA-05 auf beiden Plattformen erfüllt.

### Hinzugefügt

- **Fotoimport (UC-05):** Mehrfachauswahl von JPEG/PNG bis 20 MiB je Datei. Duplikate (SHA-256) und Bilder über 1.000 Fotos je Album werden mit Grund abgelehnt, ungültige Dateien ebenso. Ein Importbericht zeigt je Datei das Ergebnis, Originale bleiben unverändert (PL-04 #19, #30, #37, #39; PL-05 #38).
- **Galerie und Einzelansicht (UC-02, UC-06):** Kachelgalerie mit Vorschauen im Hintergrund, Platzhalter für fehlende oder defekte Kopien, Einzelansicht mit Blättern (PL-05 #26, #33, #36; Main-Anbindung #31).
- **Titel und Beschreibung (UC-08, UC-09):** in der Einzelansicht bearbeiten, Titel bis 50 und Beschreibung bis 250 Zeichen (PL-05 #55).
- **Foto aus Album entfernen (UC-07):** nach Warnung werden Zuordnung, FrameVault-Kopie und Metadaten gelöscht, das Original bleibt (PL-04 #57, PL-05 #62).
- **Album löschen (UC-04):** Bestätigung mit Name, Fotoanzahl und Hinweis auf erhaltene Originale; entfernt Album, Fotos und Anwendungskopien (PL-02 #35).
- **Änderungskoordinator mit Datei-Journal (D6):** Sperrdatei, Journal `framevault-aenderung.json` und Recovery-Kopien; Rollback vor dem Commitpunkt, ausstehende Bereinigung und „Wiederherstellung erforderlich“ werden beim Start erkannt (PL-03 #34; Vertrag #24).
- Neu gestaltete Oberfläche mit einheitlichen Dialogen (PL-05 #56).

### Geändert

- `AlbumService` schreibt nur noch über den Änderungskoordinator (Erstellen, Umbenennen, Löschen) und liefert `AenderungsErgebnis`. `Main` erzeugt den `DateiAenderungskoordinator` und prüft beim Start ein offenes Journal.
- Bei „Bereinigung ausstehend“ oder „Wiederherstellung erforderlich“ sind alle schreibenden Aktionen gesperrt; die Übersicht zeigt den Grund (D6).
- Bestandsintegrität in benannte Prüfschritte zerlegt, ohne Verhaltensänderung (Refactoring #61).

### Behoben

- Ein unklarer Speicherzustand beim Erstellen, Umbenennen, vor dem Löschen eines Albums oder vor einem Import sperrt jetzt alle weiteren Änderungen im gemeinsamen Koordinator, auch wenn die Datei ohne Neustart wieder lesbar wird (#60).
- Hinweis- und Fehlerdialoge zeigen ihren Text vollständig. Unter Windows bei 200 % Skalierung wurde z. B. „Das Foto wurde nicht entfernt …“ nach „Bitte …“ abgeschnitten (#65, #66, NFA-01).
- NFA-Messläufe von Betriebsdateien isoliert (#40).

### Tests und Nachweise

- 476 automatisierte Tests, davon 35 per Opt-in (JavaFX-Fenster, NFA-05-Werkzeug); der Dialogtest aus #66 lief unter Windows bei 200 % grün. Integrationstests mit echtem Dateisystem für Import, Löschen, Foto entfernen und 23 Fehler- und Wiederanlaufpfade (#37, #59).
- Blackbox-Ableitung (Äquivalenzklassen, Grenzwerte, Entscheidungstabelle) und Security-Tests für den Import (#58); COV-06-Regressionstests (#50).
- JaCoCo je Schicht bewertet (#44).
- NFA-05 (erste 30 Vorschauen eines 1.000er-Albums in ≤ 2 s): macOS 10/10, Windows 9/10 ([macOS](docs/pruefprotokolle/V1.0_macOS_Abnahme_2026-11-29.md), [Windows](docs/pruefprotokolle/V1.0_Windows_Abnahme_2026-12-01.md)).

### Dokumentation

- Block 2: User-Story-Backlog (#43), evolutionärer UI-Prototyp (#45).
- Architektur: Schichtenbild, Pakettabelle und Klassendiagramm um Änderungskoordinator und Import ergänzt (#41).
- Block 3: CRC-Karten und Klassendiagramm (#46), Sequenzdiagramm „Foto hinzufügen“ mit Duplikat-Fehlerpfad (#49), ADR-004 KI-Komponente mit Priorität Won't und KI-Review des Klassendiagramms (#41).
- KI-Nachweise je Arbeitspaket unter `docs/ai-usage/` (#28); [Risikoanalyse](RISK_ANALYSIS.md) zur Release-Entscheidung.

### Vor dem Update

- **Datenordner sichern:** FrameVault schließen und den Datenordner kopieren, bevor eine neue Version zum ersten Mal startet – Windows `%LOCALAPPDATA%\FrameVault`, macOS `~/Library/Application Support/FrameVault`, Linux `~/.local/share/FrameVault`. Mit dieser Kopie lässt sich ein Update zurücknehmen (siehe [Risikoanalyse §4](RISK_ANALYSIS.md#4-rollout-migration-und-rollback)). Originaldateien verändert FrameVault nicht.
- v1.0.0 liest Datenordner von v0.1.0 ohne Umwandlung (Formatversion 1).

### Bekannte Einschränkungen

- Enter im Titel- und Beschreibungsdialog fügt einen Zeilenumbruch ein und speichert nicht; gespeichert wird über „Speichern“ (#65).
- NFA-05 ist auf dem Windows-Referenzlaptop mit geringer Reserve erfüllt: 9/10 Läufe ≤ 2 s, langsamster Lauf 2.040 ms; eine frühere gültige Serie erreichte nur 7/10. Auf schwächerer Hardware oder im Energiesparmodus kann das Öffnen großer Alben länger dauern. macOS: 10/10.
- Ein Foto gehört genau einem Album; Mehrfachzuordnung, Tags und Filter folgen mit CR-1 in v1.1.0.
- Keine KI-Funktion in der App (UD-08, ADR-004).
- Start über `mvnw javafx:run`; kein Installer.
- Manuell abgenommen auf je einem Windows- und macOS-Gerät; Linux nur über CI.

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
