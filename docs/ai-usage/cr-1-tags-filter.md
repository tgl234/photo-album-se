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
