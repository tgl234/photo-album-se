# KI-Nachweis: Blackbox-Ableitung und Security-Tests Import (Block 5, Joseph)

[Einstieg und gemeinsame Regeln](../../AI_USAGE.md)

## Kurzangaben

- **Zeitraum:** 25.11.2026
- **Person:** Joseph
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5)
- **Aufgabe / Ziel:** Zwei Blackbox-Verfahren mit Tabellen und Traceability in TESTING.md, Security-Tests für Dateieingaben beim Import (Aufteilung Tom, Chat 24.11.; Projektbeschreibung § 10; Block-5-Folien 12–18 und 31)
- **Auftrag (gekürzt):** „Lies dir den Chat durch, schau dir das Repo an, mach weiter und sag mir, was ich machen muss.“

## Ergebnis

- TESTING.md, Abschnitt „Teststrategie und Blackbox-Ableitung (Block 5)“: Teststufen, Äquivalenzklassen und Grenzwerte für Importdatei (GR-05/06), Kapazität (GR-03), Titel und Beschreibung (GR-10/07), Entscheidungstabelle „Foto hinzufügen“ mit sechs Regeln, Traceability AK → Verfahren → Testmethode, Security-Fälle S1–S6.
- Neue Tests: `ImportSicherheitTest` (9, davon einer nur außerhalb von Windows), `ImportServiceTest$EntscheidungstabelleHinzufuegen` (6), Grenzwerte 20 MiB − 1, Titel 49, Beschreibung 249 und Bestand mit 1.001 Fotos.

## Kritische Bewertung

- Die Tabellen wurden aus den vorhandenen Testmethoden abgeleitet und erst danach um fehlende Fälle ergänzt. Dadurch fielen drei Lücken auf: die Werte knapp unter den Grenzen fehlten, R2 der Entscheidungstabelle prüfte keinen unveränderten Bestand, und 1.001 Fotos waren nicht getestet. Jeder Name in den Tabellen wurde per Skript gegen den Testcode geprüft.
- Die Folien nennen Albumgröße 100 und Titel 100 Zeichen als Beispiel; übernommen wurden die eigenen Werte aus REQUIREMENTS (1.000 Fotos, 50/250 Zeichen, 20 MiB), nicht die Folienwerte.
- **Verworfen:** Metadaten beim Kopieren zu entfernen. Die Kopie soll bytegleich zum Original bleiben (Hashprüfung, GR-11), und ohne KI-Funktion verlässt nichts das Gerät. Der Test S6 prüft deshalb nur, dass eingebettete Texte nicht als Titel oder Beschreibung übernommen werden; die Grenze ist in TESTING genannt.
- Der Steuerzeichen-Fall lässt sich unter Windows nicht als Datei anlegen und wird dort mit `Assumptions.abort` übersprungen statt grün gemeldet. Ausgeführt wird er nur auf Linux und macOS, also in der CI.
- Symbolische Links als Original sind nicht getestet.

## Eigene Prüfung

Siehe TESTING, Abschnitt „Teststrategie und Blackbox-Ableitung“, Ausführung 25.11.2026.
