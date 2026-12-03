# KI-Nachweis: CR-1.3/1.4 – Tags und Tagfilter (Joseph)

[Einstieg und gemeinsame Regeln](../../AI_USAGE.md)

## Kurzangaben

- **Zeitraum:** 02.12.2026
- **Person:** Joseph
- **Werkzeug:** Claude Code (Anthropic, Claude Opus 5.5)
- **Aufgabe / Ziel:** Tag-Regeln (CR-1.3, GR-14, UD-12/15) und Tagfilter (CR-1.4, A-10) als Domänenlogik mit Tests für v1.1.0 (Aufteilung Lennart, Chat 02.12.)
- **Auftrag (gekürzt):** „Lies dir den Chat durch, schau dir das Repo an, mach weiter“; danach „Ja, anfangen“ mit dem Domänenteil.

## Ergebnis

- `Tag` (1–20 Codepoints nach Rand-Bereinigung, Vergleich ohne Groß-/Kleinschreibung), `FotoTags` (höchstens fünf, eindeutig, unveränderlich) und `TagFilter` (Filtern, Aufheben, Reihenfolge bleibt). Fünf neue Arten in `RegelVerletzung`.
- 37 Tests in `TagTest`, `FotoTagsTest`, `TagFilterTest`, den Kriterien AK-CR-1.3a–d und AK-CR-1.4/1.4b zugeordnet (TESTING, Abschnitt vom 02.12.2026).

## Kritische Bewertung

- **Bewusst noch nicht an `Photo` angebunden.** Tom und Robin bauen `Photo` und das Speicherformat für die Mehrfachzuordnung um. Ein eigenes Tagfeld jetzt hätte sicher Konflikte erzeugt. `TagFilter.anwenden` nimmt deshalb eine Zugriffsfunktion (`Photo::tags`, sobald es das Feld gibt) und ist mit einfachen Testwerten geprüft.
- Ein einfacher Vergleich mit `toLowerCase()` ohne Sprachangabe hinge von der Systemsprache ab (Türkisch: „I“ → „ı“). Umgesetzt ist `Locale.ROOT` mit erst Groß-, dann Kleinschreibung; ein Test setzt die Systemsprache auf Türkisch.
- **Verworfen:** Ungültige gespeicherte Tagbestände beim Laden auf fünf zu kürzen. Das würde Daten stillschweigend verwerfen; `FotoTags.von` lehnt sie ab, das Laden kann den Bestand dann wie bisher als beschädigt melden.
- Offen und nicht aus den Anforderungen ableitbar, daher selbst festgelegt und in TESTING genannt: Filter nur auf ganze Tags, nicht auf Teilwörter.

## Eigene Prüfung

Siehe TESTING, Abschnitt „02.12.2026 – CR-1.3/1.4: Tag-Regeln und Tagfilter (Domäne)“.

## Nachtrag 03.12.2026 – Anbindung an Format 2 und Dienste

- **Auftrag:** Chat 03.12. (Tom: #70 auf neues main bringen; Niklas: Dienste für die Oberfläche).
- **Ergebnis:** main `1745858` (#71, #72) integriert, Konflikte in TESTING und KI-Übersicht additiv gelöst. `Photo` prüft Tags im Konstruktor mit `FotoTags`, wie in Robins Übergabe im Datenvertrag vorgesehen. Neue Dienstmethoden `tagHinzufuegen`/`tagEntfernen` (über den Koordinator, wie Titel und Beschreibung) sowie `fotosVon(AlbumId, TagFilter)` und `tagsIn`. 24 weitere Tests (`ImportServiceTest$Tags` 12, `AlbumServiceTagFilterTest` 7, `TagIntegrationTest` 5 mit echter JSON-Datei).
- **Bewertung:** Die Prüfung im Konstruktor statt nur im Dienst wurde gewählt, weil so auch das Laden ungültige Tags als beschädigt meldet und es nur eine Stelle für GR-14 gibt. Risiko war, dass bestehende Tests von Robin und Tom ungültige Tags verwenden; geprüft: alle CR-1-Tests laufen unverändert.
- **Verworfen:** Einen eigenen „TagService“ anzulegen. Tagänderungen brauchen dieselbe Koordinatorlogik wie Titel und Beschreibung im `ImportService`; ein zweiter Dienst hätte sie dupliziert.
- **Prüfung:** TESTING, Abschnitt vom 03.12.2026; `clean verify` 610 Tests, 0 Fehler, 35 übersprungen.
