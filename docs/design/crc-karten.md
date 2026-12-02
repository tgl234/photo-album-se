# CRC-Karten für FrameVault

Block 3 · Implementierungsstand `main` (`19660ff`, abgeglichen am 19.11.2026)

Nachtrag 02.12.2026: Die strukturelle Fotozuordnung in `Bestand` berücksichtigt
den CR-1-Persistenzanteil ([ADR-005](../adr/ADR-005-datenformat-v2.md)). Neue
Zuordnungs-/Löschabläufe der Dienste bleiben Toms Folgearbeit; die übrigen
Ablaufkarten beschreiben weiterhin v1.0.

Die fünf Karten beschreiben Klassen, ihre Verantwortlichkeiten und die Klassen oder Schnittstellen, mit denen sie dafür zusammenarbeiten. [Anforderungen und Use Cases](../../REQUIREMENTS.md) · [Datenvertrag](../DATENVERTRAG.md)

Die Abhängigkeiten und Multiplizitäten stehen im [Klassendiagramm](klassendiagramm.md).

## `Album` · Domäne

| Verantwortlichkeiten | Zusammenarbeit |
| --- | --- |
| Repräsentiert ein unveränderliches Album mit ID, gültigem Namen und Erstellzeitpunkt. | `AlbumId` identifiziert das Album. `AlbumName` bereinigt und validiert den Namen. |
| Liefert beim Umbenennen mit `mitName` ein neues Album mit derselben ID und demselben Erstellzeitpunkt. | `Bestand` ruft `mitName` auf und ersetzt den Eintrag in der neuen Momentaufnahme. |

[Quellcode](../../src/main/java/de/dhbw/framevault/domain/Album.java)

## `Bestand` · Domäne

| Verantwortlichkeiten | Zusammenarbeit |
| --- | --- |
| Hält den unveränderlichen Gesamtbestand aus Alben, Fotos und der nächsten Importposition. Prüft IDs, eindeutige Albumnamen, sämtliche Fotozuordnungen und Importpositionen auch beim Erzeugen eines geladenen Bestands. | `Album` und `Photo` sind die Einträge. `Photo.albumIds` verweist auf null bis mehrere vorhandene Alben. `AlbumName` liefert den Schlüssel für den Namensvergleich. |
| Sucht Alben und Fotos, ermittelt Namenskollisionen und liefert Alben nach Erstellzeitpunkt sowie Fotos eines Albums nach Importposition. | `AlbumService` nutzt diese Abfragen für Albumverwaltung und Anzeige. `ImportService` ermittelt damit das Zielalbum und vorhandene Fotoeinträge. |
| Prüft mit `pruefeHinzufuegen`, ob im Zielalbum bereits 1.000 Fotos oder ein Foto mit demselben SHA-256-Wert vorhanden sind. Wenn beides zutrifft, liefert die Methode beide Gründe (GR-03/04). `mitFoto` verwendet dieselbe Prüfung. | `ImportService` ruft die Prüfung beim Planen auf. `Bildgrenzen` definiert die Obergrenze. `Sha256` und `HinzufuegenFehler` repräsentieren Inhaltsschlüssel und Ablehnungsgründe. |
| Erzeugt bei Änderungen eine neue Momentaufnahme. Beim Albumlöschen entfernt sie auch dessen Fotoeinträge. Bei Fototextänderungen sind nur Titel und Beschreibung änderbar. | `AlbumService` und `ImportService` verwenden den neuen `Bestand` in einem `Plan`. Geplante Dateioperationen führt der Koordinator aus. |

[Quellcode](../../src/main/java/de/dhbw/framevault/domain/Bestand.java)

## `AlbumService` · Anwendung

| Verantwortlichkeiten | Zusammenarbeit |
| --- | --- |
| Liefert Alben, die Fotos des gewählten Albums und die für die Löschbestätigung benötigte Fotoanzahl. | `BestandSpeicher` lädt die Momentaufnahme. `Bestand` liefert die sortierten Einträge und die Fotoanzahl. |
| Orchestriert Erstellen und Umbenennen. Probiert bei einer Namenskollision einmal den Anhang „1“ und liefert bei Übernahme den gewählten sowie den gespeicherten Namen (UC-01/03, GR-02). | `AlbumName` prüft die Eingabe und bildet den Namenskandidaten. `Bestand` prüft, ob der Name frei ist. `Clock` liefert den Erstellzeitpunkt. `NamensErgebnis` enthält die Angaben für die Rückmeldung. |
| Plant das Löschen eines Albums mit seinen Fotoeinträgen und Anwendungskopien (UC-04). Übergibt sämtliche Albumänderungen an den gemeinsamen Schreibweg und stellt den Bearbeitungszustand nach Startprüfung und sperrenden Ergebnissen bereit. | `Bestand` berechnet den neuen Zustand. `Plan` beschreibt Bestandsänderung und gegebenenfalls zu entfernende Kopien. `Aenderungskoordinator` führt den Plan aus und liefert den Startzustand oder das Änderungsergebnis. |

[Quellcode](../../src/main/java/de/dhbw/framevault/application/AlbumService.java)

## `ImportService` · Anwendung

| Verantwortlichkeiten | Zusammenarbeit |
| --- | --- |
| Prüft, ob das Zielalbum existiert, und verarbeitet ausgewählte Dateien einzeln in Auswahlreihenfolge. Lässt jede bearbeitete Datei vor dem Übernahmeversuch auf Lesbarkeit, Format und Größe prüfen (UC-05, GR-05/06/12). | `BestandSpeicher` lädt den Ausgangsbestand. `BildAnalyse` untersucht das Original und liefert bei Erfolg unter anderem Format und SHA-256-Wert. |
| Prüft beim Planen unter Sperre die Zulässigkeit gegen den aktuellen Bestand. Lehnt ein Duplikat vor dem Anlegen der Kopie ab. Plant für eine zulässige Datei einen neuen `Photo`-Eintrag und eine Anwendungskopie. | `Bestand` prüft Duplikat und Kapazität. `Aenderungskoordinator` stellt den aktuellen Bestand bereit und führt den `Plan` mit `NeueKopie` aus. |
| Sammelt ein Ergebnis je ausgewählter Datei und meldet gegebenenfalls einen Abbruchgrund. Bei einer fachlichen Ablehnung wie einem Duplikat geht der Import mit der nächsten Datei weiter. | `ImportBericht` bündelt die `ImportErgebnis`-Einträge. `AenderungsErgebnis` liefert den Status des jeweiligen Übernahmeversuchs. |
| Bricht den Batch bei sperrenden Koordinator-Ergebnissen (`sperrtWeitereAenderungen()`), einem Ladefehler während der Verarbeitung (`BESTAND_NICHT_LESBAR`) oder einem inzwischen entfernten Zielalbum (`ALBUM_NICHT_GEFUNDEN`) ab. Die übrigen Dateien erhalten `NichtBearbeitet`; bisherige Ergebnisse bleiben im Bericht erhalten. | `AenderungsErgebnis` kennzeichnet sperrende Ergebnisse. `ImportBericht.Abbruch` hält den Abbruchgrund fest. `ImportErgebnis.NichtBearbeitet` beschreibt die nachfolgenden Dateien. |
| Ordnet `WiederherstellungErforderlich` dem Dateiergebnis `Ungeklaert` zu. `BereinigungAusstehend` zählt als `Erfolg` mit dem Abbruchgrund `BEREINIGUNG_AUSSTEHEND`, aus dem die Oberfläche den Hinweis erzeugt. Bei `GESPERRT`, Ladefehler oder entferntem Album erhält auch die gerade betroffene Datei `NichtBearbeitet`. | `AenderungsErgebnis` liefert den Übernahmestatus. `ImportBericht` transportiert Dateiergebnisse und Abbruchgrund an `ImportAblauf` und die Meldungsanzeige. |
| Orchestriert das Setzen und Entfernen von Fototitel und Beschreibung (UC-08/09). | `FotoTitel` und `FotoBeschreibung` prüfen die Eingaben. `Photo` liefert die geänderten Metadaten. `Bestand` übernimmt sie in die neue Momentaufnahme. `Aenderungskoordinator` führt `Plan.nurBestand` aus. |

Vor dem ersten Dateiversuch meldet der Dienst einen Ladefehler als `SpeicherFehler` und ein fehlendes Zielalbum als `RegelVerletzung`. Die Batchabbruchgründe betreffen Fehler während der Verarbeitung.

[Quellcode](../../src/main/java/de/dhbw/framevault/application/ImportService.java)

## `Aenderungskoordinator` · Anwendungsport

| Verantwortlichkeiten | Zusammenarbeit |
| --- | --- |
| Lädt den aktuellen Bestand und lässt den Änderungsplan unter derselben Bearbeitungssperre berechnen. Eine fachliche Ablehnung beim Planen beendet die Änderung vor dem Schreiben. | `AlbumService` und `ImportService` liefern den `Aenderungsplaner`. Er berechnet einen `Plan` aus dem aktuellen `Bestand`. |
| Koordiniert Bestandsübernahme und Bildoperationen. Der Datei-Adapter schreibt zuerst ein Journal, bereitet die Bildoperationen vor und ersetzt dann die aktive Bestandsdatei atomar. Dieser Austausch ist der Commitpunkt. | `DateiAenderungskoordinator` implementiert den Port. Er nutzt `JsonBestandSpeicher` für den Bestand und `DateiBildAblage` für die Bildkopien. |
| Setzt begonnene Bildoperationen zurück, wenn feststeht, dass der Commit ausgeblieben ist. Meldet nach einem Commit offene Bereinigung und bei ungeklärtem Zustand erforderliche Wiederherstellung. Prüft beim Start ein offenes Journal und sperrt weitere Änderungen, solange es offen bleibt. | `DateiAenderungskoordinator` wertet Journal und aktive Bestandsdatei aus. `AenderungsErgebnis` und `StartZustand` geben das Ergebnis an die Anwendung zurück. |

[Anwendungsport](../../src/main/java/de/dhbw/framevault/application/Aenderungskoordinator.java) · [Datei-Adapter](../../src/main/java/de/dhbw/framevault/infrastructure/DateiAenderungskoordinator.java)
