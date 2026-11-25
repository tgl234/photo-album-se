# KI-Nachweise: PL-02 – Album löschen und AlbumService über den Koordinator

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Testprotokoll](../../TESTING.md)

## Album löschen, Koordinator-Anbindung des AlbumService (Tom, 16.11.2026)

- **Datum:** 16.11.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic)
- **Aufgabe / Ziel:** UC-04 Album löschen; `AlbumService` schreibt nur noch über den `Aenderungskoordinator` (D6); `Main` erzeugt den `DateiAenderungskoordinator` und ruft `beimStartPruefen()` auf; Schreibaktionen der Übersicht bei offenem Journal sperren.
- **Übernommen:** `Bestand.ohneAlbum`, `AlbumService.loeschInfo/loeschen/beimStartPruefen/bearbeitungsZustand`, Rückgabe `AenderungsErgebnis` für Erstellen/Umbenennen, `AenderungsMeldungen` (Texte ≤ 50 Wörter), Button „Löschen …“ mit Bestätigung, Sperrhinweis in der Übersicht, Testhilfen `TestDaten.albumService/wert`.
- **Verworfen / geändert:** **Verworfen:** `erstellen`/`umbenennen` weiter `NamensErgebnis` zurückgeben und Koordinator-Fehler in `SpeicherFehler` umwandeln – dann hätte die Oberfläche „Bereinigung ausstehend“ nicht erkennen und die Sperre nicht anzeigen können; Rückgabe jetzt wie bei Josephs Fototexten `AenderungsErgebnis`. **Geändert:** In der Löschbestätigung ist „Abbrechen“ Standard, damit Enter nicht versehentlich löscht.
- **Eigene Prüfung:** Kompiliert mit `-Werror`; 312 Tests lokal grün (2 JavaFX-Tests ohne Bildschirm übersprungen), darunter Integrationstest mit echtem `DateiAenderungskoordinator` (Kopie und Eintrag weg, Original und anderes Album unverändert, Neustart). Lokal unter Windows `verify` mit 316 Tests grün und manuelle Prüfung im Fenster durch Tom (TESTING.md, 16.11.2026). Review: Lennart.

## Reviewkorrektur nach Lennart (Tom, 16.11.2026)

- **Werkzeug:** Claude (Anthropic)
- **Befunde (Review #35):** offenes Formular blieb trotz Wiederherstellungssperre bedienbar; verspätete Lösch-Antworten konnten nach dem Schließen des Fensters neue Dialoge öffnen; technische Ablehnungsgründe nicht fachlich unterscheidbar; zwei JavaFX-Fenstertests erwarteten den alten Meldungstext.
- **Übernommen:** `AlbumFormularModell.Zustand.gesperrt` (Speichern und Eingabe aus, Abbrechen möglich; auch bei bereits gesperrtem Koordinator), neuer UI-freier `AlbumLoeschAblauf` mit Anfragenummer und `schliessen()`, `AenderungsMeldungen` mit Grund je Ablehnung, Fenstertest-Erwartung nachgeführt.
- **Verworfen / geändert:** **Verworfen:** den Lebenszyklusschutz nur über ein `geschlossen`-Flag in `AlbumNavigation` lösen – nicht ohne JavaFX testbar; stattdessen eigener Ablauf mit Regressionstests für verspätete Hintergrund- und FX-Antworten.
- **Eigene Prüfung:** `javac -Werror`, 324 Tests grün (4 JavaFX-Fenstertests ohne Opt-in übersprungen); die korrigierte Fenstererwartung ist nur kompiliert, der JavaFX-Lauf erfolgt in der Review.


## Sperrlücke bei unklarem Speicherzustand (Tom, 25.11.2026)

- **Werkzeug:** Claude (Anthropic)
- **Befund (#59, von Lennart bestätigt):** Wirft das Laden vor einer Albumänderung `SpeicherFehler.Art.UNKLARER_ZUSTAND`, zeigte das Albumformular zwar den Hinweis, blieb aber bedienbar, und `AlbumService.bearbeitungsZustand()` blieb `BEREIT`.
- **Übernommen:** `AlbumService` setzt bei `UNKLARER_ZUSTAND` aus `ausfuehren` und `loeschInfo` den Zustand `WIEDERHERSTELLUNG_ERFORDERLICH` und gibt die Ausnahme unverändert weiter; `AlbumFormularModell` übersetzt diesen Fehler in einen gesperrten Zustand mit der Meldung „Wiederherstellung erforderlich“, wie der Fototextpfad aus #55. Die Übersicht sperrt danach über den bestehenden Dienstzustand.
- **Verworfen / geändert:** **Verworfen:** die Sperre nur im Formular setzen – dann wäre die Übersicht nach dem Schließen wieder frei gewesen. **Verworfen:** jeden `SpeicherFehler` sperren lassen – ein gewöhnlicher Lese- oder Schreibfehler lässt den alten Zustand nachweislich erhalten und erlaubt einen neuen Versuch.
- **Reviewkorrektur (Lennart, #60):** Die Sperre wirkte nur im angezeigten Dienstzustand; nach Rückkehr der JSON-Datei schrieben Album- und Importdienst über denselben Koordinator weiter. **Übernommen:** Sperre im gemeinsamen Koordinator (`unklarenZustandMelden()`, auch beim eigenen Laden in `ausfuehren`), gemeldet von Löschabfrage und Importvorprüfung; Regressionstest mit wieder lesbarer JSON für drei Auslöser. **Verworfen:** die Sperre im `AlbumService` vor jedem Aufruf prüfen – das hätte den Importdienst nicht erfasst. Zweites Nachreview: Ladefehler `UNKLARER_ZUSTAND` mitten im Mehrfachimport ergibt jetzt den Abbruch `WIEDERHERSTELLUNG_ERFORDERLICH` statt `BESTAND_NICHT_LESBAR`; gewöhnliche Lesefehler bleiben unverändert.
- **Eigene Prüfung:** Hauptquellen von `application`, `domain`, `infrastructure` (mit Jackson) und Formularmodell lokal mit `javac -Werror -Xlint:all` kompiliert; die neuen Fälle (Dienst sperrt, Löschabfrage sperrt, anderer Ladefehler sperrt nicht, Formular und neues Formular gesperrt, kein zweiter Dienstaufruf) mit einem lokalen Prüfprogramm ohne JUnit nachvollzogen. Maven ist in der KI-Umgebung nicht erreichbar; die JUnit-Tests einschließlich des Integrationstests mit echter JSON-Datei laufen in der CI und beim Review.
