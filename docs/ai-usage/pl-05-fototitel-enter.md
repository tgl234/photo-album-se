# KI-Nachweis – Fototitel und Enter (#65)

- **Auftrag am 06.12.2026:** Lennarts Vorschlag aus der Mac-Abnahme
  umsetzen. Titel einzeilig, Enter speichert. Die Beschreibung behält
  Zeilenumbrüche, Abbrechen erhält vorhandene Titel.
- **Werkzeug:** OpenAI Codex (GPT-6) für UI-Änderung, Fenstertests
  und Testauswertung.
- **Übernommen:** Enter ruft die vorhandene Speichern-Schaltfläche
  auf und übernimmt damit Validierung, Hintergrundarbeit und
  Schreibsperre. Der Editor ersetzt Zeilenumbrüche bei der Anzeige
  eines alten Titels und beim Einfügen durch Leerzeichen. Auf Toms
  Reviewhinweis gilt dies auch für Tabs. Zwei Fenstertests belegen
  die Eingabe und das bytegleiche Abbrechen bei einem Alttitel.
- **Verworfen:** Zeilenumbrüche im Datenmodell verbieten oder beim
  Einlesen ersetzen. Gespeicherte v1.0-/v1.1-Titel dürfen solche
  Inhalte enthalten. Ein neues Format und eine Migration sind für
  den Bedienfix entbehrlich.
- **Nachweis:** Drei neue JavaFX-Regressionen sowie die bestehenden
  Prüfungen einschließlich Schreibsperre in [TESTING.md](../../TESTING.md).
  Abgleich von #77 und #76 bezieht sich auf den Abnahmestand
  0841121. Nach `v1.1.0` wurde #78 gegen `af3d50e` abgeglichen. Der erneute Windows-Verify und die JavaFX-Fenstertests bei 200 % sind in TESTING belegt.
