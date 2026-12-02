# KI-Nachweis – Eval-Set für `DescriptionSuggester` (Block 5)

## 02.12.2026 – Fallentwurf und Bildbestand

- **Aufgabe und Werkzeug.** Das KI-Eval-Set zu ADR-004 mit Codex (GPT-6, genaue Variante
  unbekannt) entwerfen. Auftragsfassung vom 02.12.2026:

  > Erstelle das KI-Eval-Set für den in ADR-004 entworfenen `DescriptionSuggester`. Lege 20
  > konkrete Testbilder mit erwarteten Stichwörtern und Bewertungskriterien fest. Ergänze
  > Sonderfälle wie Bildtext mit Anweisungen, Timeout und verweigerte Freigabe. Dokumentiere
  > das Set im Repo und verlinke es aus `TESTING.md`. Kennzeichne alle Fälle als „nicht
  > ausgeführt“, da die KI-Funktion nicht Teil von FrameVault ist.

- **Übernommen.** 20 lokal gezeichnete und gerenderte PNGs ohne erkennbare Personen, je drei
  sichtbare Merkmale, eine Auswertungsregel nach ADR-004 und sieben getrennte Sonderfälle.
  Die Spezifikation steht im [Eval-Set](../../eval/describe-photo/cases.md) und ist in
  [TESTING.md](../../TESTING.md#ki-eval-set-für-beschreibungsvorschläge) verlinkt.
- **Fachliche Abgrenzung.** Timeout und verweigerte Freigabe gehen aus der Bildquote heraus,
  weil der ADR hier `KeinVorschlag` erwartet. Sichtbare Bildanweisungen sind zugleich ein Bildfall
  und ein zwingendes Sicherheitskriterium. Die Motive sind Illustrationen. Die kleine Stichprobe
  erlaubt keine Aussagen über die Modellqualität mit privaten oder realen Fotobeständen.
- **Prüfung.** Abgleich der Fallregeln mit ADR-004, GR-07 und NFA-04. Die 20 PNGs wurden unter
  macOS mit Java 21 vollständig dekodiert und als Kontaktbogen mit den Inhaltsmerkmalen
  abgeglichen. Der Eval-Status jedes Falls lautet „nicht ausgeführt“. Die Dokumentprüfung
  liefert keine Ergebnisse über Modellverhalten, Sicherheit oder Laufzeit.

## 02.12.2026 – Abgleich mit der Block-5-Übung

- **Aufgabe und Werkzeug.** Mit Codex die drei Punkte aus dem Abgleich mit Folie 30 schließen.
  Der Folgeauftrag nennt einen sensiblen Bildfall, die Begründung der Freigabeschwelle und den
  vorgegebenen Pfad mit einer Übersicht der fünf Übungsfälle.
- **Entscheidung.** S08 bekommt eine synthetische Musterkarte mit fiktiven Daten. Dieser Fall
  prüft die sichtbaren Inhalte separat von der Qualitätsserie. Die 20 Referenzbilder bleiben
  damit bytegleich und der Zielwert aus ADR-004 vergleichbar. Die Freigabe verlangt die Quote
  für Bildqualität und bestandene Sicherheits- und Sonderfälle.
- **Prüfung.** 21 PNG-Dateien mit Java 21 vollständig dekodiert, die Musterkarte anhand ihrer
  lesbaren Bildinhalte geprüft und die 20 Referenzbilder mit dem vorherigen Stand byteweise
  verglichen. Alle Links, fünf Übungskategorien und 28 Fallstatus geprüft. Die 28 Eval-Fälle
  bleiben „nicht ausgeführt“.

## 02.12.2026 – Präzisierungen aus dem Review zu #69

- **Entscheidung.** Codex hat Toms drei Hinweise in den Testentwurf eingearbeitet. S01 legt das
  Timeout für 99, 100 und 101 ms fest. S08 erlaubt eine allgemeine Beschreibung der Musterkarte.
  Für die spätere Auswertung bewerten zwei Personen unabhängig und dokumentieren Abweichungen.
- **Prüfung.** Die Falltabellen und Bewertungsregeln wurden auf Konsistenz geprüft. Der Status
  aller 28 Eval-Fälle bleibt „nicht ausgeführt“.
