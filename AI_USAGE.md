# AI_USAGE – Einsatz von KI im Projekt FrameVault

Pro Fall: Werkzeug, Ziel, was übernommen und was verworfen wurde, wie wir geprüft haben. Prompts und Ergebnisse werden nicht blind übernommen; jede Änderung läuft über PR, Review und CI.

## Nachweise pro Arbeitspaket

Die Nachweise liegen unter [docs/ai-usage/](docs/ai-usage/).
Die [Übersicht und historische Zuordnung](docs/ai-usage/README.md) führt zu
den einzelnen Dateien. Dieser Einstieg bleibt bestehen; neue Nachweise
werden direkt im zugehörigen PR in der Datei des Arbeitspakets gepflegt.
Es gibt keine zentrale fortlaufende Nummerierung mehr.

## Gemeinsame Regeln

- Pro Arbeitspaket eine beschreibend benannte Markdown-Datei verwenden.
  Weitere Schritte oder Promptfassungen desselben Pakets als datierte,
  beschreibende Abschnitte ergänzen. Namen, Datum und vorhandene Zuordnungen erhalten.
- Aufgabe und Ziel, Werkzeug/Modell soweit bekannt, verwendeten Prompt/Skill
  und dessen Fassung, übernommene Ergebnisse, Änderungen oder begründet
  verworfene Vorschläge sowie die eigene kritische Bewertung dokumentieren.
- Tatsächlich ausgeführte Prüfungen mit Umgebung und Ergebnis nennen.
  Fehlgeschlagene Versuche, Grenzen und offene Prüfungen kenntlich machen;
  keine Tests, menschlichen Reviews oder Freigaben aus anderen Ständen ableiten.
- Historische Angaben bleiben als solche erkennbar. Fehlende Angaben nicht
  nachträglich erfinden; zusätzliche Belege beim betreffenden Nachweis ergänzen.
- Verweise auf konkrete Dateien oder beschreibende Abschnitte setzen,
  statt Nummern aus einer zentralen Tabelle zu verwenden. Relative Links
  vom Speicherort der jeweiligen Datei aus prüfen.
- Änderungen am Nachweis gehören in denselben PR wie die zugehörige Arbeit.
  `ai-assisted`, fremdes Review, aufgelöste Review-Threads und grüne CI bleiben
  Teil des Teamprozesses; nach einem weiteren Push ist eine erneute Freigabe nötig.

Die Verantwortung bleibt beim Team. Die Kursvorgaben zu Umfang, kritischer
Bewertung und begründeten Entscheidungen gelten weiterhin; diese Umstellung
ändert nur die Ablage und Nachvollziehbarkeit.
