# Bildanzeige – Vertrag und Übergabe

Stand: 16.11.2026 · Lennart/Niklas · Bezug #14/#18, UC-02/06, FA-01/06, GR-13, AK-IMG-01.

## Kompakte Kachelgalerie – 16.11.2026

Die Galerie zeigt bis zu sechs Kacheln pro Reihe in gespeicherter Importreihenfolge. **Niklas bestätigt am 16.11.2026 die gemeinsame Messreferenz von 1280 × 800 logischen JavaFX-Szenenpixeln**, ohne OS-Fensterrahmen und einschließlich Bedienelementen/Innenabständen. Hier sind die ersten 30 Vorschauen in fünf Reihen vollständig gleichzeitig sichtbar. Die geometrische Definition entspricht dem Werkzeug aus #32; dessen Anleitung bezeichnet dieselbe Größe noch als Vorschlag und ist beim Nachziehen nach #33 zu aktualisieren. Die Referenzfestlegung ist keine NFA-05-Zeitabnahme. Kleinere Fenster ordnen die Kacheln mit weniger Spalten an und bleiben scrollbar.

Ein Klick wählt ein Foto aus, Doppelklick, Enter oder „Foto öffnen“ öffnen es. Links/rechts wechseln ein Foto, auf/ab eine Reihe; Pos1/Ende gehen zum ersten/letzten Foto. Die Foto-ID bleibt nach Neuladen, Größenwechsel und Rückkehr aus der Einzelansicht ausgewählt. Kacheln zeigen den Titel, ersatzweise den Dateinamen; vollständiger Titel, Dateiname und Beschreibung stehen im Tooltip/zugänglichen Text und in der Einzelansicht. Platzhalter haben auch bei Auswahl dunklen Text auf hellem Hintergrund.

**Reviewkorrektur #33:** Eine Scrollanforderung vor dem ersten Layout bleibt anhand der Foto-ID erhalten. Nach dem Spaltenumbau werden Skin/Zeilenlayout aktualisiert und erst dann die aktuelle Zeilennummer bestimmt. Ein späteres Layout setzt das Ziel nicht auf die frühere Auswahl zurück. Die letzte explizite Scrollanforderung und die weiterhin ausgewählte Foto-ID dürfen verschieden sein; ein Scrollvorgang ändert die Auswahl nicht.

Die wiederverwendeten Reihen laden verkleinerte Bilder im Hintergrund. Erst nach dem Layout starten sichtbare Zellen samt VirtualFlow-Puffer ihre Ladungen; unsichtbare Mess-/Accessibility-Zellen laden keine Bilder. Recycling bricht die alte Ladung ab und entwertet ihre Rückmeldung; geschlossene Galerien ignorieren auch vorgemerkte Ladeaufgaben. Einzelansicht, Bilddienst und Anfragenummern bleiben erhalten. JavaFX erlaubt der Virtualisierung zusätzliche Zellen für Messung und Accessibility; die Gesamtzahl der erzeugten Nodes allein ist deshalb keine geeignete Prüfung der aktiven Bildladungen ([VirtualFlow-Quelle](https://github.com/openjdk/jfx/blob/jfx21/modules/javafx.controls/src/main/java/javafx/scene/control/skin/VirtualFlow.java)).

[Prüfstand und Wiederholung](pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md). Die formale NFA-05-Messung mit Lennarts festem Bildbestand, Messwerkzeug, Referenzrechner und Cold-Cache-Aufbau folgt separat.

## Implementiert

```java
record BildAnzeige(Photo foto, BildStatus status, Optional<Path> datei)

new BildAnzeigeService(BestandSpeicher speicher, BildAblage ablage)
BildAnzeige bildFuer(PhotoId id)
List<BildAnzeige> bilderVon(AlbumId album)
```

Typen liegen in `de.dhbw.framevault.application`. Alle Record-Felder sind nicht null. `datei` ist genau bei VORHANDEN belegt. `foto` ist das unveränderte Domänenobjekt mit ID, Zuordnung, Titel und Beschreibung. Die Liste enthält ausschließlich Fotos des gewählten Albums in gespeicherter Importreihenfolge und verwendet einen einzigen Bestandsabruf.

Der Dienst speichert nie und legt keine Kopien an. Er verwendet ausschließlich `BildAblage.pruefen` und bei VORHANDEN `aufloesen`; keine zweite Dateiprüfung. Die Statuswerte sind VORHANDEN, FEHLT, KEINE_REGULAERE_DATEI und NICHT_LESBAR. Eine unbekannte Foto-ID ergibt `RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN`, ein unbekanntes Album `ALBUM_NICHT_GEFUNDEN` wie im AlbumService. Bestandsladefehler bleiben SpeicherFehler, sie werden nicht als leere Liste oder fehlende Kopie ausgegeben.

Die Dateiprüfung ist eine Momentaufnahme. VORHANDEN bedeutet weder erfolgreich dekodiertes Bild noch geprüfte Inhaltsidentität. Fehler beim späteren JavaFX-Laden gehören weiterhin in die UI.

## UI-Übergabepunkt (Niklas, Teil von #18)

```java
public FrameVaultApp(AlbumService service, BildAnzeigeService bilder, Executor hintergrund)
```

Der Dienst wird an `AlbumNavigation` und deren vorhandenes Zustandsmodell weitergereicht. Die Galerie ruft `bilderVon(AlbumId)` auf; „Foto öffnen“, Doppelklick oder Enter öffnen die Einzelansicht über `bildFuer(PhotoId)`. Dort sind vorheriges/nächstes Foto, erneutes Laden und Rückkehr zum Album möglich. Titel/Beschreibung bleiben außerhalb des Bildbereichs sichtbar, auch bei Ladefehlern; scheitert der Einzelabruf, bleiben die zuletzt gelieferten Metadaten sichtbar.

Dienstaufrufe laufen über den Hintergrund-Executor, Ergebnisse über `Platform.runLater`. Getrennte Anfragenummern entwerten alte Album-/Fotoantworten. `BildVorschau` lädt nur bei VORHANDEN den gelieferten Pfad mit JavaFX im Hintergrund; Vorschauen werden beim Laden verkleinert, die Einzelansicht dekodiert die volle Auflösung. Bei Zellwiederverwendung, Ansichtswechsel und Schließen werden Bildladungen abgebrochen und Listener entfernt. Zusätzlich ignoriert das UI-Lademodell verspätete Bild-/Fehlerantworten. Die UI prüft Dateien nicht erneut und speichert oder entfernt keine Metadaten.

| Fall | Platzhaltertext |
| --- | --- |
| FEHLT | Die Bilddatei fehlt. Der Eintrag bleibt erhalten. |
| KEINE_REGULAERE_DATEI / NICHT_LESBAR | Die Bilddatei kann nicht gelesen werden. Der Eintrag bleibt erhalten. |
| Späterer JavaFX-Lade-/Dekodierfehler | Die Bilddatei kann nicht geladen werden. Der Eintrag bleibt erhalten. |

Hintergrundladen sowie Fortschritt-/Fehlerüberwachung folgen der [JavaFX-21-Image-API](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/image/Image.html).

Der bisherige Konstruktor `FrameVaultApp(AlbumService, Executor)` bleibt für die Metadatenansicht und deren bestehende Tests erhalten; er erzeugt keinen Ersatz-Bilddienst. **Main verwendet jetzt den Dreier-Konstruktor und zeigt die Galerie.**

## Main-Anbindung durch Lennart – implementiert

**Kompatibilität mit Albumformularen (Integration vom 12.11.):** Nach dem Merge von #28 ist main `6b61eb8` mit den Formularen aus #25 in die Galerie übernommen. Beide Navigationskonstruktoren speichern AlbumService und Hintergrund-Executor für dieselben Dialogaufrufe; der Dreier-Konstruktor reicht zusätzlich den Bilddienst weiter. `AlbumNavigationModell.nachAenderungLaden(AlbumId)` bewahrt den achtteiligen Galeriezustand: Alben/ID-Auswahl bleiben erhalten bzw. werden neu geladen, alte Foto-/Bildlisten und Einzelfotozustand werden zurückgesetzt. Übersichtsladen entwertet dabei alte Album-/Fotoanfragen; die Ansicht bereinigt ihre Bildladungen. Gemeinsame JavaFX-Tests prüfen die Formularabläufe über beide App-Konstruktoren und danach Galerie/Einzelansicht. Auf dem tatsächlichen Integrationsstand sind 251 Tests mit JDK 21 und JavaFX-Opt-in erfolgreich, darunter sieben JavaFX-Ausführungen; die historischen Vorbereitungen bleiben eigene Nachweise in TESTING.md.

`Main.Start.init()` bestimmt den Datenordner einmal und verwendet dieselbe Speicherinstanz für beide Dienste. Der bestehende Hintergrund-Executor bleibt erhalten:

```java
Path datenordner = Datenordner.standard();
JsonBestandSpeicher speicher = new JsonBestandSpeicher(datenordner);
alben = new AlbumService(speicher);
bilder = new BildAnzeigeService(speicher, new DateiBildAblage(datenordner));
```

In `start(Stage stage)` erfolgt die Übergabe:

```java
fenster = new FrameVaultApp(alben, bilder, hintergrund);
```

Die Infrastruktur bleibt am Startpunkt; beide Dienste verwenden denselben Speicher und Datenordner. Die UI kennt keine Infrastrukturklassen. `stop()` schließt die Navigation und beendet weiterhin den Executor mit `shutdownNow()`.

## Abnahme nach Main-Anbindung

**12.11.2026, macOS/JDK 21:** Drei echte Main-Prozesse mit isoliertem künstlichem Bestand gestartet. Lennart bestätigt Galerie/Einzelansicht für beide Bilder, fehlende Kopie nach Neustart und anschließenden Dekodierfehler; Texte und Kontrollbild bleiben sichtbar. JSON, Kontrollkopie und externe Originale sind zusätzlich per SHA-256 und Änderungszeit unverändert. Die Fensterautomation konnte das Java-Fenster nicht erfassen; dies ist eine Nutzerbestätigung, keine selbst beobachtete Agenten-Sichtprüfung. [Prüfprotokoll und Grenzen](pruefprotokolle/PL-01_main-anbindung_macOS_2026-11-12.md).

Prüffolge für weitere Plattformen; schnelle Wechsel während laufender Bildladungen wurden hier nicht manuell abgenommen:

1. Einen mit Lennart vorbereiteten, isolierten Testbestand mit mindestens zwei Fotos, eigenen Titeln/Beschreibungen, verwalteten Kopien und externen Originalen verwenden; Testordner über `framevault.home` gemäß [Entwicklungsanleitung](ENTWICKLUNG.md#leeren-bestand-und-ladefehler-getrennt-prüfen) auswählen.
2. Galerie und Einzelansicht prüfen. App schließen, eine verwaltete Kopie aus dem Testbestand entfernen, erneut starten und beide Ansichten öffnen: fehlendes Bild mit obigem Hinweis; Foto-ID, Albumzuordnung, Titel und Beschreibung erhalten, zweites Bild sichtbar, externe Originale unverändert.
3. Im isolierten Bestand eine reguläre Kopie durch nicht dekodierbare Daten ersetzen: Ladefehler-Platzhalter und Metadaten in beiden Ansichten prüfen. Während Bildladungen schnell zwischen Alben bzw. Fotos wechseln und schließen; ältere Bilder/Fehler dürfen die aktuelle Ansicht nicht überschreiben.

Automatisierte Modell- und JavaFX-Fenstertests sind in TESTING.md dokumentiert. Sie ersetzen die gesondert dokumentierte Nutzer-Sichtprüfung und die noch offene NFA-05-Messung nicht.

Joseph muss die hier ergänzte Fehlerart FOTO_NICHT_GEFUNDEN in seinem späteren Import-/Text-PR wiederverwenden. Keine zweite Definition anlegen. Der gemeinsame Schreibkoordinator bleibt bei Tom/Robin; der Anzeigeweg implementiert keine Transaktionen.

## Prüfung und Review

Die Diensttests prüfen Record-Invarianten, Anwendung mit Fakes und echten JSON-/Dateizugriff mit künstlichen PNGs unter `@TempDir`. Die Galerie ergänzt kontrollierte UI-Modelltests und explizit aktivierbare JavaFX-Fenstertests mit temporärem JSON-/Bildbestand. Ergebnis, Befehle und Grenzen stehen in [TESTING.md](../TESTING.md). Die Mac-Sicht-/Neustartprüfung ist oben getrennt belegt; fremdes Review und CI dieses Main-Pakets sowie weitere Plattform-/Qualitätsnachweise stehen aus. Issue #14 bleibt offen.
