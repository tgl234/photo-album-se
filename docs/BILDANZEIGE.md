# Bildanzeige – Vertrag und Übergabe

Stand: 09.11.2026 · Lennart · Bezug #14, UC-02/06, FA-01/06, GR-13, AK-IMG-01.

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

## Noch offene UI-Anbindung

`FrameVaultApp` hat derzeit den Konstruktor `(AlbumService, Executor)`; `AlbumNavigation`/`AlbumNavigationModell` verwenden `AlbumService.fotosVon`. Ein Übergabepunkt für BildAnzeigeService ist noch nicht vorhanden. Deshalb enthält dieses Paket keine ungenutzte Instanz in Main und keine parallele Galerie.

- **Niklas:** Übergabepunkt für den Dienst bereitstellen, Album-/Fotoansicht auf BildAnzeige anbinden. Dienstaufrufe im Hintergrund, Ergebnis auf dem JavaFX-Thread; vorhandenen Schutz gegen verspätete Antworten erhalten. Bei FEHLT Platzhalter mit „Die Bilddatei fehlt. Der Eintrag bleibt erhalten.“; bei den beiden anderen Fehlerstatus verständlicher Lesehinweis. Auch bei spätem Image.isError()/Ladefehler Platzhalter und Hinweis statt Absturz. Kein automatisches Entfernen oder Speichern von Einträgen.
- **Lennart, sobald Übergabepunkt vorhanden:** In `Main.Start.init` Datenordner einmal bestimmen, denselben JsonBestandSpeicher für AlbumService und BildAnzeigeService verwenden und DateiBildAblage mit demselben Datenordner erstellen. Dienst im Startpunkt an den vereinbarten UI-Konstruktor übergeben. Die UI kennt keine Infrastrukturklassen.
- **Gemeinsame Abnahme:** Nach UI-/Importintegration eine Anwendungskopie im getrennten Testbestand entfernen; Album- und Fotoansicht einschließlich App-Neustart prüfen. Metadaten/Originale bleiben erhalten, andere Bilder sichtbar. Das ist noch offen; der automatisierte Neuladetest ersetzt keine sichtbare Platzhalterabnahme.

Joseph muss die hier ergänzte Fehlerart FOTO_NICHT_GEFUNDEN in seinem späteren Import-/Text-PR wiederverwenden. Keine zweite Definition anlegen. Der gemeinsame Schreibkoordinator bleibt bei Tom/Robin; der Anzeigeweg implementiert keine Transaktionen.

## Prüfung und Review

Drei neue Testklassen prüfen Record-Invarianten, Anwendung mit Fakes und echten JSON-/Dateizugriff mit künstlichen PNGs unter `@TempDir`. Ergebnis und Grenzen stehen in [TESTING.md](../TESTING.md). Review des Dienstpakets durch Niklas oder Joseph; Lennart reviewed anschließend die UI-Anbindung. Issue #14 bleibt bis zum sichtbaren Platzhalter- und weiteren dortigen Nachweisen offen.
