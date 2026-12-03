# FrameVault – Datenvertrag v1.0 / v1.1

Stand: 05.11.2026, ergänzt 09.11.2026 (D6/O-D6 nach Lennarts AK-Abgleich) · Überarbeiteter Entwurf von PL-02/PL-03 · **eingearbeitet: Rückmeldungen Joseph (A–M), Lennart (D3, D5, D6) und Niklas (D3, D4, 06.11.2026)**

Grundlage: REQUIREMENTS.md v2.3, bisheriger Datenvertragsentwurf und angepasster Umsetzungsplan.

**Status: Nicht freigegeben.** Dieses Dokument sammelt Vorschläge und prüfbare offene Entscheidungen. Es behauptet weder Zustimmung noch vorhandene Implementierung. Bestehende Requirements bleiben verbindlich; abweichende Wünsche benötigen eine ausdrücklich dokumentierte Änderung.

## 1. Ziel und unveränderte Vorgaben

Tom und Robin verantworten gemeinsam Datenmodell, Albumverwaltung, JSON-Persistenz und lokale Bildablage. Joseph verantwortet primär Fotoimport und Fotometadatenlogik, Niklas die Oberfläche; Lennart unterstützt Build, Integration und Recovery. Reviews gemeinsamer Duo-Änderungen erfolgen durch ein nicht beteiligtes Teammitglied.

Für v1.0 gilt:

- Jedes Foto gehört genau einem Album. Derselbe Inhalt in verschiedenen Alben erzeugt getrennte Anwendungskopien.
- Externe Originaldateien bleiben unverändert.
- Formatversion, stabile IDs, relativer Bildpfad, SHA-256 und stabile Importreihenfolge werden gespeichert.
- Albumname: bereinigt 1–50 Unicode-Codepoints; Eindeutigkeit ohne Groß-/Kleinschreibung; bei Kollision genau einmal „1“ anhängen. Der eigene unveränderte Name kollidiert beim Umbenennen nicht.
- JPEG/PNG, höchstens 20.971.520 Byte, höchstens 1.000 Fotos je Album, keine Inhaltsduplikate im selben Album.
- Titel und Beschreibung sind optional, bereinigt höchstens 50 beziehungsweise 250 Codepoints.
- Fehlgeschlagene Einzeländerungen dürfen nach erneutem Laden keine übernommenen Teiländerungen hinterlassen. Löschungen, die vor dem Commitpunkt fehlschlagen, müssen den vorherigen Zustand erhalten oder wiederherstellen; scheitert nach dem Commit ausschließlich die Bereinigung, bleibt der übernommene Bestand erhalten (O-D6).
- Fehlende Bildkopien ergeben Platzhalter; ihre Metadateneinträge werden nicht automatisch entfernt.
- Erst v1.0, danach CR-1/v1.1. Automatische Zusammenführung alter Kopien ist optional; Einlesen von v1.0-Daten in v1.1 bleibt Pflicht.

## 2. Speicherstruktur – Vorschlag

Eine JSON-Datei enthält den gesamten fachlichen Bestand. Bildinhalte liegen separat als verwaltete Kopien vor. Keine Datenbank und kein zusätzliches Transaktionsframework sind vorgesehen.

| Umgebung | Vorgeschlagener Datenordner |
| --- | --- |
| Windows | `%LOCALAPPDATA%\FrameVault` (Lennart D5: Bildbestände gehören in den lokalen, nicht in den servergespiegelten Anwendungsdatenordner) |
| macOS | `~/Library/Application Support/FrameVault` |
| Linux | `~/.local/share/FrameVault` |
| Tests | Injizierter temporärer Ordner; alternativ Systemeigenschaft `framevault.home` |

Vorgeschlagene Bestandteile: `framevault-data.json`, letzter wiederherstellbarer Stand und `images/`. Temporäre Ablage, Sicherungen und ihre Namen werden erst mit Entscheidung D6 festgelegt.

Bilddateinamen bestehen aus Foto-ID und Endung. Das verhindert Kollisionen zwischen getrennten v1.0-Kopien desselben Inhalts. Gespeicherte Pfade sind relativ und verwenden `/`.

Die aktive JSON-Datei beschreibt den bestätigten fachlichen Bestand. **Sie ersetzt kein Recovery-Konzept für Bilddateien.** Dateien ohne aktive Referenz sind nicht automatisch löschbar: Sie können zu einer laufenden Änderung oder einer benötigten Sicherung gehören.

## 3. JSON-Format v1 – Vorschlag

Das Beispiel beschreibt ein Album mit einem Foto. Der Hash ist ein syntaktischer Beispielwert, kein Nachweis einer echten Bilddatei.

```json
{
  "formatVersion": 1,
  "nextImportPosition": 2,
  "albums": [
    {
      "id": "0f8b6c2e-6c1d-4a63-9a0e-3b4f2d7e9a11",
      "name": "Urlaub",
      "createdAt": "2026-11-05T09:15:00Z"
    }
  ],
  "photos": [
    {
      "id": "7c1e4b52-2f7a-4d0e-8a43-5e1b9d0c6f20",
      "albumId": "0f8b6c2e-6c1d-4a63-9a0e-3b4f2d7e9a11",
      "imageFile": "images/7c1e4b52-2f7a-4d0e-8a43-5e1b9d0c6f20.jpg",
      "format": "JPEG",
      "sha256": "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef",
      "sizeBytes": 2483112,
      "originalFileName": "IMG_2041.jpg",
      "title": "Strand",
      "description": null,
      "importPosition": 1,
      "importedAt": "2026-11-05T09:16:42Z"
    }
  ]
}
```

### Feldregeln zur Bestätigung durch Joseph, Tom und Robin

- IDs: UUID als Text, stabil und nicht wiederverwendet; jede Fotozuordnung verweist auf ein vorhandenes Album.
- `nextImportPosition`: nächste freie globale Importposition, größer als alle vergebenen Positionen; bei Löschung nicht zurücksetzen. Zuweisung und Fortschreibung gehören zur selben Änderung wie der Import.
- `imageFile`: ausschließlich kontrollierter relativer Pfad unter `images/`; keine absoluten Pfade und kein `..`. Auch die tatsächliche Dateiauflösung muss innerhalb des erlaubten Bereichs bleiben. **(Joseph A)** Die Endung kommt aus `format`, nie aus `originalFileName`: Eine PNG-Datei namens `IMG_1.jpg` wird als `images/<id>.png` gespeichert.
- `format`: JPEG oder PNG nach verarbeitetem Bildinhalt; `sha256`: 64 kleine Hex-Zeichen über den vollständigen Inhalt.
- `sizeBytes`: positive tatsächliche Dateigröße, höchstens 20.971.520 Byte.
- `originalFileName`: nur Anzeigename, niemals Grundlage des Zielpfads.
- `title` und `description`: bereinigter Text innerhalb der Grenzen oder `null` für leer. **(Joseph B)** Leer wird immer als `null` gespeichert, nie als `""`. Beim Laden läuft der Wert durch dieselben Wertobjekte wie bei der Eingabe.
- Zeitpunkte: ISO-8601 UTC. Für `importedAt` gilt dieselbe Darstellung wie für `createdAt`.
- Eindeutige Importpositionen; die Speicheranbindung prüft zusätzlich strukturelle Integrität, IDs und Referenzen beim Laden. **(Joseph C)** Nur erfolgreiche Importe erhalten eine `importPosition`; abgelehnte Dateien verbrauchen keine. Lücken sind erlaubt (entstehen ohnehin durch Löschen); es zählt nur die Reihenfolge, beim Laden wird keine Lückenlosigkeit geprüft.
- Fehlende/beschädigte Felder und unbekannte Formatversionen dürfen nicht stillschweigend zu einem leeren, anschließend überschriebenen Bestand werden.

**Anzeige (Niklas, bestätigt 06.11.):** Alben nach Erstellzeitpunkt mit stabilem ID-Tie-Breaker, Fotos nach Importposition.

Es werden keine zusätzlichen EXIF-/GPS-Felder ins JSON übernommen. **Die unveränderten Bildkopien können weiterhin eingebettete EXIF-Daten enthalten.** Es wird keine Metadatenbereinigung der Bilder zugesagt.

## 4. Gemeinsame Typen, Schnittstellen und Verantwortlichkeiten

### Vorgeschlagene Typen

| Bereich | Vorschlag | Abstimmung |
| --- | --- | --- |
| Domäne | Vorhandenes `AlbumName` weiterverwenden; `AlbumId`, `PhotoId`, `Album`, `Photo`, unveränderlicher `Bestand` ergänzen | Tom + Robin, Joseph |
| Fototexte | `FotoTitel`, `FotoBeschreibung` als Wertobjekte. **(Joseph D)** Nie leer: `FotoTitel.aus(eingabe)` liefert `Optional.empty()` bei leerer Eingabe oder nur Leerraum, über 50 Codepoints einen Fehler; `FotoBeschreibung` genauso mit 250. Im JSON: `null`. | **Joseph (bestätigt 05.11.)** |
| Textregeln | **(Joseph E/F)** Eine gemeinsame Domänenklasse `TextRegeln`: Rand-Leerraum entfernen und Codepoints zählen, genutzt von `AlbumName`, `FotoTitel`, `FotoBeschreibung` und später Tags. Als Leerraum gilt jedes Zeichen mit `Character.isWhitespace` **oder** `Character.isSpaceChar`, also auch das geschützte Leerzeichen U+00A0 (`String.strip()` entfernt es nicht). | Tom baut `TextRegeln` und stellt `AlbumName` darauf um; Review Joseph |
| Speicherbezogene Werte | `Sha256`, `Bildformat`, `BildPfad` | Tom + Robin mit Joseph |
| Anwendung | `AlbumService`, `ImportService`, Speicherports und fachliche Ergebnisse | Tom + Robin, Joseph, Niklas |
| Infrastruktur | JSON- und Dateisystemimplementierung der vereinbarten Ports | Tom + Robin, Lennart |

Domäne ohne JavaFX, JSON oder Dateisystemzugriffe. Anwendung koordiniert Abläufe; Infrastruktur implementiert die Ports. Domäne darf nicht von Fehlerklassen aus der Anwendungsschicht abhängig werden.

**Regeln einmal implementieren (Joseph G–I, übernommen):**

- **G – Ort der Prüfung:** Kapazität und Duplikate prüft der **`Bestand`**, nicht das `Album`: `Set<HinzufuegenFehler> pruefeHinzufuegen(AlbumId, Sha256)` liefert **alle** Verstöße (`ALBUM_VOLL`, `DUPLIKAT_IM_ALBUM`), damit die Meldung beide Gründe nennt (AK-02.4). Der Bestand kennt alle Fotos eines Albums – in v1.0 wie in v1.1 mit Mehrfachzuordnung –, die Regel muss bei CR-1 also nicht umziehen. Die Abweichung von der Vorlesungsfolie („Album prüft“) wird im ADR begründet.
- **H – einmal implementiert, zweimal aufgerufen:** Der `ImportService` prüft vor dem Kopieren, `Bestand.mitFoto(...)` beim Hinzufügen noch einmal mit derselben Methode. Beim Mehrfachimport wird jede Datei gegen den aktuellen Bestand geprüft; dieselbe Datei zweimal ausgewählt wird als Duplikat erkannt.
- **I – Grenzwerte in der Domäne:** 20.971.520 Byte und {JPEG, PNG} samt Prüfung liegen in der Domäne, ohne Dateizugriff testbar (NFA-03). Datei lesen, dekodieren und hashen gehört in die Infrastruktur; den Ablauf steuert der `ImportService`.

Die Bildablage verifiziert zusätzlich die übernommene Kopie. Keine voneinander abweichenden Regelimplementierungen in UI, Import und Speicheradapter.

### Benötigte Operationen – noch keine endgültigen Java-Signaturen

| Vertrag | Benötigtes Verhalten | Rückmeldung von |
| --- | --- | --- |
| `BestandSpeicher` | Validierten Bestand laden und eine konsistente Änderung speichern; erstmaligen leeren Start von beschädigten oder unterbrochenen Beständen unterscheiden | Joseph, Lennart |
| `BildAnalyse` **(Joseph J, neu)** | `analysiere(Path original)` liefert Größe, Format und SHA-256 und liest nur. Die Größe kommt zuerst aus den Dateiattributen, damit zu große Dateien gar nicht erst gelesen werden. Getrennt vom Ablegen der Kopie. | Joseph |
| `BildAblage` | Original nur lesen, Kopie übernehmen und Hash prüfen (bleibt, weil sich das Original zwischen Analyse und Kopie ändern kann – Joseph K); Existenz und sicheren Anzeigezugriff liefern | Joseph, Niklas |
| Änderungskoordinator **(Lennart D3)** | Ein gemeinsamer Koordinator führt zusammengehörige JSON- und Bildänderungen einschließlich Recovery aus. `BestandSpeicher` und `BildAblage` melden **nicht unabhängig voneinander Erfolg**; nur der Koordinator liefert das Ergebnis. Für die Oberfläche unterscheidbar (09.11., Lennart): **übernommen – abgeschlossen** (Änderung und notwendige Bereinigung fertig), **übernommen – Bereinigung ausstehend** (Commit eindeutig erfolgreich, ausschließlich temporäre Recovery-Dateien vorhanden), **nicht übernommen** (alter Zustand nachweislich vollständig erhalten oder wiederhergestellt), **Wiederherstellung erforderlich** (Zustand unklar oder Rollback nicht abgeschlossen; weitere Änderungen gesperrt). „Nicht übernommen“ und „Wiederherstellung erforderlich“ werden nicht zusammengelegt. Ein isoliertes `loeschen(pfad)` ist kein hinreichender Gesamtvertrag. | Lennart, Joseph, Niklas |
| `AlbumService` | Erstellen, Auflisten, Umbenennen und bestätigtes Löschen | Niklas |
| `ImportService` | Geordnete Einzelimporte, eindeutiges Ergebnis je Datei; gültige frühere Importe bleiben bei späterem Fehler bestehen. **(Joseph L, Stand 12.11.)** `ImportBericht importiere(AlbumId, List<Path>)` mit `ergebnisse` in Auswahlreihenfolge und `Optional<Abbruch> abbruch` ∈ {`BEREINIGUNG_AUSSTEHEND`, `WIEDERHERSTELLUNG_ERFORDERLICH`, `GESPERRT`, `BESTAND_NICHT_LESBAR`, `ALBUM_NICHT_GEFUNDEN`}; `ImportErgebnis = Erfolg(dateiname, fotoId) | Abgelehnt(dateiname, Set<Grund>) | NichtBearbeitet(dateiname) | Ungeklaert(dateiname)` mit `Grund` ∈ {`NICHT_LESBAR`, `KEIN_BILD`, `FORMAT_UNZULAESSIG`, `ZU_GROSS`, `DUPLIKAT_IM_ALBUM`, `ALBUM_VOLL`, `SPEICHERFEHLER`}. Texte formuliert Niklas; Vorschlag: 50-Wort-Grenze (NFA-01) je Datei. **(Joseph M, Stand 12.11.)** Textänderungen über `aendereTitel` / `aendereBeschreibung(FotoId, String)` als `Plan.nurBestand` über den Koordinator; Ergebnis `AenderungsErgebnis<Photo>`, zu lange Texte und unbekannte Fotos als `RegelVerletzung` (`TITEL_ZU_LANG`, `BESCHREIBUNG_ZU_LANG`, `FOTO_NICHT_GEFUNDEN`). **(Joseph N, Stand 24.11.)** Foto entfernen (UC-07, nur v1.0 GR-15) über `AenderungsErgebnis<Photo> entferne(AlbumId, PhotoId)` als `Plan.mitEntfernen` mit genau der Kopie des Fotos; Wert ist das entfernte Foto. Album und Zugehörigkeit des Fotos werden unter der Sperre geprüft, sonst `RegelVerletzung` (`ALBUM_NICHT_GEFUNDEN`, `FOTO_NICHT_GEFUNDEN`) ohne Änderung. Warnung und Bestätigung (UD-18) holt die Oberfläche vorher ein; bei `sperrtWeitereAenderungen()` setzt sie wie bei den Texten die Schreibsperre. | Joseph, Niklas |

Für die Umsetzung legen wir Namen, Parameter, Rückgabetypen und Fehlerdarstellung einmal zentral fest (D3). Der frühere Schnittstellenvorschlag ist damit noch keine eingefrorene API.

### Rückmeldung Niklas (06.11.2026) – Grundlage für die Oberfläche

- **Albumansicht:** je Album ID und Anzeigename.
- **Fotoansicht:** Foto-ID, Dateiname (`originalFileName`), optional Titel und Beschreibung sowie ein **sicherer Zugriff auf die verwaltete Bildkopie über die Foto-ID**. Fehlt die Kopie, zeigt die UI einen Platzhalter (GR-13).
- **Mehrfachimport (Antwort auf Joseph M):** **kein** Fortschritts-Rückruf nötig. Ein Ladehinweis und am Ende eine Übersicht je Datei in Reihenfolge der übergebenen Liste genügen. Die Oberfläche bleibt währenddessen bedienbar (Import im Hintergrund-Thread).
- **Ergebnisse (Antwort auf Joseph L):** strukturierte Ergebnisse passen; die UI muss erfolgreiche Importe und **alle** zutreffenden Gründe gleichzeitig anzeigen können (z. B. „Duplikat“ und „Album voll“). Niklas formuliert die Texte; technische Ausnahmeinhalte werden nicht ungefiltert angezeigt (NFA-01).
- **Namensanpassung:** Ergebnis mit Album, eingegebenem und gespeichertem Namen sowie Hinweis genügt.
- **Albumformulare:** Tom in Abstimmung mit Niklas; Niklas übernimmt Navigation und Fotoansicht.
- **Destruktive Aktionen:** Die UI fragt vorher nach und benennt ausdrücklich die betroffenen Anwendungskopien und Metadaten. „Abbrechen“ schließt nur den Dialog, ohne Aufruf der Anwendungslogik.
- **D6-Ergebnis:** Die UI zeigt „Änderung übernommen, Bereinigung ausstehend – wird beim nächsten Start erneut versucht“ als eigenen Hinweis (nicht „wird abgeschlossen“, da der Erfolg nicht garantiert ist). AK-Abgleich durch Lennart am 09.11. erfolgt (siehe O-D6).
- **Bitte an Tom/Robin:** Bescheid geben, sobald gemeinsame Methoden und Ergebnistypen im Repository stehen, damit die Oberfläche daran angebunden werden kann.

## 5. Konsistenz und Wiederanlauf – gemeinsam mit Lennart konkretisieren

### Nicht freigabefähiger Teil des ursprünglichen Entwurfs

„Erst JSON ohne Eintrag speichern, danach Bild löschen; bei Fehler beim nächsten Start aufräumen“ erfüllt die geforderte Fehlersemantik nicht. Bei fehlgeschlagener Löschung wäre der Eintrag bereits weg. Einfaches Vertauschen der Schritte löst das Problem ebenfalls nicht.

### Anforderungen des Imports (Joseph K)

Der Import braucht eine **vorläufige Bildkopie**, die erst zusammen mit dem neuen Bestand gültig wird und sonst wieder verschwindet. Die Übernahme einer Datei ist ganz oder gar nicht: Schlägt sie fehl, bleibt kein Teilzustand (AK-10.5); frühere erfolgreiche Dateien desselben Mehrfachimports bleiben bestehen. Den Ablauf selbst entwerfen Tom, Robin und Lennart.

### Empfohlene Richtung, noch keine fertige Transaktionsbeschreibung

Ein kleines Staging-/Rollback-Verfahren für zusammengehörige Änderungen. Vor einem unumkehrbaren Schritt müssen benötigte Metadaten und Bildkopien wiederherstellbar sein. Änderungen werden innerhalb einer App-Instanz nacheinander ausgeführt, damit Laden–Ändern–Speichern keine parallele Änderung überschreibt.

| Vorgang | Festzulegender Ablauf / Abnahmepunkt |
| --- | --- |
| JSON speichern | Temporär schreiben und validieren, vorherigen gültigen Stand sichern, Austausch vornehmen. Unterstütztes Verhalten und Grenzen von `ATOMIC_MOVE` festlegen; bei nicht unterstütztem Austausch keine stillschweigende Atomaritätszusage. |
| Import | Kopie temporär erstellen und Inhalt prüfen; Bild und Metadaten als koordinierte Änderung übernehmen. Ein fehlgeschlagener Import bleibt fachlich unübernommen und wird beim Wiederanlauf eindeutig behandelt. |
| Foto-/Albumlöschung | Benötigte Bilder reversibel sichern/verschieben; Fehler **vor nachgewiesenem Commit** (atomarer Austausch der aktiven JSON-Datei) führen zum bisherigen Bestand zurück, bei einer Albumlöschung für das gesamte Album. Sammellöschung darf nicht teilweise erfolgreich erscheinen. Ist der Commit unklar oder der Rollback fehlgeschlagen: Ergebnis „Wiederherstellung erforderlich“, weitere Änderungen gesperrt. Nach **eindeutig nachgewiesenem Commit** kein Rücksprung in den alten Bestand: Scheitert ausschließlich die Bereinigung der Recovery-Kopien, bleibt die Löschung übernommen; Ergebnis „übernommen – Bereinigung ausstehend“, erneuter Versuch beim nächsten Start (O-D6). |
| App-Start | Zuerst unterbrochene Änderungen erkennen und einen konsistenten Bestand herstellen. Erst danach regulär laden und eindeutig entbehrliche Reste bereinigen. |
| Backup | Festlegen, welche Bilder zur gesicherten JSON-Version gehören und wie lange sie erhalten bleiben. Eine `.bak` ohne ihre Bilddateien ist keine vollständige Wiederherstellung. |
| Beschädigtes JSON | Nicht überschreiben; definierte Wiederherstellung oder Fehlermeldung. Kein Aufräumen aus einem ungeprüften oder künstlich leeren Bestand ableiten. |

**Vor Umsetzung gemeinsam schriftlich festlegen:** Operationsreihenfolge, Commitpunkt, zulässiger Zustand vor/nach Commit, Verhalten bei Fehler und Absturz an jedem Schritt, Backup-Retention und Bereinigung. Auch zweite gleichzeitig gestartete App-Instanzen berücksichtigen; als einfache Variante prüfen, ob Schreibzugriff auf eine Instanz beschränkt wird.

### Ablauf nach Lennart (Grundlage für D6; Entwurfsweg am 09.11. bestätigt, Implementierung erst nach Fehler-/Wiederanlauftests freigegeben)

Ersetzt den ersten Staging-Vorschlag aus Toms Entwurf.

1. Alten und neuen JSON-Bestand sowie ein **Journal** mit den betroffenen Bildern und ihren Prüfsummen sichern.
2. Zu löschende Anwendungskopien zunächst **reversibel in einen Recovery-Ordner verschieben**. Beim Import die neue Kopie zunächst vollständig schreiben und prüfen.
3. Erst danach die aktive JSON-Datei atomar ersetzen. **Dieser Austausch ist der Commitpunkt.**
4. Bei Fehlern vor dem Commit **alle** Bildänderungen zurücknehmen; bei einer fehlgeschlagenen Albumlöschung gilt das für das gesamte Album.
5. Beim Neustart zuerst das Journal auswerten: **alter JSON-Stand → zurückrollen, neuer Stand → Bereinigung abschließen.** Unklare oder beschädigte Zustände werden niemals als leerer Bestand überschrieben.

Zusätzlich: Änderungen innerhalb der App nacheinander ausführen; eine zweite App-Instanz über eine Dateisperre (z. B. `FileChannel.tryLock`) ausschließen.

**Entscheidung O-D6 (09.11.2026, Tom, Robin, Lennart):** Fehler **vor** dem Commitpunkt führen zum vollständigen Rollback (bei einer Albumlöschung für das gesamte Album); Ergebnis **nicht übernommen** oder, falls der Rollback nicht abgeschlossen werden kann, **Wiederherstellung erforderlich**. Scheitert **nach** dem Commit ausschließlich die Bereinigung temporärer Recovery-Kopien, ist die fachliche Änderung übernommen; Ergebnis **übernommen – Bereinigung ausstehend**. Das wird weder als abgeschlossene Löschung noch als unveränderter Fehlschlag gemeldet. Journal und Bearbeitungssperre bleiben erhalten; beim nächsten Start wird die Bereinigung vor weiteren Änderungen erneut versucht. Scheitert sie wieder, bleiben Hinweis und Sperre bestehen. Requirements v2.3 entsprechend präzisiert: UD-14, UD-18, GR-15, NFA-02, AK-08.3, AK-08.5, AK-CR-1.2c; neu AK-07.5, AK-08.6, AK-08.7. AK-07.3 (Warnung, Abbruch folgenlos) bleibt unverändert gültig.

**Vor Freigabe der Implementierung:** Fehler- und Neustarttests, insbesondere für **unterbrochene Sammellöschungen** (Albumlöschung mit mehreren Bildern). Lennart übernimmt das unabhängige Speicher-/Recovery-Review und den macOS-Nachweis.

**Implementierungsnachtrag für Journal-Recovery (16.11.2026, PR #34, Review-Fix in Prüfung):** Vor jedem Rollback und jeder Bereinigung muss das Journal als Ganzes zu den darin enthaltenen alten und neuen JSON-Beständen passen. Einträge für neue Bildkopien dürfen ausschließlich Bilder bezeichnen, die **nur im neuen** Bestand vorkommen, mit übereinstimmendem SHA-256; Einträge für entfernte Kopien ausschließlich Bilder, die **nur im alten** Bestand referenziert sind. Unverändert referenzierte Bilder behalten ihren Bild-Hash. Eindeutige Pfade/Einträge, Version, Journal-ID und zulässige Phase werden geprüft. Bei fehlenden/inkonsistenten Belegen wird weder eine mutmaßlich neue Kopie gelöscht noch eine Recovery-Kopie verschoben/entfernt: Journal erhalten, `WIEDERHERSTELLUNG_ERFORDERLICH`, Schreibsperre. Ein gültiger alter/ neuer Snapshot wird weiterhin anhand der **aktiven** JSON-Datei unterschieden. Die Prüfung selbst darf keine Dateien verändern. Passende synthetische Regressionen und ihr Laufstatus stehen in `TESTING.md`; ein erfolgreicher Build ist **kein** vollständiger Crash-/Recovery-Nachweis.


### Java-Vertrag des Änderungskoordinators (Vorschlag 10.11.2026, Review Lennart)

Gilt für **jede** Änderung des Bestands: Änderungen mit Bildkopien (Einzel- und Mehrfachimport, Album löschen, Foto entfernen) **und** reine Bestandsänderungen (Album anlegen/umbenennen, Fototexte über `Plan.nurBestand`). Kein direkter Speicherweg darf die Bearbeitungssperre umgehen; es gibt keine zweite Transaktionslogik. Der bestehende `AlbumService` wird mit der Dateiimplementierung auf den Koordinator umgestellt.

`ausfuehren` wirft nur dann einen `SpeicherFehler`, wenn der Bestand **vor dem Planen** nicht geladen werden kann (nichts verändert). Das ist kein Nachweis eines unklaren Commits. Jeder spätere Fehler wird als eines der vier Ergebnisse gemeldet; ein scheiterndes Speichern wird durch Neuladen und Vergleich mit altem/neuem Bestand eingeordnet.

| Typ (`application`) | Zweck |
| --- | --- |
| `Aenderungskoordinator` | `<T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T>)` und `StartZustand beimStartPruefen()` |
| `Aenderungsplaner<T>` | `Plan<T> planen(Bestand aktuell)` – läuft **unter der Bearbeitungssperre**, nur Rechnen, keine Dateien; `RegelVerletzung` ändert nichts und wird weitergeworfen |
| `Plan<T>` | neuer `Bestand`, `List<NeueKopie>` (Import), `List<BildPfad> zuEntfernen` (Löschen), Rückgabewert `T` |
| `NeueKopie` | Original (nur gelesen), `PhotoId`, `Bildformat`, erwarteter `Sha256`; Ziel `images/<id>.<ext>` |
| `AenderungsErgebnis<T>` | `Abgeschlossen(wert)`, `BereinigungAusstehend(wert)`, `NichtUebernommen(Grund)`, `WiederherstellungErforderlich()`; Gründe `GESPERRT`, `KOPIE_FEHLGESCHLAGEN`, `SPEICHERN_FEHLGESCHLAGEN` |
| `StartZustand` | `BEREIT`, `BEREINIGUNG_AUSSTEHEND`, `WIEDERHERSTELLUNG_ERFORDERLICH` |

**Ablauf der Dateiimplementierung (Robin):** Sperre (prozessintern + `FileChannel.tryLock`) → offenes Journal? dann `NichtUebernommen(GESPERRT)` → Bestand laden und planen → Journal mit altem und neuem Bestand, neuen und zu entfernenden Kopien schreiben (Phase *vorbereitet*) → neue Kopien anlegen, zu entfernende in `recovery/<journal-id>/` verschieben → bei Fehler vollständig zurück (`NichtUebernommen`), sonst `WiederherstellungErforderlich` → Bestand atomar speichern (Commitpunkt); wirft das, neu laden und mit alt/neu vergleichen statt blind zu löschen → Phase *übernommen* → Recovery bereinigen → `Abgeschlossen` bzw. `BereinigungAusstehend`. `beimStartPruefen()` wertet dasselbe Journal aus.

**Mehrfachimport (Joseph/Niklas):** je Datei ein `ausfuehren`. Weiter mit der nächsten Datei nur nach `Abgeschlossen` oder `NichtUebernommen` mit Grund ≠ `GESPERRT`; bei `sperrtWeitereAenderungen()` wird der Batch beendet, bisherige Ergebnisse bleiben, die übrigen Dateien werden als nicht bearbeitet gemeldet. Wirft `ausfuehren` beim Laden einen `SpeicherFehler` (auch nach erfolgreichen Dateien), endet der Batch ebenfalls mit eigenem Abbruchgrund; bisherige Ergebnisse bleiben erhalten, aktuelle und restliche Dateien erscheinen als nicht bearbeitet.

`InMemoryAenderungskoordinator` (ohne Dateien) erlaubt Anwendungs- und UI-Tests aller vier Ergebnisse, bis die Dateiimplementierung vorliegt.

Lennart prüft gemeinsam mit dem Duo die technische Lösung. Ein OK ersetzt nicht den Nachweis gegen NFA-02 und die Löschkriterien. Ein atomarer Dateiaustausch allein beweist keine Gesamtkonsistenz oder Stromausfallsicherheit.

## 6. Bibliothek und technische Entscheidungen

Vorschlag Lennart (ersetzt `jackson-databind` 2.18.2 aus Toms Entwurf): Jackson über die **BOM `com.fasterxml.jackson:jackson-bom` 2.21.8**, dazu `jackson-databind` und für die Zeitwerte `jackson-datatype-jsr310`. Die BOM hält die Modulversionen zueinander kompatibel; 2.21 ist eine gepflegte LTS-Reihe, 2.21.8 enthält dokumentierte Sicherheitskorrekturen ([Release 2.21](https://github.com/FasterXML/jackson/wiki/Jackson-Release-2.21), [Advisory](https://github.com/FasterXML/jackson-databind/security/advisories/GHSA-m8xf-2cr7-77ph)). **Umgesetzt:** in `pom.xml` übernommen; Buildnachweis durch grüne CI (Windows, macOS, Ubuntu) und Mac-Verify am 09.11. (96 Tests). Ersetzt keine Fehler-/Wiederanlaufprüfung der noch nicht implementierten D6-Funktion.

**Sprachkonvention (Joseph, D5 teilweise):** deutsche Fachbegriffe wie bei `AlbumName` (`FotoTitel`, `Bestand`, `ImportService` …). Offen: JSON-Schlüssel englisch oder deutsch.

Ein ADR soll die getroffene Entscheidung begründen. `ADR-002` ist ein geplanter Bezeichner; die Existenz einer separaten Datei ist hier nicht nachgewiesen. Die Speicher-/Recovery-Entscheidung kann wegen ihres Umfangs separat dokumentiert werden.

## 7. Rückmeldungen und gemeinsame Freigabe

Bitte je Entscheidung antworten: **OK / Änderung nötig / noch offen**, bei Änderungen mit konkretem Gegenvorschlag. Keine Antwort gilt nicht als Zustimmung. Tom und Robin sammeln die Rückmeldungen und veröffentlichen eine konsolidierte Fassung; Änderungen an bereits besprochenen Verträgen werden den Betroffenen erneut vorgelegt.

| ID | Entscheidung | Benötigte Beteiligte | Status |
| --- | --- | --- | --- |
| D1 | Foto-/Albumfelder, JSON-Darstellung, IDs und Importposition | Tom, Robin, Joseph | **Joseph OK** mit A–C (eingearbeitet); Tom/Robin bestätigen |
| D2 | Verantwortung für Textwertobjekte und gemeinsame Fachregeln | Tom, Robin, Joseph | **Joseph OK**, übernimmt `FotoTitel`/`FotoBeschreibung`; D–I eingearbeitet; offen: Tom bestätigt Umbau `AlbumName` auf `TextRegeln` (E) |
| D3 | Konkrete Ports, Ergebnis-/Fehlertypen und Anzeigezugriff | Tom, Robin, Joseph, Niklas; Lennart für Recovery-Auswirkungen | Joseph J, L, M, Lennart (Änderungskoordinator, vier Ergebniszustände, 09.11.) und **Niklas OK** (06.11.) eingearbeitet |
| D4 | Anzeige-Reihenfolge, Namensanpassung, Warnungen, Albumformulare | Tom, Robin, Niklas | **Niklas OK** (06.11.); Albumformulare: Tom mit Niklas |
| D5 | Datenordner, Testkonfiguration, JSON-Bibliothek samt Version, Sprachkonventionen | Tom, Robin, Lennart; Joseph/Niklas für gemeinsame Namen | Lennart: `%LOCALAPPDATA%`, Jackson-BOM 2.21.8 + jsr310 (in `pom.xml` übernommen; Buildnachweis erbracht: CI grün, Mac-Verify 09.11. mit 96 Tests); deutsche Fachbegriffe (Joseph); offen: Sprache der JSON-Schlüssel |
| D6 | Commitpunkt, Löschung, Backup, Bereinigung, Wiederanlauf und koordinierte Schreibzugriffe | Tom, Robin, Lennart; Joseph für Importvertrag | Lennarts Journal-Ablauf als Grundlage eingearbeitet (§5); **O-D6 am 09.11. entschieden** (vier Ergebniszustände, Rollback vor Commit, Bereinigung ausstehend nach Commit); Entwurfsweg von Lennart bestätigt. **Offen:** Fehler-/Neustarttests vor Freigabe der Implementierung |

### Kopierbare Antwortvorlage

```text
Name:
Geprüfte Fassung/Datum:
D1: OK / Änderung nötig / offen – Begründung oder Vorschlag
D2: OK / Änderung nötig / offen – Begründung oder Vorschlag
D3: OK / Änderung nötig / offen – Begründung oder Vorschlag
D4: OK / Änderung nötig / offen – Begründung oder Vorschlag
D5: OK / Änderung nötig / offen – Begründung oder Vorschlag
D6: OK / Änderung nötig / offen – Begründung oder Vorschlag
Nur die für mich relevanten Punkte beantwortet; weitere Hinweise:
```

### Freigabestand der konsolidierten Fassung

- [ ] Tom und Robin haben alle Rückmeldungen eingearbeitet oder offene Widersprüche sichtbar geklärt.
- [x] Joseph bestätigt seine betroffenen Felder, Regeln und Schnittstellen (05.11.2026, mit Präzisierungen A–M).
- [x] Niklas bestätigt die für Oberfläche und Bedienung relevanten Verträge (06.11.2026).
- [ ] Lennart bestätigt die mit ihm abgestimmten Infrastruktur- und Recovery-Entscheidungen. *(05.11.: Rückmeldung eingearbeitet. 09.11.: Entwurfsweg und O-D6 bestätigt; Freigabe der Implementierung erst nach Fehler- und Wiederanlauftests.)*
- [ ] Keine requirementswidrige Lösch-/Fehlersemantik bleibt offen.
- [ ] Die finale Fassung und konkreten Schnittstellen liegen als gemeinsame Grundlage im Repository vor.

## 8. Danach in kleinen Schritten umsetzen

1. Freigegebene Typen und Albumlogik mit InMemory-Speicher; bestehendes `AlbumName` wiederverwenden. Tests für Namen, einmalige Anpassung, Umbenennen und unveränderten Zustand bei Fehlern.
2. JSON-Speicherung und erneutes Laden mit echten temporären Dateien. Beschädigte Daten, unbekannte Version, Schreibfehler und koordinierte Änderungen prüfen. Erster Integrationsnachweis mit Niklas: Album anlegen → Neustart → Anzeige.
3. Bildkopien mit Josephs Import verbinden: Inhalt erhalten, Originalschutz, Fehlerpfade und Neustart prüfen.
4. Bestätigtes Foto-/Albumlöschen und Recovery nach dem verabschiedeten Konzept. Fehler und Unterbrechungen vor/nach Commit einschließlich fehlgeschlagener Sammellöschung und Backup-Wiederherstellung testen.

Jeder Teil umfasst passende Tests, kurze Dokumentation, unabhängiges Review und grüne CI. Diese Liste ist ein Plan, kein Nachweis ausgeführter Tests oder vorhandenen Codes.

## 9. Persistenzschnittstelle v1.1 / CR-1 (02.12.2026)

Dieser Abschnitt konkretisiert das in [PR #68](https://github.com/tgl234/photo-album-se/pull/68)
vorgesehene Modell für den Persistenzanteil; die vorherigen v1.0-Abschnitte bleiben
als Versionsvertrag erhalten. Teamreview dieser Änderung ist offen. Begründung und
Fehler-/Downgradeverfahren: [ADR-005](adr/ADR-005-datenformat-v2.md).

Der Writer schreibt `formatVersion: 2`, der Reader akzeptiert ausschließlich 1 und 2.
Alle v1-Felder bleiben mit gleicher Bedeutung bestehen, außer `photos[].albumId`:

| JSON Format 2 | Java-Schnittstelle | Regel |
| --- | --- | --- |
| `albumIds: ["uuid", …]` | `Photo.albumIds(): List<AlbumId>` | Geordnete, eindeutige und unveränderliche Liste; jede ID existiert; leer erlaubt; fehlend oder null ungültig. |
| `tags: ["Paris", "New York"]` | `Photo.tags(): List<String>`, `mitTags(List<String>)` | Unveränderliche Stringliste; Reihenfolge und Unicode bleiben erhalten; fehlend → leer; null, Nichtliste und Nichtstrings ungültig. |

Beispiel für die geänderten Felder eines Fotos (alle übrigen Pflichtfelder aus §3 gelten weiter):

```json
{
  "albumIds": ["0f8b6c2e-6c1d-4a63-9a0e-3b4f2d7e9a11"],
  "tags": ["Paris", "New York"]
}
```

Format 1 wird ohne Schreibzugriff übernommen: die bisherige `albumId` wird zur
einzigen Zuordnung, Tags sind leer. Foto-/Album-IDs, Titel, Beschreibung, Zeitpunkte,
Dateinamen, relative Bildpfade und Importpositionen einschließlich Lücken bleiben erhalten.
Gleiche Inhalte in unterschiedlichen v1-Alben bleiben getrennte Fotos mit eigenen Kopien.
Der Reader akzeptiert keine Vermischung von `albumId` und `albumIds`; unbekannte
Felder, Versionen oder defekte Daten werden nicht als leerer Bestand behandelt.

Erst eine tatsächliche Bestandsänderung schreibt Format 2. Die bestehende
Temp-/Rücklese-/Backup-/Atomic-Move-Folge und D6-Sperre bleiben erhalten. Der alte
Journal-Snapshot enthält die ursprünglichen Bytes, auch wenn sie Format 1 sind;
der neue Snapshot enthält Format 2. Lesen beider Snapshots verwendet denselben
validierenden Reader. Bei unklarem Commit bleibt die Recovery-Sperre bestehen.
Originaldateien und bestehende Bildkopien werden durch die Formatübernahme nicht verändert.
`.bak` enthält den vorigen JSON-Stand und ist kein dauerhaftes Vollbackup der Bilder.

**Übergabe Tom:** Albumabfragen und strukturelle Integrität berücksichtigen bereits
alle Zuordnungen. Neue Zuordnungsoperationen, Importsuche, nicht zugeordnete Abfrage,
Entfernen und neue Löschregeln der Dienste bleiben sein Arbeitspaket. Der alte
Einzelalbum-Konstruktor erzeugt eine Zuordnung und leere Tags. `albumId()` bleibt
vorübergehend für v1.0-Aufrufer; bei null/mehreren Zuordnungen wird keine ID gewählt,
sondern eine Ausnahme ausgelöst. Die noch vorhandenen v1.0-Löschpfade sind vor
einem v1.1-Release abzulösen. Niklas muss auch die UI-Zugehörigkeitsprüfung umstellen.

**Übergabe Joseph:** `Photo.mitTags` und `Bestand.mitGeaendertemFoto` speichern die
globale Stringliste. Titel-/Beschreibungsänderungen erhalten Tags und Zuordnungen.
Die Fachregeln aus [PR #70](https://github.com/tgl234/photo-album-se/pull/70) bleiben
dort: `FotoTags.von(strings.stream().map(Tag::new).toList())` beim Übernehmen/Laden
validieren und `fotoTags.alle().stream().map(Tag::wert).toList()` für die Speicherung
verwenden. Der vorliegende Persistenzadapter prüft die Struktur, implementiert aber
keine zweite Fassung von Trimmen, 5-Tag-Grenze oder case-insensitiver Eindeutigkeit.
Die gemeinsame Integration dieser Fachvalidierung ist vor der CR-1.3-Abnahme erforderlich.

**Umgesetzt (Joseph, #70, 03.12.2026):** Der `Photo`-Konstruktor prüft die Stringliste mit
`FotoTags.von(...)` und speichert die bereinigte Schreibweise. Ungültige Tags beim Laden
(mehr als fünf, doppelt ohne Groß-/Kleinschreibung, leer, über 20 Zeichen) führen damit zu
`SpeicherFehler.BESCHAEDIGT`, nicht zu einer Kürzung. Für die Oberfläche (Niklas):

| Aufruf | Zweck | Ablehnung |
| --- | --- | --- |
| `ImportService.tagHinzufuegen(PhotoId, String)` | Tag zuweisen (UC-10), über den Koordinator | `RegelVerletzung` `TAG_LEER`, `TAG_ZU_LANG`, `TAG_VERGEBEN`, `ZU_VIELE_TAGS`, `FOTO_NICHT_GEFUNDEN`; Meldung ist für Nutzer:innen formuliert |
| `ImportService.tagEntfernen(PhotoId, String)` | Tag entfernen, Schreibweise egal | `TAG_NICHT_GEFUNDEN`, `FOTO_NICHT_GEFUNDEN` |
| `AlbumService.fotosVon(AlbumId, TagFilter)` | Gefilterte Albumansicht (UC-11); Trefferzahl = Listengröße | `ALBUM_NICHT_GEFUNDEN` |
| `AlbumService.tagsIn(AlbumId)` | Auswahl für den Filter: jeder Tag einmal, alphabetisch | `ALBUM_NICHT_GEFUNDEN` |
| `TagFilter.nach(new Tag(...))`, `aufheben()`, `Photo.fotoTags()` | Filterzustand und „ד (A-10); reine Anzeige | – |

Tagänderungen liefern `AenderungsErgebnis<Photo>` wie Titel und Beschreibung und sind bei
gesperrtem Koordinator `GESPERRT`.

Automatische Deduplikation und Metadatenzusammenführung werden nicht implementiert.
Ein manuelles Downgrade auf v1.0 benötigt eine vollständige passende Datensicherung;
v1.0 liest Format 2 nicht. Tests: [CR-1-Nachweis](../TESTING.md).

### Abgrenzung nach Review #68

Der Abgleich mit dem aktualisierten Entwurf `f2b0a73` und den drei Hinweisen von Lennart steht in
[ADR-005](adr/ADR-005-datenformat-v2.md#abgleich-mit-lennarts-review-zu-68-02122026).
Persistenz führt bei mehreren v1-Foto-IDs gleichen Inhalts weder eine Auswahl
noch eine Zusammenführung durch. Der zukünftige Importdienst muss die in #68
festgelegte Auswahlregel anwenden: zuerst das Zielalbum auf Kapazität und jeden
gleichhashigen Eintrag prüfen, nur ohne Fehler den Kandidaten mit kleinster
`importPosition` zuordnen (Gleichstand: kleinste Foto-ID). Bei UC-13 wird die
angezeigte Foto-ID verwendet. Übrige Alteinträge bleiben unverändert. Die
Persistenz erhält die dafür benötigten IDs und Importpositionen, ohne selbst
eine Auswahl oder Zusammenführung auszuführen. Eindeutige Importpositionen
bleiben Voraussetzung eines gültigen Bestands.
UC-13 und AK-CR-1.5/1.6 sind keine Abnahme dieses Format-PR.

Bis Toms Dienstanpassung gelten für einzelne Zuordnungen weiterhin die
v1.0-Import-/Löschabläufe. Bei Mehrfach-/Nichtzuordnung lehnt der alte Accessor
die Operation vor Dateiänderungen ab. Tests des Speichers können bereits
v2-Snapshots verarbeiten; sie aktivieren keine neue fachliche Zuordnungsfunktion.
Reine Zuordnungs-/Albumänderungen müssen später mit `Plan.nurBestand` ohne
Kopielöschung ausgeführt werden, endgültiges Löschen separat mit
`Plan.mitEntfernen` für ein nicht zugeordnetes Foto. Dieser PR prüft die technische
Verarbeitung solcher bereits berechneter Pläne ohne Toms Dienste zu implementieren.
