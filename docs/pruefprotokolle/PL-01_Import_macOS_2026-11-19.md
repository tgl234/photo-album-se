# Mac-Gegenprobe zum Fotoimport und Neustart am 19.11.2026

Teil von [#14](https://github.com/tgl234/photo-album-se/issues/14). Geprüft wurde
[Main `19660ffe0992183763ddab01fd4ccb89334aaf41`](https://github.com/tgl234/photo-album-se/commit/19660ffe0992183763ddab01fd4ccb89334aaf41),
der Merge von [#38](https://github.com/tgl234/photo-album-se/pull/38). Vergleichsbasis ist der
[native Windows-Nachweis](PL-05_Import_Windows_2026-11-18.md).

**Ergebnis.** Drei gültige Bilder übernommen, Duplikat und defektes Bild begründet abgelehnt.
Dialogabbruch, echter Neustart und Platzhalter bei fehlender Anwendungskopie nachvollzogen.
Die sichtbare Dateireihenfolge wich von der Import- und Berichtsreihenfolge ab.

## Aufbau

macOS 26.6.2 (25G83), arm64, JetBrains JBR/JDK 21.0.8, Maven 3.9.11, JavaFX 21.0.6.
Separater sauberer Checkout. Drei Starts mit `./mvnw -B javafx:run`, prozesslokalem
`JAVA_HOME` für JDK 21 und `JAVA_TOOL_OPTIONS` mit `-Dframevault.home="<isolierter Datenordner>"`.
Der anfangs leere Datenordner lag getrennt von den künstlichen Originalen.
Die drei gültigen Bilder waren 240 × 140 Pixel groß und farblich unterscheidbar.
Das Duplikat hatte denselben Inhalt wie das blaue JPEG. Das defekte JPG enthielt Klartext.

| Datei | Inhalt | Sichtbares Ergebnis |
| --- | --- | --- |
| `01-blau.jpg` | Gültiges blaues JPEG | Übernommen |
| `02-orange.png` | Gültiges oranges PNG | Übernommen |
| `03-duplikat.jpg` | Bytegleich mit `01-blau.jpg` | „Dieser Bildinhalt ist bereits im Zielalbum vorhanden“ |
| `04-defekt.jpg` | Klartext mit JPG-Endung | „Kein lesbares Bild oder beschädigter Bildinhalt“ |
| `05-gruen.png` | Gültiges grünes PNG | Übernommen |

## Sichtprüfung am nativen Fenster

Lennart bediente das JavaFX-Fenster und den macOS-Dateidialog und bestätigte die Beobachtungen
im Arbeitschat. Die Fensterautomation konnte das Java-Fenster nicht erfassen. Die Prozessdaten
und Dateivergleiche wurden separat maschinell erhoben.

| Start | Ausgeführter Ablauf und Beobachtung | App-PID, Maven-Ende (MEZ) |
| --- | --- | --- |
| 1 | Testalbum angelegt und geöffnet, fünf Dateien im nativen Dialog gemeinsam gewählt. Bericht mit drei Übernahmen und zwei konkreten Ablehnungsgründen. Erneuter Dateidialog abgebrochen. Die drei gültigen Bilder blieben in der Galerie sichtbar. | 94732, 15:18:58, Exit 0 |
| 2 | FrameVault vollständig neu gestartet, dasselbe gespeicherte Album geöffnet. Blau, Grün und Orange wieder sichtbar. Blau und Orange separat in der Einzelansicht geöffnet. | 96326, 15:20:08, Exit 0 |
| 3 | Bei geschlossener App nur die blaue Anwendungskopie vorübergehend aus dem Datenordner verschoben. Nach dem Neustart zeigt `01-blau.jpg` in Galerie und Einzelansicht „Die Bilddatei fehlt. Der Eintrag bleibt erhalten.“ Dateiname und zwei übrige Vorschauen blieben sichtbar. Orange zusätzlich in der Einzelansicht geprüft. Anschließend die Kopie zurückgelegt. | 96803, 15:21:11, Exit 0 |

## Reihenfolge und Datenabgleich

- Im Dateidialog waren die fünf Dateien laut Sichtbestätigung in der sichtbaren
  Reihenfolge **01 → 02 → 03 → 04 → 05** gemeinsam ausgewählt. Der Bericht zeigte
  **01 → 05 → 04 → 03 → 02**. Die gespeicherten Importpositionen der erfolgreichen
  Bilder waren **01 → 05 → 02**. Die Anzahl, die Zuordnungen und die Ablehnungsgründe
  entsprechen AK-10.4. Die Abfolge entsprach in diesem Lauf nicht der sichtbaren
  Dateiauswahl-Reihenfolge nach [UC-05](../../REQUIREMENTS.md#uc-05--foto-hinzufügen).
- `AlbumNavigation.dateienAuswaehlen` übernimmt die Liste aus dem nativen JavaFX-Dateidialog
  in der gelieferten Reihenfolge. `ImportAblauf` und `ImportService` geben diese Reihenfolge
  weiter. Die Liste wurde beim Lauf nicht zusätzlich instrumentiert. Für die Folgeprüfung
  den Rückgabewert des Dialogs mit dessen sichtbarer Sortierung vergleichen und eine
  plattformübergreifend eindeutige Auswahlreihenfolge abstimmen.
- Die Hauptdatei enthält genau ein Album und drei Foto-IDs mit übereinstimmender Album-ID,
  drei separaten Anwendungskopien sowie `nextImportPosition=4`. Alle drei Kopien stimmen
  in SHA-256 und Größe mit ihren gültigen Originalen überein. Haupt-JSON, Backup und Kopien
  waren nach Abbruch und normalem Neustart byte- und zeitgleich zum Importstand. Es blieben
  weder Journal noch temporäre Recovery-Dateien zurück.
- Im Fehlerfall fehlt laut Vergleich ausschließlich die blaue Anwendungskopie. Foto-ID,
  Albumzuordnung, Dateiname und übrige Einträge blieben in der bytegleichen Hauptdatei
  erhalten. Die Texte waren beim Import ungesetzt. Nach Rückgabe der Kopie ist der
  Dateibestand wieder identisch zum Importstand. SHA-256, Größen und Änderungszeiten
  aller fünf Originale blieben während der gesamten Prüfung unverändert.

## Prüfnachweise und Umfang

Vollständiger JavaFX-Verify auf demselben Checkout mit JDK 21:

```sh
./mvnw -B verify -Dframevault.javafxTests=true -DreuseForks=false -Dsurefire.runOrder=reversealphabetical
```

**388 bestanden, 0 Fehler/Fehlschläge, 2 Mess-Opt-ins übersprungen** (390 Definitionen,
39 Surefire-Berichte), BUILD SUCCESS um 15:22:05 MEZ. Übersprungen wurden die
NFA-05-Werkzeugserie und die separate Bildschirmkalibrierung. Die
Import-Fenstertests kontrollieren eine vorgegebene Auswahl; die Reihenfolge im
nativen Dateidialog wurde im Sichtlauf geprüft.

Lokale Rohbelege im getrennten Prüfverzeichnis `mac-import-19660ff/belege/`:
Main-Logs, drei Prozess- und Exit-Nachweise, Bestands-Snapshots, Kopie des Import-JSON,
maschineller Datenabgleich und vollständiger Maven-Verify. Die Sichtbestätigungen
stammen aus dem Arbeitschat. Die Prüfung betrifft den nativen Importpfad, Originalschutz,
Abbruch, Neustart und [AK-IMG-01](../../REQUIREMENTS.md#ergänzende-kriterien-für-speicherfehler-und-unicode).
Speicherfehler, Texteingabe, Fotoentfernung und NFA-05 waren außerhalb des Prüfumfangs.
