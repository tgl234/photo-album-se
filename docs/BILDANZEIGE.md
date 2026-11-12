# Bildanzeige – Vertrag und Übergabe

Stand: 10.11.2026 · Lennart/Niklas · Bezug #14/#18, UC-02/06, FA-01/06, GR-13, AK-IMG-01.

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

**Kompilierbarer Zwischenstand:** Der bisherige Konstruktor `FrameVaultApp(AlbumService, Executor)` bleibt für den aktuellen Main-Aufruf erhalten und zeigt weiterhin ausschließlich die bisherige Metadatenansicht über `AlbumService.fotosVon`. Er erzeugt keinen Ersatz-Bilddienst. **Der normale Anwendungsstart zeigt die Galerie erst nach Lennarts Main-Anbindung.**

## Main-Anbindung durch Lennart – noch offen

**Kompatibilität mit Albumformularen (Integration vom 12.11.):** Nach dem Merge von #28 ist main `6b61eb8` mit den Formularen aus #25 in die Galerie übernommen. Beide Navigationskonstruktoren speichern AlbumService und Hintergrund-Executor für dieselben Dialogaufrufe; der Dreier-Konstruktor reicht zusätzlich den Bilddienst weiter. `AlbumNavigationModell.nachAenderungLaden(AlbumId)` bewahrt den achtteiligen Galeriezustand: Alben/ID-Auswahl bleiben erhalten bzw. werden neu geladen, alte Foto-/Bildlisten und Einzelfotozustand werden zurückgesetzt. Übersichtsladen entwertet dabei alte Album-/Fotoanfragen; die Ansicht bereinigt ihre Bildladungen. Gemeinsame JavaFX-Tests prüfen die Formularabläufe über beide App-Konstruktoren und danach Galerie/Einzelansicht. Auf dem tatsächlichen Integrationsstand sind 251 Tests mit JDK 21 und JavaFX-Opt-in erfolgreich, darunter sieben JavaFX-Ausführungen; die historischen Vorbereitungen bleiben eigene Nachweise in TESTING.md.

In `Main.java` die Imports `java.nio.file.Path`, `de.dhbw.framevault.application.BildAnzeigeService` und `de.dhbw.framevault.infrastructure.DateiBildAblage` sowie in `Main.Start` das Feld `private BildAnzeigeService bilder;` ergänzen. In `init()` die bisherige AlbumService-Erzeugung durch diesen Block ersetzen; der bestehende Executor wird weiterhin verwendet:

```java
Path datenordner = Datenordner.standard();
JsonBestandSpeicher speicher = new JsonBestandSpeicher(datenordner);
alben = new AlbumService(speicher);
bilder = new BildAnzeigeService(speicher, new DateiBildAblage(datenordner));
```

In `start(Stage stage)` lautet der App-Aufruf anschließend:

```java
fenster = new FrameVaultApp(alben, bilder, hintergrund);
```

Die Infrastruktur bleibt am Startpunkt; beide Dienste verwenden denselben Speicher und Datenordner. Die UI kennt keine Infrastrukturklassen. Main wird durch Niklas' Galerieänderung nicht geändert.

## Gemeinsame Abnahme nach Main-Anbindung – noch nicht ausgeführt

1. Einen mit Lennart vorbereiteten, isolierten Testbestand mit mindestens zwei Fotos, eigenen Titeln/Beschreibungen, verwalteten Kopien und externen Originalen verwenden; Testordner über `framevault.home` gemäß [Entwicklungsanleitung](ENTWICKLUNG.md#leeren-bestand-und-ladefehler-getrennt-prüfen) auswählen.
2. Galerie und Einzelansicht prüfen. App schließen, eine verwaltete Kopie aus dem Testbestand entfernen, erneut starten und beide Ansichten öffnen: fehlendes Bild mit obigem Hinweis; Foto-ID, Albumzuordnung, Titel und Beschreibung erhalten, zweites Bild sichtbar, externe Originale unverändert.
3. Im isolierten Bestand eine reguläre Kopie durch nicht dekodierbare Daten ersetzen: Ladefehler-Platzhalter und Metadaten in beiden Ansichten prüfen. Während Bildladungen schnell zwischen Alben bzw. Fotos wechseln und schließen; ältere Bilder/Fehler dürfen die aktuelle Ansicht nicht überschreiben.

Automatisierte Modell- und JavaFX-Fenstertests sind in TESTING.md dokumentiert. Sie ersetzen diese gemeinsame Sicht-/Neustartabnahme von AK-IMG-01 und die NFA-05-Messung nicht.

Joseph muss die hier ergänzte Fehlerart FOTO_NICHT_GEFUNDEN in seinem späteren Import-/Text-PR wiederverwenden. Keine zweite Definition anlegen. Der gemeinsame Schreibkoordinator bleibt bei Tom/Robin; der Anzeigeweg implementiert keine Transaktionen.

## Prüfung und Review

Die Diensttests prüfen Record-Invarianten, Anwendung mit Fakes und echten JSON-/Dateizugriff mit künstlichen PNGs unter `@TempDir`. Die Galerie ergänzt kontrollierte UI-Modelltests und explizit aktivierbare JavaFX-Fenstertests mit temporärem JSON-/Bildbestand. Ergebnis, Befehle und Grenzen stehen in [TESTING.md](../TESTING.md). Lennarts Review der UI-Anbindung und die gemeinsame Main-/Neustartabnahme stehen aus. Issue #14 bleibt bis zu diesen und den weiteren dortigen Nachweisen offen.
