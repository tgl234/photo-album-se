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

## 16.11.2026 – Nachzug nach #33 und bestätigte Teamreferenz

**Auftrag / Promptfassung 2 (gekürzt):** Übergabe „NFA-05 / PR #32“ aus dem Koordinationschat ausführlich lesen und umsetzen: nach tatsächlichem #33-Merge main in denselben #32-Branch übernehmen, lokale AGENTS sichern/erhalten, TESTING additiv lösen, bestätigte Referenz statt Vorschlag dokumentieren, tatsächlich ausgeführte Prüfungen nachführen, klein committen/pushen und Niklas erneut um Review bitten. Keine neue Performance-/Programmieraufgabe, keine NFA-05-Erfüllung und kein eigenmächtiger PR-Merge. Der ursprüngliche Eintrag oben bleibt der historische Nachweis von `45f0895`.

GitHub-Stand vor der Umsetzung direkt gelesen: #33 auf `68f9339` tatsächlich als `ddad2838adaa10fc02272d8da3a7905b24926197` gemergt (16.11., 19:31:08 Europe/Berlin), #34 darin enthalten, #32 noch `45f0895` mit Niklas’ Approve. Frischen main im bestehenden Branch übernommen, einziger Konflikt in TESTING vollständig additiv gelöst. Lokaler Integrationscommit `1058125108654bb6524daf29917cec82c05d3821`. Alle historischen TESTING-Blöcke beider Eltern maschinell erhalten; lokale AGENTS vorab gesichert und ohne Verlust des lokalen Vorspanns dreiseitig wiederhergestellt. Lokale Regeln bleiben außerhalb der Commits.

`docs/NFA-05.md` und unmittelbar betroffene Architektur-/Bildanzeige-/Entwicklungstexte auf die bestätigte Teamreferenz berichtigt: Scene 1280×800 logisch einschließlich Bedienung/Innenabständen, ohne OS-Rahmen, erste 30 vollständig gleichzeitig ohne Scrollen. Kachelgalerie/Scrollfix stammen aus gemergtem #33; Dateikoordinator aus gemergtem #34. Produktionscode entspricht main, sechs Performance-Werkzeugquellen unverändert gegenüber `45f0895`; keine eigene Programmierung, Phaseninstrumentierung oder Messserie ergänzt. Alle alten Listen-Diagnosen und fremden Nachweise bleiben als solche erhalten. Niklas’ Windows-Vorabwerte 3,90–4,26 s / 0 von 10 ≤2 s werden nicht als eigene Messung oder NFA-Freigabe ausgegeben.

**Tatsächliche Prüfung:** vorhandene kompilierte Buildausgaben gesichert, frisch unter JetBrains JDK 21.0.8/Maven 3.9.11/macOS 26.6.2 arm64 kompiliert. `verify -Dframevault.javafxTests=true -DreuseForks=false`: **317 erfolgreich, 0 Fehler/Fehlschläge, zwei explizite Opt-ins übersprungen**, 25,658 s, Ende **19:39:30 Europe/Berlin**. XML-Summe bestätigt; keine neue Bildschirmkalibrierung oder manuelle Sichtabnahme. Danach nur Dokumentation geändert. 74 relative Links und zwölf Abschnittsanker in sechs Dokumenten geprüft. Paket-Diff gegen übernommenen main ohne Konfliktmarker/Whitespace-Befund; ein geerbter Whitespace-Befund im D6-Test wurde als main-Code erhalten. Bestandsarchiv-/Manifest-Hashes unverändert. Weitere Prüfdetails und Rohlogpfad in [TESTING](../../TESTING.md#16112026--pr-32-nach-33-merge-integration-und-bestätigte-messreferenz).

**Entscheidung:** nur Integrations-/Referenzkorrektur in denselben #32 veröffentlichen, bisheriges Approve nicht auf den neuen Head übertragen und Niklas erneut anfragen. Kein Grenzwertwechsel und kein Erfassungsaufwand vom formalen Wert abgezogen. Profiling und formale Mac-/Windows-Serien auf gemeinsamem Commit/Archiv sowie Referenzrechner-/Skalierungs-/Energieprotokolle bleiben gesondert offen. Keine eigenen Änderungen als unabhängig reviewed ausgeben.


## 17.11.2026 – Werkzeugkorrektur für die Betriebsdatei aus #35

**Auftrag / Promptfassung 3:** Nutzer: „okay, dann beginne mit dem Plan. ERstmal schritt 1 also das Messwerkzeug korrigieren.“ Gemeint ist die zuvor geplante eng begrenzte NFA-Werkzeugkorrektur nach #35, einschließlich Regressionen, Dokumentation und eigenem PR Teil von #14. Mac-Diagnose, formale Messungen und Coverage-Auswertung bleiben spätere Schritte. Codex mit lokalen Datei-/Git-/Java-/Maven-Werkzeugen und authentifizierter GitHub-CLI; keine Skills/Subagenten oder neuen Abhängigkeiten. Lokale AGENTS-Regeln bleiben uncommitted.

**Ausgangsbefund und Entscheidung:** aktueller Main db72366 enthält #35/#37; Main-Startcheck erzeugt ordnungsgemäß eine leere Sperrdatei. Die strenge Prüfung des gemeinsamen Testbestands darf deswegen nicht allgemein Betriebs-/Journaldateien ignorieren. Gewählt: vor jeder Mess-JVM eine neue echte Laufkopie, danach nur die exakt leere reguläre `daten/framevault.lock` als optionale zusätzliche Datei akzeptieren. Originalquelle/Archiv weiter streng prüfen; Manifest-Hash zu Serienbeginn binden. Bereits eine ungültige Laufkopie verhindert Serienfreigabe, auch bei rechtzeitigem Sichtstatus. Kopien bleiben für Fehleranalyse erhalten.

**Begründet verworfen:** alle `.lock`-/Journal-/Temporärdateien pauschal ignorieren, die Sperrdatei nachträglich löschen oder Hardlinks zum gemeinsamen Bestand verwenden. Diese Ansätze könnten fehlerhafte Betriebszustände verbergen oder Originalprüfdaten mitverändern. Akzeptierter Preis: echte Laufkopien benötigen für zehn Läufe zusätzlich etwa 3,03 GiB; Kopieren und Hashprüfen liegen vor der Messung und können den OS-Dateicache erwärmen. Diese Änderung wird ausdrücklich dokumentiert und muss für beide späteren Plattformserien identisch sein. Grenzwert, Messstart/-ende, Bildschirmprüfung, Produktionsstart und Galerie unverändert.

**Bewertung / tatsächlich geprüft:** neue reguläre JUnit-Prüfungen binden zwei getrennte kleine Dateibestände an echte `Main.Start.init/stop` ohne Fenster; dreizehn neue Fälle prüfen insbesondere Originalschutz, manipulierte/fehlende Dateien, Manifestbindung, Symlink-/nichtleere/falsch platzierte Sperrdateien, Journale und vorhandene/überlappende Ziele. Auf Mac alle dreizehn bestanden. Ein Standardlauf scheiterte vor Testausführung an doppelten generierten Klassen; gesichert und frisch kompiliert. Finaler JDK-21-Standard-Verify: 343 bestanden, null Fehler/Fehlschläge, elf Desktop-/Opt-in-Definitionen ausgelassen (354 insgesamt), Ende 16:24:48 Europe/Berlin. Zwei zusätzliche neue JVMs mit vollständigem gemeinsamen 1.000-Bilder-Bestand, isolierten Kopien und echtem Main-Startcheck samt Nachkontrolle bestanden; ZIP-/Manifest-Hashes unverändert. Details/Fehllauf in [TESTING](../../TESTING.md#17112026--pl-01-isolierte-nfa-05-laufbestände-nach-35-teil-von-14).

**Grenze:** eigene Implementierung und eigene Prüfungen, kein unabhängiges Review. Keine neue GUI-/Bildschirm-/Performance-/Windows-Serie und keine NFA-05-Freigabe; vollständiger Eltern-/Mess-Launcher mit Fenster in diesem Schritt nicht ausgeführt. Reviewer soll besonders Ausnahmeumfang, Manifestbindung, Seriengültigkeit und dokumentierte Cache-/Speicherfolgen prüfen. Kein eigenmächtiger Merge, keine Issue-Schließung oder Teamnachricht.

## 19.11.2026 – Mac-Phasendiagnose und Prüfprotokoll

Lennart beauftragte die lokale NFA-05-Diagnose auf
aktuellem Main und anschließend die Vorbereitung des Dokumentations-PRs.
Codex unterstützte Git-, Maven/JDK-21-, JavaFX- und Dateiprüfungen, die temporäre
Methodeninstrumentierung und den Abgleich der Rohdaten mit dem Prüfprotokoll.

Zwei unveränderte Proben wurden vor und nach dem separaten
instrumentierten Lauf ausgeführt. Ein Zeitende beim Abschluss der Dekodierung hätte
die Bildschirmprüfung ausgeklammert. Die bestehenden Sichtkriterien und die Zeit
bis zur Bildschirmbestätigung blieben erhalten. Die lokale Ergänzung des
Teststarters wurde vor dem Kontrolllauf zurückgenommen. Die Bestandsprüfung,
die separate Bildschirmkalibrierung und alle drei Probeläufe wurden tatsächlich
ausgeführt. Bildnachweise, Zeiten, Prüfsummen und Phasengrenzen wurden abgeglichen.
Die Proben liefern einen Mac-Diagnosewert für diesen Stand. Die formale
Plattformabnahme und die Erklärung des früher beobachteten Windows-Rückstaus
stehen aus. [Prüfprotokoll](../pruefprotokolle/NFA-05_Mac_Diagnose_2026-11-19.md)

## 22.11.2026 – Formale Mac-Zehnerserie und Veröffentlichung

Codex unterstützte die Prüfung der Messvoraussetzungen und den Start des vorhandenen
Werkzeugs auf dem mit Niklas abgestimmten Stand. Lennart stellte die Messumgebung
bereit und beauftragte die Veröffentlichung zu #14. Bei 98 % Akku endete die Vorprüfung
vor der Messung. Die vollständige Serie bei 80 % bestätigte 10/10 Läufe im Zeitlimit.
Rohdaten, Bildnachweise, Bestände und Kalibrierung wurden abgeglichen.

Für den Doku-PR wurden das [Prüfprotokoll](../pruefprotokolle/NFA-05_Mac_Zehnerserie_2026-11-22.md),
alle zehn Einzelwerte mit Prüfsummen und eine der zehn bytegleichen Bildschirmaufnahmen
übernommen. Die lokalen Rohlogs und Laufbestände bleiben archiviert. Die Windows-Werte
sind als Meldung von Niklas gekennzeichnet. Die Veröffentlichung wiederholt keine Messung.

## 28.–29.11.2026 – macOS-Abnahme auf dem v1.0-Kandidaten

- **Auftrag und Werkzeug.** Codex sollte auf `7c2cdac` den v1.0-Funktionsablauf,
  integrierte D6-Fehlerfälle und die gemeinsame NFA-05-Referenz auf dem Mac prüfen.
  Der Folgeauftrag ergänzte eine physische Tooltip-Prüfung und drei gezielte Robot-Läufe.
- **Eigenanteil und Prüfung.** Lennart bediente den nativen Dateidialog, bestätigte
  beide physischen Tooltips und startete die Robot-Prüfungen im freigegebenen Apple Terminal.
  Codex automatisierte JavaFX-Bedienfolgen, verglich JSON und Bildbytes, wertete die
  Mess- und Surefire-Dateien aus und fasste die Ergebnisse für das Team zusammen.
- **Bewertung.** Der vollständige JavaFX-Verify blieb trotz bestandener Einzelproben
  wegen des nativen Tooltip-Tests rot. Eine pauschale Entwarnung allein anhand
  der drei Einzelaufrufe wäre unbelegt. Der Fehlschlag bleibt in der Doku sichtbar.
  [Mac-Prüfprotokoll](../pruefprotokolle/V1.0_macOS_Abnahme_2026-11-29.md)
