# KI-Nachweis – CR-1 JavaFX (Niklas)

- **Auftrag, 03.12.2026:** CR-1-Oberfläche mit den in #72 angekündigten
  Diensten vorbereiten. Lennarts Befund zur Wiederverwendung einer fehlenden
  oder ersetzten Kopie auf Windows gegenprüfen.
- **Werkzeug:** OpenAI Codex (GPT-6) für Codeabgleich, Implementierung,
  Regressionstests und Auswertung der Maven- und JavaFX-Ergebnisse.
- **Übernommen:** Vorhandene Galerie und Einzelansicht für „Nicht zugeordnete
  Fotos“ verwenden. Die Zielauswahl reicht nur Foto-ID und Album-ID an den
  Dienst. Bestätigungsdialoge und D6-Schreibsperre nutzen die bestehenden
  Abläufe. Der Importbericht benennt eine Zuordnung ohne zusätzliche Kopie.
- **Verworfen:** Ein künstliches „Album“ für nicht zugeordnete Fotos hätte
  eine fachlich ungültige Album-ID und irreführende Importaktionen mitgebracht.
  Die Ansicht verwendet stattdessen eine eigene Bestandsabfrage und die
  vorhandene Kachelgalerie.
- **Prüfung:** Windows-Standard-Verify und separater Fensterlauf bei 200 %
  in [TESTING.md](../../TESTING.md). Der erste Fensterlauf fand eine geänderte
  Tab-Reihenfolge in der Albumübersicht. Nach Verschieben der neuen Aktion
  vor „Aktualisieren“ lief die Wiederholung grün. Die Tag-/Filteranbindung
  folgt mit dem gemeinsamen Dienstvertrag.
- **Separater Befund zu #72:** Beide Fälle wurden auf 6f27f70 mit temporären
  PNGs und echter Persistenz reproduziert. Ein lokaler Fixentwurf prüft die
  ausgewählte Bildkopie unter der Schreibsperre. Er liegt außerhalb des
  UI-Diffs und belegt keine Korrektur auf GitHub.


## Integration nach dem Merge von #72

- `1745858` liefert die produktive Kopienprüfung. Der UI-Entwurf
  wurde auf diesen Stand übertragen und nutzt dessen Ablehnungsgrund
  `VERWALTETE_KOPIE_UNBRAUCHBAR`.
- Zwei Fensterfälle prüfen den Bericht über den echten Importdienst mit
  kontrolliertem Kopienprüf-Port. Bei intakter Kopie erscheint der Hinweis
  auf die neue Zuordnung ohne zusätzliche Kopie. Bei unbrauchbarer
  Kopie bleibt das Zielalbum leer und der Grund erscheint im Bericht.
  Die reale Prüfung fehlender und ersetzter Dateien ist im vorhandenen
  `Cr1ZuordnungIntegrationTest` abgedeckt.

## Tag- und Filteranbindung gegen #70

- `16b82cf` stellt die Tag-Dienste und den Fallvergleich bereit. Tag
  hinzufügen und entfernen laufen über den bestehenden Schreibablauf
  mit der D6-Sperre. Die Oberfläche verwendet die fachlichen
  Rückmeldungen zu ungültigen oder schon vergebenen Tags.
- Der Filter verwendet Josephs `TagFilter` auf dem vorhandenen
  Galeriesnapshot. Eine zweite Bestandsabfrage und eine eigene
  Normalisierung der Eingabe wurden verworfen. Auswahl, Trefferzahl
  und Wechsel zum nächsten Foto basieren auf derselben gefilterten
  Reihenfolge.
- Die JavaFX-Regressionen prüfen Speicherung und Entfernen eines Tags,
  Ablehnung eines gleichbedeutenden Tags, Treffer, Nulltreffer,
  Rücksetzen und bytegleichen Bestand nach einem Filterwechsel.

## Abgleich für den Pull Request

- Den UI-Diff auf `94a5422` übertragen, einschließlich des gemergten
  Vergleichs für das große ẞ aus #70. Ein zusätzlicher Filterdurchlauf
  prüft den Fall in der Galerie. Die Nachweise von #70 und #72 blieben
  vollständig erhalten.
- Standard-Verify und JavaFX bei 200 % auf der neuen Basis wiederholt.
  Ergebnisse und Abnahmegrenzen stehen in [TESTING.md](../../TESTING.md).

## Rückmeldung zum Ansichtswechsel beim Import, 05.12.2026

- Lennarts Review #74 reproduzierte eine offene Detailansicht mit
  veralteter Aktion zum endgültigen Löschen. Die Windows-Gegenprobe
  bestätigt auch die veraltete Galerie.
- Der Abgleich übernimmt die Foto-IDs aus bestätigten
  Import-Zuordnungen. Er lädt nur dann erneut, wenn die Ansicht noch
  auf ihre Bestandsantwort wartet. Ein generelles Neuladen nach jedem
  Import wurde verworfen, weil andere offene Ansichten erhalten
  bleiben sollen.
- Die JavaFX-Regression verzögert den Import vor der Dienstmethode
  und verwendet danach echte PNG-Dateien, JSON und den
  Dateiänderungskoordinator. Die beiden Fälle wechseln während des
  Imports in die Galerie oder zusätzlich ins betroffene Fotodetail.
