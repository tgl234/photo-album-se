# PL-01 – Vorbereitung der Anzeigeperformance

16.11.2026 · Lennart · Teil von #14 · Ausgangspunkt `667f571`, Branch `feature/pl-01-anzeigeperformance`. [Gemeinsame Regeln](../../AI_USAGE.md).

## Auftrag und Promptfassung 1

Werkzeug: Codex; genaue Modellversion nicht separat ermittelt. Lokale Code-/Dateiprüfung, Java/Maven/JUnit/JavaFX, Shell/Git/GitHub-CLI und offizielle JavaFX-Dokumentation. Keine zusätzlichen Skills oder Bibliotheken; keine Subagenten.

Auftrag im Arbeitschat, gekürzt: Nach Main-Anbindung konkreten NFA-05-Plan erstellen und benötigte Fragen an Niklas formulieren. Nutzer gibt anschließend Niklas’ Antwort weiter: Niklas übernimmt Kachelgalerie und Windows-Abgleich; Lennart kann gemeinsamen Bildbestand, Messwerkzeug und Mac-Messung vorbereiten. Erste 30 Bilder vollständig und ohne Scrollen; Platzhalter oder nur vorgeladene Bilder zählen nicht. Referenzvorschlag 1280×800 logische Inhaltspixel, 6×5 Kacheln noch zu prüfen. Niklas meldet AK-IMG-01/Neustart auf Windows und übernimmt den schwachen Auswahlkontrast.

Umgesetzt wird ausschließlich diese Vorbereitung im eigenen Worktree. Produktive Galerie, Import-/Koordinatorcode, Requirements und Hauptcheckout bleiben außerhalb dieses Pakets. Niklas’ Rückmeldung wird als solche dokumentiert, nicht als eigene Windows-Prüfung oder bereits fertige neue Galerie. Es wurden keine Teamnachrichten versandt.

## Ergebnis, Prüfung und begründet verworfener Ansatz

- Testwerkzeug erzeugt genau 1.000 unterschiedliche künstliche JPEG-/PNG-Bilder samt externen Originalen, verwalteten Kopien, echtem JSON und Hashmanifest; gemeinsames ZIP für Windows/Mac. Keine Binärdaten im Git-Commit und keine automatischen Produktions-Beispieldaten.
- Jede Messung erhält eine frische JVM über die unveränderte `Main.Start`-Verdrahtung. Start ist der vorhandene Öffnungs-Handler, Sichtende benötigt die ersten 30 richtigen Dateipfade, vollständige Geometrie und tatsächlichen Bildschirminhalt. Diagnose und zehnteilige Abnahme sind getrennt; geänderte Dateien verhindern Erfolg.
- **Verworfen:** Zeitende nur bei `Image.progress == 1`, geometrischen Knoten oder einem Scene-Snapshot. Diese Werte belegen keinen Bildschirminhalt. Ebenso kein Vorladen aller Bilder als vermeintliche Erfüllung von „30 sichtbar“.
- **Überarbeitet nach tatsächlichem Fehllauf:** Der Prototyp v1 verglich exakte RGB-Werte mit kleiner Toleranz. Die echte Bildschirmkalibrierung scheiterte trotz 30 geometrisch sichtbarer Bilder; beobachtete maximale Kanalabweichung rund 0,361. Die Ursache im Bildschirm-/Renderpfad wurde nicht abschließend bestimmt. Ein bloßes Vergrößern der Farbtoleranz wurde zugunsten eindeutig kodierter RGB-Reihenfolgen verworfen. Bestand v2 trägt je Bild vier Basis-6-Marken; diese Erkennung besteht auf dem geprüften Mac. Alte v1-Artefakte/Fehllogs bleiben lokale historische Prüfarbeitsdateien und werden nicht als gemeinsamer Bestand angeboten.
- Codeprüfung: Ungeclippte `ImageView.layoutBounds` verwenden; bereits zugeschnittene `boundsInLocal` könnten einen Ausschnitt fälschlich als vollständiges Foto zählen. Reale Clipping-/Versteckt-/Außerhalb-/Platzhalter-/Falsches-Bild-Fälle prüfen dies. Eine künstliche 30er-Testansicht dient ausschließlich der Werkzeugkalibrierung; keine zweite Produktionsgalerie und kein Performance-Nachweis.

## Tatsächlich ausgeführte Prüfungen

Mac: macOS 26.6.2 (25G83), arm64, Apple M4, 16 GiB RAM, JetBrains JDK 21.0.8, Maven 3.9.11, JavaFX 21.0.6. JAVA_HOME nur prozesslokal. Der erste Sandbox-Test der Bildgenerierung brach nativ mit Exit 134 ab; Desktoptests anschließend mit entsprechendem Desktop-/Native-Cachezugriff.

Früher Opt-in-Verify: 295 erfolgreich, ein explizites Generator-/Serienwerkzeug übersprungen. Ein weiterer Verify scheiterte vor Testausführung an doppelten generierten `* 2.class`-Dateien. Buildausgaben separat unter `target/nfa05-pruefung/build-sicherung/` erhalten und frisch kompiliert; keine Quellen oder Prüfdaten gelöscht. Die anschließende v1-Bildschirmkalibrierung scheiterte, Farbdiagnosen folgten; diese Fehlläufe sind keine bestandenen Prüfungen. Nach v2-Überarbeitung sieben gezielte JavaFX-Werkzeugprüfungen einschließlich echter Bildschirmaufnahme erfolgreich.

Gemeinsamer Bestand v2 mit 1.000 Bildern erzeugt, vollständig geprüft und als ZIP archiviert (109,19 MiB). Manifest-/Archiv-Hashes in docs/NFA-05.md. Erste v2-Diagnose ohne Fokus ungültig; ein weiterer vollständiger Lauf mit Bildschirmtest scheiterte ebenfalls nur an dessen fehlendem Fensterfokus. Kein Erfolg daraus abgeleitet. Nach Nutzerbereitschaft Diagnose mit angebotenem Fokus: echter Main.Start, maximal fünf sichtbare Bilder, `30_BILDER_NICHT_SICHTBAR`, `nfa05Erfuellt: false`, voller Bestand unverändert; Ende 10:46:26 Europe/Berlin.

Abschließender regulärer Verify mit JavaFX und getrennten Forks: **295 erfolgreich, 0 Fehler/Fehlschläge, zwei explizite Opt-ins übersprungen** (Generator-/Serienwerkzeug, gesonderte Bildschirmkalibrierung), 21,868 s, Ende **10:47:48 Europe/Berlin**. Die Bildschirmkalibrierung bestand separat mit sieben Ausführungen; sie wird nicht als im letzten Verify ausgeführt ausgegeben. Surefire-XML-Summe bestätigt. Details und alle fehlgeschlagenen Versuche in TESTING.md. Danach ausschließlich Dokumentation ergänzt.

## Grenzen und Entscheidung

Vorbereitung separat reviewbar veröffentlichen, Kennzeichnung `ai-assisted`, fremdes Review und CI erforderlich. Keine eigenmächtigen Merges oder Issue-Schließung. Vollständige Mac-/Windows-NFA-05-Serie erst nach Kachelgalerie, Referenzabstimmung, geprüftem gemeinsamen Bestand und dokumentierten Rechner-/Commitbedingungen. Die bisherige Liste liefert keinen NFA-05-Erfolg. Details, Befehle und Messgrenzen: [NFA-05](../NFA-05.md), [TESTING](../../TESTING.md).
