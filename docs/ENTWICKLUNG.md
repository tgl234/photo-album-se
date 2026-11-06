# Entwicklung: Bauen, Testen, Starten

Voraussetzung: JDK 21 (z. B. Temurin 21). Maven muss nicht installiert sein, der Wrapper lädt es beim ersten Aufruf.

| Aufgabe | Windows (PowerShell) | macOS / Linux |
| --- | --- | --- |
| Bauen und alle Tests | `.\mvnw.cmd verify` | `./mvnw verify` |
| Anwendung starten | `.\mvnw.cmd javafx:run` | `./mvnw javafx:run` |
| Coverage-Bericht | nach `verify`: `target/site/jacoco/index.html` | ebenso |

Beim ersten Aufruf lädt Maven die Abhängigkeiten herunter, das dauert einige Minuten.

## PL-05: Navigation im Fenster prüfen

Stand 06.11.2026: Es werden ausschließlich flüchtige Testdaten angezeigt. Noch keine Bildvorschauen oder echten Nutzerdaten; die Navigation schreibt keine Dateien.

1. Mit `.\mvnw.cmd javafx:run` (Windows) beziehungsweise `./mvnw javafx:run` (macOS) starten.
2. Die Übersicht zeigt „Urlaub · 2 Fotos“, „Alltag · 1 Foto“ und „Leeres Album · 0 Fotos“. Ohne Auswahl ist „Album öffnen“ deaktiviert.
3. „Urlaub“ auswählen und „Album öffnen“ betätigen. Erwartet: Albumname, Anzahl 2 sowie „Am Strand“ / `strand.jpg` und „In den Bergen“ / `berge.png` mit Beschreibungen.
4. „Zurück zur Übersicht“ betätigen. Die Übersicht erscheint wieder, „Urlaub“ bleibt ausgewählt.
5. „Leeres Album“ per Doppelklick öffnen. Erwartet: 0 Fotos und „Dieses Album enthält noch keine Fotos.“; keine Einträge aus „Urlaub“. Zur Übersicht zurückkehren.
6. „Alltag“ auswählen und Enter drücken. Erwartet: genau `park.jpg` mit „Ohne Titel“, ohne Beschreibung. Erneut zurückkehren und „Urlaub“ öffnen: weiterhin genau dessen zwei Einträge.

Auf beiden Ansichten bleibt „Testdaten – nur zur Ansicht, werden nicht gespeichert.“ sichtbar. Auch nach einem Neustart erscheinen dieselben fest definierten Beispiele; das ist kein Persistenznachweis. Maus- und Tastaturbedienung sowie ein verkleinertes Fenster prüfen. Ausgeführte Prüfungen und Grenzen stehen in [TESTING.md](../TESTING.md).

## Testdaten später ersetzen

`FrameVaultApp.start` übergibt `NavigationTestdaten.alben()` an `AlbumNavigation`. Nur die separate Testdatenklasse enthält die Beispielinhalte. Die Navigation arbeitet mit unveränderlichen, paketinternen Anzeige-Records; sie definiert keinen Anwendungsport und kein Album-/Foto-Domänenmodell. Sobald abgestimmte Dienste im Branch vorliegen, deren Ergebnisse an dieser Stelle anbinden und die Testdatenklasse sowie den Testdatenhinweis entfernen. Keine Testdaten in einen echten Speicher übernehmen. Aufbau: [ARCHITECTURE.md](../ARCHITECTURE.md).

## Paketstruktur

| Paket | Inhalt | Darf abhängen von |
| --- | --- | --- |
| `de.dhbw.framevault.domain` | Album, Foto, Wertobjekte, Geschäftsregeln | nichts (kein JavaFX, keine Dateien, kein JSON) |
| `de.dhbw.framevault.application` | Use Cases, Ports | domain |
| `de.dhbw.framevault.infrastructure` | JSON-Persistenz, Bildkopien | application, domain |
| `de.dhbw.framevault.ui` | JavaFX-Oberfläche | application, domain |
