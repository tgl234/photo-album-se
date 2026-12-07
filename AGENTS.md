# Projektkontext: Photo Album – Software Engineering II.1

> **Hinweis (09.11.2026):** Die datierten Abschnitte „Aktueller Arbeitsstand am …“ sind ein fortlaufendes Arbeitsprotokoll; ältere Einträge sind historisch. Den gültigen Stand beschreiben `README.md`, `ARCHITECTURE.md`, `REQUIREMENTS.md` und `docs/DATENVERTRAG.md`. Frühere Requirements-Entwürfe liegen in `docs/archiv/`.

## Branch-Namen und Reviewtexte

- Neue Branches fachlich benennen: `feature/<aufgabe>`, `fix/<problem>` oder `docs/<thema>`. Keine Werkzeugnamen wie `codex/` als Präfix verwenden.
- Reviewtexte nennen knapp den konkreten Prüfumfang, Befunde und tatsächlich ausgeführte Prüfungen. Keine KI-/Codex-Vorspänne, Signaturen oder pauschalen Aussagen wie „alles mit KI erledigt“. Keine menschliche Prüfung oder Autorschaft behaupten, die nicht stattgefunden hat.
- KI-Nutzung wahrheitsgemäß in der Datei des Arbeitspakets unter [docs/ai-usage/](docs/ai-usage/) dokumentieren, direkt im zugehörigen PR. [AI_USAGE.md](AI_USAGE.md) bleibt Einstieg mit gemeinsamen Regeln; keine zentrale fortlaufende Nummerierung. Die vorgesehene Kennzeichnung `ai-assisted` bleibt erhalten.

## Aktueller Arbeitsstand am 06.12.2026 – Titelfeld und Enter (#65)

- Separater Folgefix zum v1.1-Abnahmestand 0841121. Einzeiliges
  Titelfeld mit gemeinsamer Speicheraktion für Enter und Schaltfläche.
  Beschreibung ist mehrzeilig. Abbrechen lässt vorhandene mehrzeilige
  Titel im Bestand bytegleich erhalten. [Tests](TESTING.md).

## Aktueller Arbeitsstand am 05.12.2026 – Nachreview der CR-1-Oberfläche (#74)

- Ein erfolgreicher Import ohne neue Kopie gleicht die offene Ansicht
  „Nicht zugeordnete Fotos“ anhand der bestätigten Foto-IDs ab. Die
  Einzelansicht eines wieder zugeordneten Fotos schließt mitsamt der
  Löschaktion. Andere nicht zugeordnete Fotos bleiben sichtbar.
- Wird die Ansicht noch geladen, entwertet ein neuer Leseauftrag die
  möglicherweise ältere Antwort. Regression und Prüfstand in [TESTING.md](TESTING.md).

## Aktueller Arbeitsstand am 03.12.2026 – CR-1-Oberfläche gegen #70 und #72

- Zuordnen, nicht zugeordnete Fotos, endgültig löschen und Importbericht
  sind an den gemergten Dienstvertrag von #72 angebunden (`main` `1745858`).
- Der Gesamtstand basiert auf `main` `94a5422` mit gemergtem #70. Tags werden über Josephs
  Importdienst gespeichert, der Tagfilter arbeitet auf der geladenen
  Galerie mit `TagFilter`. Der `×`-Knopf setzt nur die Ansicht zurück.
- Prüfumfang und Ergebnisse stehen in [TESTING.md](TESTING.md).
  Unabhängiges Review, Zusammenführung und formale v1.1-Abnahme mit
  Windows-NFA-05 und Mac-Gegenprobe folgen auf dem gemeinsamen Stand.

## Aktueller Arbeitsstand am 19.11.2026 – Reviewkorrektur PR #46

- Josephs Review mit main `19660ff` abgeglichen und main integriert. Konflikt in ARCHITECTURE unter Erhalt der Main-/Import-/ADR-004-Ergänzungen gelöst. CRC-Karten um Batchabbruch und Ergebniszuordnung ergänzt, Klassendiagramm um Importbericht, Dateiergebnis und Kopierplan erweitert. Main verdrahtet Album- und Importdienst mit derselben Koordinatorinstanz und getrennten Lese-/Import-Workern. [KI-Nachweis](docs/ai-usage/block-3-crc-karten.md). Erneutes Review durch Joseph steht aus.

## Aktueller Arbeitsstand am 18.11.2026 – CRC-Karten und Klassendiagramm (Block 3)

- Fünf [CRC-Karten](docs/design/crc-karten.md) und das [Klassendiagramm](docs/design/klassendiagramm.md) gegen `main` bei `9017bca` abgeglichen. `Bestand` prüft Fotozuordnung, Kapazität und Duplikate. Der Importdienst ist implementiert, die JavaFX-Anbindung des Imports steht auf diesem Stand aus. [KI-Nachweis](docs/ai-usage/block-3-crc-karten.md). Review durch Joseph vorgesehen.

## Aktueller Arbeitsstand am 19.11.2026 – PR #36: integrierter Prüfstand

- #36 enthält den gemergten Fotoimport #38 (`19660ff`). Die integrierten Windows-Prüfungen
  auf `f1a67e0` und die früheren nativen Testkorrekturen sind in [TESTING.md](TESTING.md)
  mit Commit, Ergebnissen und Fehlversuchen dokumentiert.
- Lennart meldet auf `ae8f6cf` 5/5 native Läufe und einen grünen vollständigen JavaFX-Verify
  aus dem freigegebenen Apple Terminal. Vor den [macOS-Läufen](docs/ENTWICKLUNG.md#macos-apple-terminal-und-berechtigungsprüfung)
  die Ereignisberechtigung prüfen. Die manuelle Diagnose bleibt ein Opt-in für ungeklärte
  Zustellungsfehler. Die formale Freigabe erfolgt im GitHub-Review.

## Aktueller Arbeitsstand am 18.11.2026 – PR #36: main-Konflikt lösen

- Bestehenden #36-Head `2a414ec` mit Ziel main `9017bca` (#40) zusammengeführt. Einziger Konflikt in TESTING additiv gelöst; alle 36 #36-/32 main-Abschnitte je einmal erhalten. Produkt-, UI-Test- und Builddateien unverändert; Tooltip-Dateien auch unverändert zum von Lennart geprüften `42929d9`. Nur drei NFA-Testwerkzeugdateien exakt aus main übernommen.
- Gezielter JDK21-/JavaFX-Verify der betroffenen Datensatz-/Laufkopien-/Sichtprüfungen: **21 bestanden, drei begründete Skips, keine Fehler**, Ende 15:30:36 Europe/Berlin. Kein neuer vollständiger Verify oder nativer Maus-/Mac-/NFA-Zeitnachweis. Details und erhaltene historische Nachweise in TESTING.
- GitHub zeigt entgegen der angenommenen Freigabe weiterhin **Changes requested** und den offenen Mac-Thread; keine erfolgreiche Mac-Freigabe erfinden. Normal in denselben PR pushen, Konfliktfreiheit/CI prüfen und Lennart den neuen Commit zur Gegenprobe/Freigabe geben. PR für Niklas offen lassen; andere Worktrees/Änderungen und Protokolle unverändert.

## Aktueller Arbeitsstand am 17.11.2026 – PR #36 mit gemergtem #35

- Main lief während der Veröffentlichung durch #35 weiter (`f6e0c4d`, 14:09:50). Im bestehenden #36 integriert, einzigen TESTING-Konflikt additiv mit vollständigem Erhalt beider Eltern gelöst. Prüfcommit `ccd9b8d`, eigener Tooltip-/Testcode unverändert; Main-/Album-Koordinator aus #35 übernommen. Fünf weitere native Windows-JVMs grün; voller JDK21-/JavaFX-Verify **348 bestanden/zwei separate Opt-ins ausgelassen**, Ende 14:21:24, keine Testausschlüsse. [Nachweis](TESTING.md#17112026--pr-36-nach-inzwischen-gemergtem-35-erneut-geprüft).
- Endgültigen Head in denselben PR pushen, CI prüfen, bestehende Review-Antwort aktualisieren und Lennart erneut zur integrierten Mac-Gegenprobe anfragen. Keine Standard-CI führt die native Probe aus. Alte Änderungen/Messprotokolle erhalten; keine neue Performance-/Mac-/Neustartfreigabe, nicht mergen.

## Aktueller Arbeitsstand am 17.11.2026 – PR #36, native Testkorrektur

- Lennarts Mac-Changes-requested auf `d5a5c27` betrifft die nicht garantierte Robot-Ereignisfolge, laut Kontrollprobe auch in unverändertem main. Testfix `2584059`: Fokus/Geometrie und echte Position, weitere reale Eintrittsbewegung für Hover, danach `MOUSE_MOVED` und sichtbaren richtigen Tooltip abwarten; keine Sleeps/Mac-Skips oder Produktionsänderung. Gesonderte programmgesteuerte Recycling-/Metadatenprobe, nicht als native Abnahme ausgegeben. Fünf frische Windows-Mausläufe grün, voller JDK21-/JavaFX-Verify **320 bestanden/zwei separate Opt-ins ausgelassen**, Ende 14:02:46. [Nachweis](TESTING.md#17112026--pr-36-nativen-tooltip-test-nach-mac-review-korrigiert).
- Aktuellen main `eac22ce` abgerufen, bereits enthalten; #35 weiterhin offen, nicht vorweg übernommen. Alte Änderungen und Messprotokolle erhalten. In denselben #36 pushen, Reviewpunkt beantworten und Lennart um Mac-Gegenprobe/erneutes Review bitten; Thread bis Gegenprüfung offen lassen. Kein CI-Job führt derzeit den nativen Opt-in-Test aus. Keine neue Performance-/Mac-/Neustartfreigabe.

## Aktueller Arbeitsstand am 17.11.2026 – Tooltip-Vergleich abgeschlossen

- Nach Niklas’ Entsperrung/erneutem Netzanschluss vollständiger JDK21-/JavaFX-Verify ohne Testausschlüsse, Maustests zuerst: **319 bestanden, zwei separate Opt-ins ausgelassen**, Ende 13:02:59. Produktstand `462d1d7` mit unverändertem Code aus `b96efec`; danach nur Dokumentation. Neue Hover-/Recycling-/Metadatenprüfungen erfolgreich. Acht uninstrumentierte Vergleichsläufe: Mittel **4730,9 → 4315,0 ms**, 416 ms/8,8 %, B in vier Paaren schneller, stark streuend. Erste 30 jeweils vollständig bestätigt, B weiterhin 0/4 ≤2 s. Vier separate JFR-Proben: 1000 → 0/1 Tooltip-Konstruktionen, CSS-Maxima B 1,24/1,73 s und Decoder-FX-Rückstau 2,27/2,97 s bleiben. Phasen nicht addieren; keine formale Abnahme.
- Alte Vorab-/Diagnoseprotokolle erhalten; neue Fehlversuche getrennt dokumentiert. [Vergleichsbericht](docs/pruefprotokolle/NFA-05_Tooltips_Windows_2026-11-17_Vergleich.md). Hilfreichen kleinen Fix als Folge-PR nach main mit Lennart (`Nufner`) veröffentlichen und CI am Head prüfen; nicht mergen. #32 bereits erneut freigegeben/gemergt. #35 bleibt Tom/Lennart, Main-Koordinator noch nicht enthalten. Nächster Ansatz: leichte zugängliche Darstellung statt voller Grafik für unsichtbare Accessibility-Zellen; formale Mac-/Windows-Serien später auf gemeinsamem Commit.

## Aktueller Arbeitsstand am 17.11.2026 – Tooltip-Kandidat und Nachreview #32

- Nachtrag: Lennart hat #32 gemergt. Neuen main `eac22ce` im Produktbranch integriert, TESTING-Konflikt additiv mit vollständigem Abschnittserhalt gelöst. Produktquellen/Build identisch zur lokalen Messkombination `7fface7`, Werkzeug weiterhin `7f64f77`; keine neuen Tests/Messwerte daraus abgeleitet.
- #32 auf `7f64f77` erneut freigegeben: Integration #33/#34, unveränderte Werkzeugquellen, vollständiger TESTING-Erhalt und bestätigte Szenenreferenz geprüft; JDK21/JavaFX-Verify 317 bestanden/zwei gesonderte Opt-ins ausgelassen, CI 3/3 grün. Keine NFA-05-Freigabe; Umfang in TESTING.
- Produktbranch von main `ddad283`, lokaler Kandidat `b96efec`: Tooltips bei Hover/Fokus erzeugen/wiederverwenden, vollständige unabhängige Metadaten, alten Popup beim Recycling schließen/leeren. 276 erfolgreiche Prüfungen im eingeschränkten JavaFX-Verify plus 33 Importfälle separat; native Mausprobe nach erstem Fehlschlag offen. Windows gesperrt, Entsperrung angefordert. Keine neuen Vergleichszeiten/Profile/Tooltip-Sichtfreigabe, daher kein Push/PR. Messstand mit #32: `7fface7`, Aufrufe im [Protokoll](docs/pruefprotokolle/NFA-05_Tooltips_Windows_2026-11-17.md). Alte Vorab-/Diagnoseworktrees unverändert. #35 bleibt Tom/Lennart, produktiver Main-Koordinator noch offen.

## Aktueller Arbeitsstand am 16.11.2026 – Reviewkorrektur der Kachelgalerie

- Bestehenden PR #33 bei `aa0666b` mit aktuellem main `9695ce3` integriert; TESTING-Konflikt additiv gelöst, alle alten Nachweise erhalten. Letzte Scrollanforderung als Foto-ID unabhängig von Auswahl erhalten, aktuelle Spalten/Höhe und Skinlayout vor Scrollen berücksichtigen, explizite Randposition setzen; sichtbare Auswahl verschiebt den Ausschnitt nicht. Vor-Layout-/Spaltenwechsel-Test am alten Code rot, fünf Wiederholungen mit je drei Fällen am endgültigen Stand grün. Abschließender JDK-21-Verify mit JavaFX-Opt-in: **308 erfolgreich, keine Fehler/Fehlschläge/übersprungen, Ende 18:39:09 Europe/Berlin**, zwölf Fensterausführungen eingeschlossen. Bestehende 1.000er-/Platzhalter-/Modellregressionen bleiben aktiv; Mac-Wiederholungen bei Lennart offen.
- Niklas bestätigt 1280 × 800 logische JavaFX-Szenenpixel einschließlich Bedienung/Innenabständen ohne OS-Rahmen als gemeinsame Referenz. #32 verwendet dieselbe Geometrie, noch mit altem Vorschlagsstatus. [Review #32: Approve](https://github.com/tgl234/photo-album-se/pull/32#pullrequestreview-5924098054) am unveränderten Head `45f0895`, CI 3/3 grün; tatsächlich geprüfter Umfang im Review und PL-05-KI-Nachweis. #33 vor #32 integrieren; PR-Merges bleiben beim Team.
- Lokale Windows-Vorabmessung auf `3eabd92` und Dokumentationscommit `ef6456f` samt beiden Serien/Dateien unverändert erhalten. Kontrollierte Serie 3,90–4,26 s, 0/10 ≤ 2 s; erste Serie mit ungeklärtem Energieübergang bleibt separat. Keine neue Messung oder formale Abnahme. Nächste Diagnose: Dienst/Decode/Layout und Bildschirmaufnahme/Auswertung mit monotonen Phasenzeiten trennen; später formale Mac-/Windows-Serien auf abgestimmtem integriertem Commit und identischem v2-Archiv. Vorhandene andere Worktrees unverändert.

## Aktueller Arbeitsstand am 16.11.2026 – Veröffentlichung der Kachelgalerie

- Niklas autorisiert Commit/Push des vorhandenen Kachelgalerie-Worktrees und PR nach main mit Lennart (`Nufner`) als Reviewer. Erneuter Fetch und `merge --ff-only origin/main`: main weiterhin `667f571`, keine Integration mit Codeänderung. Gesamten UI-/Testdiff geprüft; Quellmanifest unverändert zum erfolgreichen JDK-21-/JavaFX-Opt-in-Lauf mit 289 Tests um 10:43:03. Bei dieser Dokumentationszuordnung keine neuen Maven-/Sichtläufe behauptet. CI wird am veröffentlichten PR-Head geprüft; Standard-CI ersetzt den lokalen JavaFX-Opt-in-Nachweis nicht.
- Überschneidung mit `docs/ak-img-01-abnahme` geklärt: historischer Main-Lauf (286 Tests, 09:49:09, zwei Bilder und echter Neustart) samt vollständigem Protokoll/Prüfhilfe/KI-Nachweis hier erhalten; eigener Kachel-Lauf (289 Tests, 36 Bilder) bleibt getrennt. TESTING ordnet beide jeweils einmal zu. Den ursprünglichen Kontrastbefund nicht umgeschrieben, die spätere Korrektur datiert verlinkt. Separaten Dokumentationsworktree und ursprünglichen Checkout unverändert erhalten; keine zweite Veröffentlichung derselben Nachweise nötig. 1280 × 800 logische Szenenpixel bleiben Vorschlag zur Abstimmung, formale NFA-05-Messung offen. Veröffentlichung erfolgt als Review-PR, Merge bleibt bei Niklas.

## Aktueller Arbeitsstand am 16.11.2026 – kompakte Kachelgalerie

- Neuer separater Branch `feature/pl-05-kachelgalerie` von aktuellem `origin/main` `667f571` einschließlich #31/#27. Kompakte Galerie in virtualisierten Reihen; sechs Spalten und fünf vollständig sichtbare Reihen bei 1280 × 800 logischen Szenenpixeln. Niklas hat klargestellt, dass keine Fenstergröße mit Lennart vereinbart wurde; diese Größe ist die vorgeschlagene Arbeitsreferenz dieses Schritts. Kleinere Fenster bleiben scrollbar. Auswahl nach PhotoId, Einzelansicht, Hintergrundladen und Schutz vor alten Antworten erhalten; dunkler Platzhaltertext auch bei Auswahl. Unsichtbare Accessibility-Zellen starten keine Bildladungen.
- Abschließender JDK-21-Verify mit JavaFX-Opt-in: **289 Tests erfolgreich**, darunter elf Fensterausführungen. Geometrie für 30/1.000 Fotos, Scrollen/Zellrecycling, Auswahl/Neuladen/Größenwechsel, Tastatur und vorhandene Bild-/Fehler-/Formular-/Main-Regressionen geprüft. Selbst beobachtete Sichtprüfung mit 36 synthetischen Bildern und echtem Main-Neustart: 30 vollständig sichtbare Vorschauen, lesbarer ausgewählter FEHLT-Platzhalter, erhaltene Texte/Kontrollbild und 72 unveränderte Kontrolldateien; beide finalen Main-Prozesse Exit 0. Basis, Quellfingerabdruck, Fehlversuche und Grenzen in [TESTING](TESTING.md) und [Detailprotokoll](docs/pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md), KI-Nutzung in [PL-05](docs/ai-usage/pl-05-galerie.md). Noch uncommittet; ursprünglicher Checkout und andere Worktrees erhalten. Formale NFA-05-Messung folgt mit Lennarts festem Bestand/Werkzeug und gemeinsam festgelegtem Messaufbau.

## Aktueller Arbeitsstand am 16.11.2026 – PR #27 mit Main-Anbindung integriert

- Bestehenden sauberen PR-Branch `docs/d6-pruefprotokoll` bei `8b966dd` mit main `3e399b6` einschließlich gemergtem #31 zusammengeführt. Konflikte nur in TESTING und KI-Übersicht; neue Main-/Mac-Protokolle und historische D6-Notizen samt Nachträgen vollständig erhalten. Den überholten Main-/Galerie-Stand datiert ergänzt, keine historischen Befunde umgeschrieben.
- Gegen den Code bestätigt: Galerie im Main-Start vorhanden; produktiver Dateikoordinator, gemeinsamer Album-Schreibweg sowie Start-/Vorgangs-/Sperranbindung bleiben offen. Vollständigkeit, Doku-Diff, Links/Anker und `git diff --check` geprüft; nur Dokumentation gegenüber main geändert, keine lokalen Maven-/UI-/Recovery-Tests für diese Konfliktlösung ausgeführt. KI-Nachweis unter [pl-05-d6-bestandspruefung.md](docs/ai-usage/pl-05-d6-bestandspruefung.md) ergänzt.
- Commit/Push in denselben PR #27 und erneute Anfrage an Tom sind ausdrücklich beauftragt; Konfliktfreiheit und CI werden nach Veröffentlichung am exakten Commit geprüft. Den PR-Merge übernimmt Niklas.

## Aktueller Arbeitsstand am 12.11.2026 – PR #27 nach #28 vollständig nachgeführt

- Auf Niklas’ Auftrag aktuellen main `331e838` einschließlich #28/#30/#26 in `docs/d6-pruefprotokoll` bei `fe80f6b` übernommen. AI_USAGE-/TESTING-Konflikte unter Erhalt der neueren Nachweise gelöst. Historische D6-Rückfragen vom 09.11. mit heutigem Code abgeglichen: #12 dokumentiert die vier Ergebnisse, #24 liefert Ergebnis-/Start-/Freigabevertrag, #25-Formulare schreiben weiterhin direkt über AlbumService. Dateikoordinator und anschließende Start-/Vorgangs-/Sperranbindung einschließlich offener Formulare bleiben offen.
- Vollständigen eigenen KI-Nachweis samt Nachträgen nach [pl-05-d6-bestandspruefung.md](docs/ai-usage/pl-05-d6-bestandspruefung.md) migriert; vorhandene Übersicht aktualisiert, gemeinsamen Einstieg erhalten. Gegenüber main nur vier Doku-Dateien geändert. Vollständigkeit, 100 relative Links einschließlich drei Anker und `git diff --check` ohne Befund; alle 43 main-Protokollabschnitte und 15 übrigen KI-Dateien erhalten. Keine lokalen Maven-/UI-/Recovery-Tests wiederholt. Commit/Push, Antworten auf beide Reviewpunkte und erneute Anfrage an Tom (`tgl234`) sind autorisiert; Toms Review enthält keine einzelnen Inline-Threads. CI und Anfrage werden am veröffentlichten Commit im PR festgehalten. Merge übernimmt Niklas nach Toms Freigabe.

## Aktueller Arbeitsstand am 12.11.2026 – PR #26 nach #28-Merge integriert

- #28 laut GitHub am 12.11. um 10:34 Uhr Europe/Berlin gemergt. Nach Fetch aktuellen main `6b61eb8` in `feature/pl-05-galerie` bei `4dcee2e` übernommen; vier Konflikte anhand der vorbereiteten Referenz `94f956a` gelöst. Formular- und Galerieabläufe, Dienstweitergabe, vollständiger achtteiliger Neuladezustand und Schutz vor alten Antworten erhalten. Galerie-Nachweise vollständig unter [pl-05-galerie.md](docs/ai-usage/pl-05-galerie.md); Einstieg und alle historischen Nachweise erhalten.
- Tatsächlicher Integrationsstand erneut mit Oracle JDK 21.0.12.1, Maven 3.9.11, JavaFX-Opt-in und `clean verify` geprüft: **251 Tests erfolgreich, darunter sieben JavaFX-Ausführungen; keine Fehler/Fehlschläge/übersprungen**, beendet 11:08:25 Uhr Europe/Berlin. Anschließend nur Dokumentation gepflegt; Code/Tests/Build entsprechen der getesteten Referenz. Commit/Push in #26 sowie CI-Prüfung und erneute Anfrage an Lennart sind ausdrücklich beauftragt; Ergebnisse werden im PR am veröffentlichten Commit festgehalten. Main-Verdrahtung, gemeinsame manuelle AK-IMG-01-Neustartabnahme und NFA-05 bleiben offen. Merge nach main übernimmt Niklas nach Freigabe.

## Aktueller Arbeitsstand am 12.11.2026 – KI-Nachweise nach main-Integration

- PR #25 (Albumformulare), #29 (Zwischenrelease v0.1.0) und #19 (BildAnalyse) sind laut GitHub gemergt. Doku-Branch #28 übernimmt main `1ee5452`; der tatsächliche Konflikt in AI_USAGE wird durch Erhalt des Einstiegs und vollständige Zuordnung aller zwölf Kurzangaben gelöst.
- Toms Formularnachweis liegt unter [PL-02 Albumformulare](docs/ai-usage/pl-02-albumformulare.md); der bereits vorhandene Koordinator-Nachweis bleibt genau einmal erhalten. Josephs weiterer Fotoimport-Nachweis ist in der Übersicht als angekündigt ohne Link auf eine fehlende Datei markiert. #26/#27 bleiben offen; keine Nachweise aus diesen offenen Branches integriert. Nur Dokumentation gegenüber main geändert; lokale Maven-/UI-/Recovery-Tests für diese Doku-Änderung nicht erneut ausgeführt.

## Vorbereitung am 12.11.2026 – Galerie mit Formularen, #28 noch offen

- Im separaten Worktree Galerie `4dcee2e` mit #28-Kandidat `025282a` einschließlich main `1ee5452` kombiniert. Vier tatsächliche Konflikte in Navigation, Navigationsmodell, AI_USAGE und TESTING inhaltlich gelöst; Formularabläufe und Galerie/Bilddienst, achtteiliger Neuladezustand und alle historischen Nachweise erhalten. Zusätzliche Galerie-KI-Nachweise in [pl-05-galerie.md](docs/ai-usage/pl-05-galerie.md) übernommen, zentralen Einstieg aus #28 bewahrt.
- JDK-21-Verify mit JavaFX-Opt-in erfolgreich: 251 Tests, darunter sieben JavaFX-Ausführungen. Ein erster Lauf scheiterte an neuen Testwartebedingungen und Temp-Dateibereinigung; Testkorrekturen und beide Ergebnisse in TESTING dokumentiert. Main bleibt unverändert. Noch kein veröffentlichter Integrationsstand: erst nach #28-Merge aktuellen main auf dem Galerie-Branch integrieren und den endgültigen Stand erneut prüfen/pushen; Lennarts Main-Anbindung, gemeinsame manuelle AK-IMG-01-Abnahme und NFA-05 bleiben offen.

## Aktueller Arbeitsstand am 11.11.2026 – Ablage der KI-Nachweise

- Gemergtes `AI_USAGE.md` von main `2845304` in Dateien pro Arbeitspaket unter [docs/ai-usage/](docs/ai-usage/) überführt; alle elf Kurzangaben und sieben ausführlichen Einzelnachweise bleiben erhalten. Frühere Quellen-/Requirements-Unterstützung ohne eindeutige Zuordnung ist ausdrücklich historisch markiert.
- Zusätzliche Nachweise der noch offenen PRs #26/#27 sind nicht integriert; ihre späteren Zielpfade stehen in der Übersicht. Kein Anwendungscode geändert und für diese Umstellung keine Maven-/UI-/Recovery-Tests erneut ausgeführt. Eigener Nachweis: [KI-Nachweise-Umstellung](docs/ai-usage/ki-nachweise-umstellung.md); Freigabe und Merge folgen dem Teamprozess.

## Aktueller Arbeitsstand am 11.11.2026 – PR #26 mit aktuellem main

- Auf Niklas' Auftrag main `2845304` (D6-Java-Vertrag/Fake aus #24) in den sauberen Galerie-Branch bei `561dd76` eingearbeitet. Tatsächlich nur AI_USAGE konfliktbehaftet; Toms D6-Nachweis bleibt Nr. 11, Galerie jetzt Nr. 13. Nr. 12 ist im offenen Formular-PR #25 belegt; beide Nachweise und ältere Prüfergebnisse bleiben erhalten.
- PR #25 (`0a6c76e`) ist noch offen. Niklas bestätigt ausdrücklich: nur main übernehmen; Formulare/Galerie temporär gemeinsam testen. `AlbumNavigationModell.nachAenderungLaden` ist für den achtteiligen Galeriezustand vorbereitet, erhält ID-Auswahl und entwertet alte Album-/Fotoantworten. Fünf neue Regressionen prüfen neue/beibehaltene Auswahl, leere Foto-/Bild-/Einzelfotofelder nach Änderungen, späte Erfolge/Fehler und geschlossene Navigation. AlbumNavigation und Main im veröffentlichten Branch unverändert.
- Oracle JDK 21.0.12.1: Standard-Verify 167 erfolgreich, zwei Desktop-Testdefinitionen übersprungen; mit JavaFX-Opt-in 172 erfolgreich. Temporäre Kombination mit den echten Formularen aus #25: 183 Tests erfolgreich und zusätzliche automatisierte Fenster-/Neustartprobe. Erster Zusatzlauf mit einmaligem Dialog-Timeout, zwei folgende Schreibläufe und neue JVM erfolgreich; Details/Abgrenzung in TESTING. Gemeinsame manuelle AK-IMG-01-Abnahme, NFA-05 und Lennarts Main-Anbindung bleiben offen. Commit/Push in #26 und erneute Reviewer-Anfrage sind autorisiert.

## Aktueller Arbeitsstand am 11.11.2026 – Veröffentlichung der Galerie

- Niklas autorisiert Commit, Push und Galerie-PR nach main mit Lennart als Reviewer. Nach Fetch lagen lokaler/Remote-Branch beide noch bei `d137446`; der Remote-Branch enthielt die 13 bereits gestagten Galerie-Dateien noch nicht. Änderungen thematisch geprüft und separat gesichert; Main-Anbindung bleibt Lennart vorbehalten.
- Erneuter Verify-Lauf mit JavaFX-Opt-in unter Oracle JDK 21.0.12.1: 150 Tests bestanden, 0 Fehler/Fehlschläge/übersprungen (11.11., 14:41 Uhr Europe/Berlin). Gemeinsame AK-IMG-01-Abnahme mit Neustart und NFA-05-Messung bleiben offen. Details in TESTING/AI_USAGE; GitHub-CI wird nach dem Push separat geprüft.

## Aktueller Arbeitsstand am 10.11.2026 – PL-05-Galerie (Teil von #18)

- Sauberer Ausgangspunkt `d137446` auf dem vom Nutzer vorbereiteten Branch `feature/pl-05-galerie`; Repository und Remote geprüft. Der separate Dokumentationscommit `f15c477` bleibt auf seinem bisherigen Branch. Keine vorhandenen Änderungen übernommen oder verworfen.
- `FrameVaultApp(AlbumService, BildAnzeigeService, Executor)` reicht den vorhandenen Dienst an Navigation/Zustandsmodell weiter: Galerie über `bilderVon`, Einzelfoto über `bildFuer`. Metadaten bleiben bei fehlenden Kopien, Lade- und Dekodierfehlern sichtbar; feste Platzhaltertexte nach Bildstatus. Dienstaufrufe im Hintergrund, UI auf JavaFX-Thread; alte Album-/Foto-/Bildantworten werden verworfen, Bildladungen/Listener beim Verlassen bereinigt. Keine Dateistatus-Nachprüfung oder Metadatenspeicherung durch die UI.
- Main unverändert: Der bisherige Zweier-Konstruktor erhält die Metadatenansicht ohne Ersatz-Bilddienst. Lennart muss gemeinsamen JSON-Speicher/Datenordner, DateiBildAblage und Dreier-Aufruf verdrahten; genaue Schritte in `docs/BILDANZEIGE.md`. Gemeinsame sichtbare AK-IMG-01-Abnahme mit Neustart, NFA-05, fremdes Review und CI stehen aus. D6/Import/Formulare unverändert.
- Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11 amd64: Verify mit aktivierten JavaFX-Tests 150/150 erfolgreich; Standard-Verify 145 erfolgreich und zwei deaktivierte Desktop-Testdefinitionen; abschließend fünf JavaFX-Fenstertests erfolgreich. Isolierte temporäre JSON-/Bildbestände, keine manuelle Abnahme. Details in TESTING/AI_USAGE. Commit, Push und PR übernimmt Niklas.

## Aktueller Arbeitsstand am 12.11.2026 – Reviewkorrektur PR #27

- Toms Reviewpunkte zum historischen D6-Protokoll mit main `1ee5452` abgeglichen und den Stand direkt unter den damaligen Teamfragen in TESTING ergänzt: Dokumentation #12, Java-Vertrag/Fake #24 und Formulare #25 vorhanden; AlbumService/Formulare noch ohne D6-Sperranbindung. Produktiver Dateikoordinator und anschließende durchgängige Anbindung bleiben offen.
- Aktuellen main ohne Konflikt eingearbeitet, nur eigene Dokumentation gegenüber main geändert; historische Prüfungen nicht wiederholt. KI-Eintrag bleibt bis zum Merge von #28 am bisherigen Ort und wird danach einschließlich dieses Nachtrags nach `docs/ai-usage/pl-05-d6-bestandspruefung.md` übertragen. Keine neue zentrale Tabellenzeile und keine parallele Ablagestruktur eingeführt.

## Aktueller Arbeitsstand am 10.11.2026 – D6-Prüfprotokoll

- Auf Niklas' Auftrag werden die bisher uncommitteten Ergänzungen in AGENTS, AI_USAGE und TESTING auf `docs/d6-pruefprotokoll` lokal versioniert. Sie dokumentieren die historische Prüfung vom 09.11.; damalige Ergebnisse und offene Prüfungen bleiben als solche erhalten.
- Grundlage ist `main` bei `d137446` nach dem Merge von PR #13. D6-Präzisierungen sind inzwischen in Requirements v2.3 und Datenvertrag enthalten; die älteren Aussagen über eine ausstehende Dokumentationsintegration gelten nur für den damaligen Prüfstand. Für diese Dokumentationspflege wird der Diff geprüft; kein erneuter Maven- oder UI-Test.

## Aktueller Arbeitsstand am 10.11.2026 – Konfliktlösung PR #13

- PR-Stand `2b54eeb` mit `main` bei `2f8fde9` in einem separaten Worktree zusammengeführt. In AGENTS bleiben Toms Hinweis zu historischen Protokollen sowie die Branch-/Reviewregeln und Lennarts Bildanzeige-Stand erhalten. In AI_USAGE blieben beide Nachweise erhalten (damals Lennart Nr. 7 und Tom Nr. 8). Seit der Umstellung liegen sie unter [Bildanzeige-Service](docs/ai-usage/pl-01-bildanzeige-service.md) beziehungsweise [Architektur-Dokumentation](docs/ai-usage/architektur-dokumentation.md); zugehörige Verweise verwenden die Datei statt der damaligen Nummer.
- Toms README-Mergeregeln und D6-Sperrabsatz sowie die Bildanzeige-Dokumentation, Typen und Tests aus main bleiben erhalten. Anwendungscode und Buildkonfiguration sind identisch zu `main` bei `2f8fde9`; keine fachliche Änderung oder UI-Anbindung ergänzt.
- `.\mvnw.cmd verify` auf dem zusammengeführten Stand: 120 Tests bestanden unter Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11 amd64 (10.11., 10:03 Uhr Europe/Berlin). Keine neuen Tests und keine manuelle UI-/Recovery-Abnahme. Konfliktlösung lokal zur Prüfung vorbereitet; Veröffentlichung und erneute GitHub-CI stehen noch aus. Details in TESTING/AI_USAGE.

## Aktueller Arbeitsstand am 09.11.2026 – Bildanzeige (Lennart)

- Auf `feature/pl-01-bildanzeige-service`, Ausgangspunkt `214a53e`/main mit Requirements v2.3 und Robins Bildstatusprüfung: `BildAnzeige` und nur lesender `BildAnzeigeService` implementiert, `FOTO_NICHT_GEFUNDEN` ergänzt. Vertrag und Übergabe: `docs/BILDANZEIGE.md`.
- Mac/JDK 21.0.8: `verify` mit 120 Tests bestanden, davon 20 neu; keine Fehler/Fehlschläge/übersprungen. Keine UI-Abnahme. Niklas’ UI-Übergabepunkt fehlt noch; Main bewusst noch nicht angebunden. Import/D6/v1.1 unverändert offen.
- Ältere Statusabschnitte unten sind historische Nachweise.

## Historischer Prüfstand am 09.11.2026 – D6-Bestandsprüfung

> Momentaufnahme von `origin/main` bei `0c941a2`. Die folgenden Bestandsangaben beschreiben diesen früheren Stand; für den aktuellen Entwurf gelten REQUIREMENTS und Datenvertrag.

- Arbeitsbranch unverändert `feature/pl-05-albumservice` bei `c335a17`, anfangs sauber. Fetch erfolgreich; geprüfter `origin/main` = `0c941a2`, AlbumService-Anbindung/Reviewfix im Code enthalten. Formeller PR-Status unbestätigt (GitHub-Connector ohne Zugriff; Niklas gefragt), nicht aus Commit-Anwesenheit ableiten.
- Neue Teamentscheidung mit vier D6-Ergebnissen bereits auf `origin/docs/d6-ergebniszustaende` (`45a435c`), nur `docs/DATENVERTRAG.md` und `REQUIREMENTS.md` geändert, noch nicht im geprüften `main`. Main-Dokumentation mit drei Ergebnissen/offenem D6 und Abschlussversprechen ist älter; die IDE-Datei außerhalb des Repositorys ebenfalls. Tom/Robin verantworten die Integration der Präzisierungen.
- Koordinator, Journal, Vier-Ergebnis-Vertrag, abfragbare Sperre und Start-/Vorgangsstatus fehlen im Code. UI hat nur lesende Navigation. `UNKLARER_ZUSTAND` ist ein Ladefehler, keine D6-Auskunft; Leseerfolg darf später keine Sperre aufheben. Keine UI-/Recovery-Implementierung, keine eigenen Ergebnistypen, kein Branch `feature/pl-05-speicherstatus` angelegt. Nach Schnittstellenbereitstellung und bestätigtem PR-Merge vom aktuellen `origin/main` starten; eventuell vorhandenen Branch vorher prüfen.
- Nur TESTING/AI_USAGE und dieses Projektgedächtnis ergänzt. `verify` am 09.11., 12:00 Uhr Europe/Berlin: 96 Tests bestanden, Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11 amd64. Erster Sandbox-Versuch scheiterte am Cache; erfolgreicher Lauf mit Benutzer-Cache. Keine neuen D6-Tests, Crash-/Wiederanlauf- oder manuellen UI-Tests. Geplante Testdouble-/manuelle Prüffolge und konkrete Teamfragen stehen in TESTING.md; Commit und Push übernimmt Niklas.

## Aktueller Arbeitsstand am 09.11.2026 – PL-05-Reviewkorrektur

- Toms Review auf `feature/pl-05-albumservice` bearbeitet: Elternordnerprüfung in `pruefeDatenordner()` ausgelagert; Datei statt benötigtem Ordner wird konkret gemeldet, auch in der UI. `SpeicherFehler.OrdnerpfadBelegt` bleibt `NICHT_LESBAR`, alle Fehlerarten und Erststart-/Bestandsregeln bleiben erhalten.
- Team-Verweise durch fallbezogene Hinweise ersetzt: beschädigte/unklare Daten → schließen und Dateien erhalten; unerwarteter Fehler → vorhandenes „Erneut versuchen“, gegebenenfalls Neustart. Keine Reparatur oder Recovery versprochen/implementiert.
- `verify`: 96 Tests bestanden unter Oracle JDK 21.0.12.1, Maven 3.9.11, Windows 11 amd64 (09.11., 08:50 Uhr Europe/Berlin). Neue Texte im UI-Modell geprüft, manuelle Sichtprüfung offen. Details: TESTING/AI_USAGE. Ausgangszustand sauber, keine sonstigen Änderungen; **Commit und Push übernimmt Niklas nach seiner Prüfung**.

## Aktueller Arbeitsstand am 07.11.2026 – PL-05, AlbumService-Anbindung

- Repository `photo-album-se`, Branch `feature/pl-05-albumservice`; nach `git fetch origin` Ausgangspunkt `52d8b65` identisch mit `origin/main`. Kein Fast-Forward nötig. Nach seinem erfolgreichen Starttest hat Niklas Commit und Push ausdrücklich beauftragt; PR mit Lennart als Reviewer erstellt Niklas selbst. Die einzige anfängliche unversionierte Datei `icht und Navigation mit Testqq` (723 Byte Git-Diffstat/Terminal-Farbcodes) wurde auf Nutzerauftrag gelöscht.
- PL-02/PL-03 sind vorhanden: `AlbumService.alle(): List<Album>`, `fotosVon(AlbumId): List<Photo>`, Erstellen/Umbenennen mit `NamensErgebnis`, `JsonBestandSpeicher`, `Datenordner`, `DateiBildAblage`. Die ältere Aussage „Dienste fehlen“ unten ist historisch.
- `Main.Start` verdrahtet JSON-Speicher und AlbumService außerhalb der UI. `FrameVaultApp` erhält Dienst/Executor; Navigation lädt im Hintergrund, zeigt Lade-/Leer-/Fehlerzustände und Wiederholung, öffnet per Album-ID und erhält die Auswahl nach Rückkehr/Neuladen. `AlbumNavigationModell` ist nur UI-Zustand, kein paralleler Anwendungsdienst. Veraltete Ergebnisse werden verworfen. `NavigationTestdaten` entfernt, keine Beispiele im Produktionsstart.
- Fotoeinträge nutzen gemeinsame `Photo`-Werte. Übersicht zeigt Namen; Anzahl erst im geöffneten Album, weil `alle()` keine Fotoanzahl liefert. Sicheren Bildzugriff über Foto-ID für spätere Vorschauen mit Robin/Joseph abstimmen. Albumformulare fehlen noch (Tom); manueller Anlegen-/Neustartnachweis blockiert, automatischer JSON-/Service-Neuladetest bestanden.
- Ladepfad in bestehendem JSON-Adapter korrigiert: unzugängliche/ungültige Ordnerpfade nicht als leer behandeln, JSON `null` als beschädigt. Schreibverfahren unverändert; D6 bleibt offen. Keine Löschung, Tags, Mehrfachzuordnung, eigenen Fachregeln oder zusätzliche Speicherung umgesetzt.
- `.\mvnw.cmd verify`: 91 Tests erfolgreich, keine Fehler/Fehlschläge/übersprungen (17 neue Navigationstests + 4 Speicher-Regressionen). Windows 11 amd64, Maven 3.9.11; zunächst Oracle JDK 25. Nach Niklas' Nachinstallation von JDK 21 mit temporärem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1` erneut geprüft: Oracle 21.0.12.1 (`21.0.12.1+1-LTS-4`), `clean` und danach `verify`, alle 34 Anwendungs-/11 Testquelldateien neu kompiliert, dieselben 91 Tests erfolgreich (07.11., 10:05 Uhr Europe/Berlin). Agenten-Fensterstart/Accessibility-Leerzustand nur unter JDK 25 bestätigt; Niklas bestätigt anschließend den manuellen Starttest unter JDK 21. Einzelne Klick-/Fehler-/Neustartszenarien wurden nicht gesondert bestätigt und bleiben offen. Details in `TESTING.md` und `docs/ENTWICKLUNG.md`. Historische manuelle Prüfung durch Niklas vom 06.11. nicht auf diesen Stand übertragen.

## Aktueller Arbeitsstand am 06.11.2026 – PL-05, erster Schritt

- Die tatsächlich vorhandene `REQUIREMENTS.md` ist v2.3 (09.11.2026); sie und `docs/UMSETZUNGSPLAN.md` ersetzen die älteren Versionsverweise unten.
- Auf `feature/pl-05-navigation` zeigt die JavaFX-Oberfläche eine Albumübersicht, die Fotoeinträge eines gewählten Albums und eine Rückkehr zur Übersicht; leere Alben haben einen eigenen Hinweis. Bezug: UC-02/FA-06, Anzeigeanteil von AK-06.1.
- Im geprüften Branch fehlen Anwendungsdienste. Auf Niklas' Auftrag stammen die Daten deshalb ausschließlich aus `ui/NavigationTestdaten.java`, bleiben im Arbeitsspeicher und werden als Testdaten gekennzeichnet. `AlbumNavigation` enthält nur paketinterne Anzeigedaten, keine neuen gemeinsamen Verträge. Die Datenquelle wird in `FrameVaultApp.start` eingesetzt und später ersetzt.
- Dieser Schritt umfasst keine Albumformulare (Tom), keinen Import, Speicherzugriff, Löschung, Tags oder Bildvorschauen. PL-05 insgesamt ist noch nicht fertig.
- `mvnw.cmd verify` war unter Windows mit lokalem JDK 25 und Compilerziel Java 21 erfolgreich (10 bestehende Tests). Die Fotoeintragsansicht wurde visuell gesichtet; die vollständige Klickprüfung bleibt offen, da die Fensterautomation scheiterte. Details und manuelle Prüfschritte: `TESTING.md`, `docs/ENTWICKLUNG.md`. JDK-21-/macOS-Nachweis, menschliches Review und CI dieses Branchstands stehen aus. Commit und Push übernimmt Niklas.

## Aktueller Arbeitsstand am 02.11.2026

- Maßgeblich ist REQUIREMENTS.md v2.1, die finale Arbeitsdatei für den Beginn der konkreten Umsetzung. Ältere Requirements-Dateien und der unten dokumentierte Stand vom 01.10. sind historisch; bei Abweichungen gilt v2.1.
- Desktop-App mit Java 21, JavaFX, Maven-Wrapper, JUnit 5, JSON und lokalen Bildkopien; Entwicklung unter Windows und macOS. Originaldateien bleiben erhalten.
- Zuerst v1.0.0, danach CR-1/Migration für v1.1.0. Die unterschiedlichen Löschregeln je Version sind verbindlich zu beachten. TW-01 ist ohne Auftraggeberfreigabe nicht umzusetzen.
- Aktuelle Abgabe laut Teamklärung: 07.12.2026; der unten genannte ältere Termin 23.11. ist überholt. Keine vorhandene Implementierung oder ausgeführte Tests aus dieser Dokumentationsübernahme ableiten.


- Umsetzungsplan: `docs/UMSETZUNGSPLAN.md` mit vorgeschlagener Aufteilung auf alle fünf Mitglieder, Abhängigkeiten, Reviews und Zielterminen. Erst gemeinsamer Build/Verträge, dann v1.0, anschließend CR-1 und Migration. Plan ist keine Behauptung vorhandener Implementierung oder abgeschlossener Tests.

## Bei Arbeitsbeginn und nach Kontextkomprimierung

- Diese Datei und anschließend `REQUIREMENTS.md` vollständig lesen. Weitere Artefakte nur dann als vorhanden behandeln, wenn sie tatsächlich im Ordner liegen.
- Diese Datei ist das dauerhafte Projektgedächtnis. Bei Änderungen den aktuellen Stand, Entscheidungen, Quellen und offenen Punkte nachführen. Sie ersetzt bei Detailfragen nicht die Originalfolien.
- Auf Deutsch antworten. Antworten kurz, direkt und sachlich halten, sofern der Nutzer nichts anderes verlangt. Kein Lob, keine Beschwichtigung, kein Füllmaterial. Schwache Argumente konkret benennen und begründen. Strategie vor Höflichkeitsfloskeln.
- Nutzerentscheidungen, belegte Kursvorgaben, Lehrbeispiele und eigene Annahmen ausdrücklich auseinanderhalten. Fehlende Auftraggeberantworten niemals erfinden. Für den Projektumfang ist die Projektbeschreibung v3-2 maßgeblich; Folien ergänzen die Methodik. Widersprüche benennen, nicht verdeckt entscheiden.

## Stand am 01.10.2026

- Alle drei Vorlesungs-PDFs (149 Seiten) und die nachgereichte Projektbeschreibung v3-2 (7 Seiten) wurden vollständig gelesen und visuell gesichtet: insgesamt 156 PDF-Seiten.
- `REQUIREMENTS.md` bearbeitet die **Übung auf der gedruckten Folie 9 aus Block 2** (Stakeholder/Systemgrenze) sowie **Seite 13 „Use-Case-Analyse und Ableitung von Anforderungen“**. Es ist noch nicht die vollständige Requirements-v1 des gesamten Blocks.
- In Block 2 sind Folien 8 und 9 vertauscht: **PDF-Seite 8 = gedruckte Folie 9 (Stakeholder-Matrix); PDF-Seite 9 = gedruckte Folie 8 (Kontextdiagramm)**. Auch später weichen PDF-Seiten und aufgedruckte Nummern ab. Quellen deshalb bevorzugt mit PDF-Seite nennen.
- Der Ordner enthält vier PDFs, `AGENTS.md`, `REQUIREMENTS.md` und das Use-Case-Diagramm als SVG/PNG unter `docs/design/`. Bei Erstellung gab es hier kein `.git`, keinen Anwendungscode, kein Build und keine Tests. Kein Commit, Review oder Auftraggebergespräch wurde durchgeführt.
- Moodle-Vorlagen, Teamprotokolle und veröffentlichte Antworten aus den Auftraggeber-Sprechstunden liegen nicht vor. Die Projektbeschreibung liegt inzwischen vor und ist eingearbeitet.
- `REQUIREMENTS.md` v0.5 enthält die Analyse des Ausgangsdiagramms, acht Pflicht-Use-Cases, ein ausgearbeitetes SVG-/PNG-Diagramm mit derselben Mermaid-Textdefinition, UC-05 „Foto hinzufügen“ mit sechs Standardschritten, zwei ausführlichen Alternativen und vier ergänzenden Fehler-/Abbruchfällen sowie FA-01 bis FA-03. Bestätigte Vorgaben, Entwurfsannahmen und offene Fachentscheidungen bleiben getrennt.
- Diagrammdateien: `docs/design/use-case-photo-album.svg` (bearbeitbare Vektorgrafik), `docs/design/use-case-photo-album.png` (3680 × 2900 Pixel). Vom Nutzer ausdrücklich gewünschter Stil: **monochrom wie das Diagramm auf Folie 12, ohne rote Akzente**. Menschlicher Akteur als Strichfigur, technische Akteure mit «actor», echte Ellipsen, Rechteck-Systemgrenze. OPT-01 erweitert UC-08 per «extend»; keine künstlich eingeführten Include-Beziehungen. Grafiken bei Modelländerungen mit REQUIREMENTS.md synchron halten.
- Separat lesbare Use-Case-Beschreibung: `docs/use-cases/UC-05-foto-hinzufuegen.md`. Maßgeblich bleibt der UC-05-Abschnitt in REQUIREMENTS.md; beide Fassungen synchron halten. A3 = ungültige Bilddatei, A4 = Album voll, A5 = Speicherfehler, A6 = Nutzerabbruch. Existenz eines Albums ist eine Vorbedingung, keine Include-/Extend-Beziehung zu „Album erstellen“.
- Aktuelle IDs: UC-01 Album erstellen, UC-02 Album anzeigen, UC-03 Album umbenennen, UC-04 Album löschen, UC-05 Foto hinzufügen, UC-06 Foto anzeigen, UC-07 Foto entfernen, UC-08 Foto beschreiben; OPT-01 optionale KI-Beschreibung. Nur UC-05 ist bisher ausführlich beschrieben.
- FA-01 = neues Foto nach erfolgreichem Hinzufügen anzeigen (UC-05/S6); FA-02 = Duplikat ablehnen, Grund anzeigen, Album unverändert lassen (UC-05/A1); FA-03 = Hinzufügen auf bestehendes geöffnetes Album beschränken (UC-05/V1, Annahme A-03). A2 ist der Alternativablauf „Datei nicht lesbar“. Nicht mit Annahme A-02 verwechseln.
- A-03 übernimmt das geöffnete Zielalbum aus dem Folienbeispiel; noch keine bestätigte Sprechstundenentscheidung. A-04 ordnet die optionale KI-Erweiterung „Foto beschreiben“ zu. Identitätsdefinition, erlaubte Formate und Kapazität bleiben offen (O-01). Nächster Gesamtstand braucht weitere FA, 3–5 NFA, zweiten Use Case und Akzeptanzkriterien.
- Die Akteurfrage auf Seite 13 ist nicht eindeutig: Das unverdeckte Diagramm (PDF-S. 14) klassifiziert nicht primär/sekundär. Nach der festgelegten Systemgrenze sind Dateisystem und optionaler KI-Dienst zulässige externe unterstützende Akteure; die eigene Speicheranbindung ist intern. Keinen pauschalen UML-Fehler erfinden. „Eingaben validieren“ wurde als interner Prüfschritt aus der fachlichen Zielübersicht entfernt.

## Quellen und Orientierung

| Datei | Umfang | Inhalt und wichtige Fundstellen (PDF-Seiten) |
| --- | --- | --- |
| `Block1-Vorgehsmodelle.pdf` | 48 Seiten | Kursfahrplan S. 2; Photo-Management-Challenge S. 8–11; Wasserfall, iterativ/inkrementell, Prototyping S. 13–24; Agiles Manifest, Scrum, Kanban, Skalierung S. 25–40; Vergleich und KI-Diskussion S. 41–47. |
| `Block_2_Requirements_Engineering.pdf` | 56 Seiten | Stakeholder/Systemgrenze S. 7–9; Use Cases und Ableitung S. 11–21; SOPHIST S. 23–33; Akzeptanzkriterien, Clinic, Review S. 35–42; KI/Agenten/Skills/MCP S. 44–52; Auftraggeber und Abgabe S. 53–55. |
| `Block_3_Entwurf_und_Entwurfsmuster.pdf` | 45 Seiten | Schichten und Entwurfsprinzipien S. 7–15; Nomen-Analyse/CRC/Klassen S. 17–21; Sequenzen S. 23–25; Patterns S. 27–35; KI-Architektur S. 37–39; ADR, Review und Abgabe S. 40–44. |
| `SE_II_1_Projektbeschreibung_Photo_Album_v3-2.pdf` | 7 Seiten | Verbindlicher Projektauftrag: Organisation/Meilensteine §§ 3–4, Pflichtfunktionen § 5.1, Geschäftsregeln § 5.2, Technik § 6, RE § 7, Architektur § 8, Git/CI § 9, Tests § 10, CR/Refactoring §§ 11–12, KI § 13, Risiken/Abgabe/Bewertung §§ 14–18. |

Kurs: DHBW Heilbronn, Software Engineering II.1, WS 2026/27, Dr. rer. nat. Ana Nicolaescu. Durchgängiges Gruppenprojekt **Photo Album**: Fotoalben erstellen und verwalten, Zielgruppe Jugendliche und junge Erwachsene. Jeder Block liefert prüfbare Artefakte ins Repository.

**Auftraggeberin ist die Dozentin** (§ 4), in der Rolle des beauftragenden Unternehmens. Ihre Antworten gelten für alle Teams und werden in Moodle veröffentlicht. „Das entscheiden Sie“ erlaubt eine dokumentierte Teamannahme. Zusatzfeatures bringen keine bessere Bewertung; nachvollziehbare Qualität und kontrollierte Änderungen zählen. Die Folien verweisen auf eine ältere Gliederung: Pflichtfunktionen/Geschäftsregeln stehen in v3-2 in **5.1/5.2**, nicht 4.1/4.2.

## Systemumfang und offene Fachentscheidungen

- Zum System gehören Albumverwaltung, Fotoverwaltung, Geschäftsregeln und Oberfläche. Menschen, Dateisystem/Speicherdienst und externe Dienste liegen außerhalb der fachlichen Systemgrenze. Der eigene Code zur Speicheranbindung gehört trotzdem zur Anwendung.
- Druck- und Bezahldienste sind laut Block 2, PDF-S. 9 außerhalb des Auftrags. Die DM-Integration aus Block 1 ist ein Beispiel der Erhebungsübung, keine bestätigte Pflichtfunktion.
- Pflichtfunktionen (§ 5.1): Album erstellen/anzeigen/umbenennen/löschen; Fotos hinzufügen/anzeigen/entfernen; Titel bzw. Beschreibung vergeben; ungültige Eingaben und definierte Fehler mit fachlicher Meldung und unverändertem Zustand behandeln.
- KI-Umsetzung ist optional; KI-Komponentenentwurf und Eval-Set sind Pflicht (§§ 8/10). Authentifizierung, Cloud, Container, Microservices, externe APIs, Chat, Bezahlung und Datenbanken sind nicht verpflichtend (§ 6). Zusätzliche Technologien brauchen eine fachliche Begründung im ADR und CI ohne manuelle Installation.
- Technik (§ 6): **Java 21**, Maven oder Gradle **mit Wrapper**, Dependency Management, **JUnit 5**, CI mit Build/Tests je PR, Git mit geschütztem `main`, PRs und Reviews, lokale Datenhaltung im Dateisystem mit dokumentiertem Format. UI: JavaFX, Swing oder Konsole. Build-Werkzeug, UI-Technik und Dateiformat sind noch nicht gewählt. Paketstruktur laut Block 3: `domain`, `application`, `infrastructure`, `ui`.
- § 5.2 bestätigt: Albumname nicht leer und mit definierter Länge, begrenzte Fotoanzahl je Album, begrenzte Titel-/Beschreibungslänge, keine identischen Fotos mehrfach im selben Album. **Konkrete Werte, Identitätsdefinition und Dateitypen sind ausdrücklich beim Auftraggeber zu erfragen.**
- Block 2, PDF-S. 39 nennt als Sprechstundenregeln 100 Fotos und 100 Zeichen für Fototitel; Block 3, PDF-S. 7/12 nennt Albumnamen von 1–50 Zeichen und zeigt einen Inhalts-Hash. Diese sind vorhandene Quellenhinweise, aber mangels Moodle-/Teamprotokoll noch nicht als bestätigte Auftraggeberentscheidungen für das Team dokumentiert. Nicht ungeprüft festschreiben; Name, Titel und Beschreibung getrennt behandeln.
- JPEG/PNG, 20 MB, 2 Sekunden, Löschung innerhalb 24 Stunden und KI-Timeout 5 Sekunden erscheinen als Beispiele. Nicht ohne bestätigte Übernahme als Projektvorgaben ausgeben. Leerzeichenbehandlung und Zeichenbegriff ebenfalls präzisieren.
- Löschsemantik klären: Block 2, PDF-S. 30/32 beschreibt physische Aufbewahrung bis zum Entfernen aus dem letzten Album. Block 3, PDF-S. 25 nennt Albumlöschung mit Bestätigung und Mitlöschen enthaltener Fotos. Mehrfachzuordnung, Originaldateien, Anwendungskopien und Löschfehler müssen widerspruchsfrei geregelt werden.
- Folienbeispiele nicht blind kopieren: Block 3, PDF-S. 17 nennt `1..100`, das Klassendiagramm auf S. 20 `0..100`. Leere Alben erfordern die Untergrenze 0. Beispielcode auf S. 12 setzt den Namen `final`, während spätere Entwürfe Umbenennen vorsehen.

## Arbeitsweise aus Block 1

- Inkrementell = Funktionsumfang schrittweise erweitern; iterativ = vorhandene Lösung durch Feedback verbessern.
- Prototypen dienen Anforderungsklärung, Machbarkeit und frühem Feedback. Wegwerfprototyp und evolutionären Prototyp unterscheiden.
- Scrum arbeitet in Sprints; Product Owner verantwortet Produktwert und Product Backlog. Unfertige Einträge zählen nicht zum fertigen Inkrement und gehen zurück ins Product Backlog.
- Kanban visualisiert den Arbeitsfluss, begrenzt parallele Arbeit und verbessert den Flow kontinuierlich. Vorgehensmodell passend zum Projekt wählen und begründen; keines ist hier bereits als Teamentscheidung festgelegt.

## Regeln für Requirements

- Funktionale Anforderungen (FA) aus Use-Case-Vorbedingungen, Systemschritten, Alternativen und Nachbedingungen ableiten. Keine Features zum Auffüllen einer Quote erfinden.
- FA beschreiben beobachtbares Systemverhalten; nichtfunktionale Anforderungen (NFA) enthalten Qualitätsmerkmal, Messgröße und Messbedingung.
- Satzschablonen: „Das System muss …“, „Wenn …, muss das System …“, „Das System muss der Nutzerin die Möglichkeit bieten, …“ oder „Das System muss fähig sein, … von/an … zu …“.
- `muss` = verbindliche Abnahme; `sollte` = begründbar abweichbarer Wunsch; `wird` = zukünftige Absicht. Ein Entwurf mit „muss“ ist erst nach fachlicher Bestätigung eine beschlossene Projektanforderung.
- SOPHIST: aktiv formulieren, Verben statt Substantivierungen, Universalwörter prüfen, Vergleiche vervollständigen, unklare Adjektive messbar machen, Bedingungen und Mengen nennen.
- Stabile IDs verwenden: `SH-xx` für Stakeholderbedarfe, `UC-xx` für Use Cases, `FA-xx` für funktionale Anforderungen; später `NFA-xx`, `AK-xx.n`, `TC-xx.n`. Vorhandene IDs nicht mit den Beispielnummern aus den Folien überschreiben. Bedarf → Use Case → Anforderung → Akzeptanzkriterium → Test nachvollziehbar verknüpfen.
- Given/When/Then: Ausgangszustand, eine auslösende Aktion, beobachtbares Ergebnis. Normal-, Fehler- und relevante Grenzfälle berücksichtigen. Für die Geschäftsregelübung mindestens drei Kriterien je gewählter Regel.
- Validierung prüft fachliche Richtigkeit und Nutzen; Verifikation prüft die Übereinstimmung mit der Spezifikation.

## Zielartefakte und spätere Abgaben

| Block | Erwartetes Ergebnis |
| --- | --- |
| 1 | Team, Repository, `README.md`, begründetes Vorgehen und erste Anforderungserhebung/Prototypen; Tag `block-1`. |
| 2 | `REQUIREMENTS.md` v1: Stakeholder + Kontextdiagramm, 6–10 FA, 3–5 messbare NFA, zwei vollständig beschriebene Use Cases einschließlich Alternativen, Akzeptanzkriterien für alle Muss-Anforderungen, Auftraggeberentscheidungen und offene Fragen. |
| 2 ergänzend | UI-Prototyp für beide Use Cases unter `docs/`; Peer-Review-Issue und Einarbeitung; `AI_USAGE.md` mit Aufgabe, Werkzeug, Ergebnis, Bewertung und Entscheidung. „Grill me“-Durchlauf mit mindestens einem begründet verworfenen Vorschlag. User Stories im `Issues.md`-Backlog. |
| 3 | `ARCHITECTURE.md` mit Komponenten, Verantwortlichkeiten, Schnittstellen und Begründungen; CRC-Material und Klassen-/Sequenzdiagramme unter `docs/design/`; Sequenz „Foto hinzufügen“ mit Duplikat-Fehlerpfad; mindestens ein ADR unter `docs/adr/`. |
| 3 ergänzend | Review einarbeiten, Tag `block-3`; Projektgerüst und grüner Build; Teamzugriff auf GitHub und PR-Pflicht für `main`; zweiter KI-Nutzungsfall zum Klassendiagramm-Review mit begründet übernommenem und verworfenem Vorschlag. |
| 4 | Pflichtfunktionalität, Build, PRs/Reviews/CI, `AGENTS.md`, versionierte Prompts/Skills/Modellkonfiguration; `CHANGELOG.md`, Release `v0.1.0`, Tag `block-4`. |
| 5 | `TESTING.md`, mindestens 10 Unit- und 2 Integrationstests, Blackbox-Ableitung, Usability-Protokoll, Security-/Performancetests und KI-Eval-Set; Tag `block-5`. |
| 6 | JaCoCo-Coverage je Schicht interpretieren; vor CR-Umsetzung `CHANGE_REQUEST.md` mit Impact Analysis und anschließendem Rückblick; verhaltensneutrales Refactoring in `docs/REFACTORING.md`; Regressionstests; Release `v1.1.0`, Tag `block-6`. |
| 7 | `RISK_ANALYSIS.md`, begründete Release-Entscheidung und Abschlusspräsentation als PDF in `docs/presentation/`; verbindlicher Tag `final`. |

Zwischenstände per `block-1` bis `block-6`, vorgeschlagen jeweils am Vorabend des Folgeblocks. **Finale Abgabe spätestens 23. November 2026** (`final`; Jahreszahl aus WS 2026/27). Weitere Pflicht-Tags: `v0.1.0`, `v1.0.0` für Pflichtfunktionalität, `v1.1.0` nach CR. Der jeweilige Tag wird bewertet; Verbesserungen bis `final` zählen für die Endbewertung. Lehrübungen mit Peer-Teams oder Auftraggebern nicht als erledigt dokumentieren.

## Git-, Test- und Abschlussregeln aus dem Projektauftrag

- Jede Änderung im späteren Projekt-Repository: Issue → Branch → PR → Review → CI → Merge. Mindestens ein dokumentiertes Code Review je Person; substanzielle Teambeiträge in der Git-Historie. Konventionelle Commits mit Anforderungs-/Issue-ID; keine bloßen „fix“-/„WIP“-Commits auf `main`. Agenten-PRs erhalten `ai-assisted` und denselben Reviewprozess.
- Unit-Tests müssen fachliche Normal-, Fehler- und Grenzfälle prüfen; Fehlerfälle auch auf unveränderten Zustand testen. Integrationstests nutzen echte Infrastruktur und beantworten eine fachliche Frage. Akzeptanzkriterium → Blackbox-Verfahren → Testmethode verknüpfen.
- Blackbox-Vorgabe ist innerhalb der Quelle uneinheitlich: Meilensteintabelle § 3 fordert zwei Verfahren; § 10 mindestens eines, empfohlen zwei. **Zwei einplanen**, damit beide Stellen erfüllt sind. Weitere Nachweise: JaCoCo je Schicht, Usability-Protokoll, Dateieingabe-Sicherheit, Performance-Messung zu einer NFA, Regressionstests, Eval-Set auch bei nur entworfener KI.
- Change Request wird erst in Block 6 bekannt gegeben. Zuerst betroffene FA/AK, Modell/Architektur/ADRs, Regression/neue Tests, Risiken, Aufwand und Reihenfolge analysieren; danach umsetzen und Schätzung mit tatsächlichem Aufwand vergleichen. Inhalt nicht vorweg erfinden.
- Refactoring: Ausgangssituation mit Klasse/Metrik/Smell belegen; Problem, Schritte mit jeweils grünen Tests, Ergebnis und Absicherung dokumentieren. Verhaltensneutrale Commits von fachlichen Änderungen trennen. Verbindlicher Pfad nach §§ 12/15: `docs/REFACTORING.md`.
- `RISK_ANALYSIS.md`: mindestens drei Risiken (darunter Produkt- und Projektrisiko), Wahrscheinlichkeit/Auswirkung/Begründung, Maßnahmen mit Verantwortlichen, 4–6 belegte Quality Gates, Rollout/Migration/Rollback, KI-Governance, Entscheidung ja/nein/unter Bedingungen.
- Vollständige Abgabe (§ 15): `README.md`, `REQUIREMENTS.md`, `ARCHITECTURE.md`, `TESTING.md`, `CHANGE_REQUEST.md`, `docs/REFACTORING.md`, `AI_USAGE.md`, `RISK_ANALYSIS.md`, `AGENTS.md`, `CHANGELOG.md`, `docs/adr/`, `docs/design/`, `docs/presentation/`, Code/Tests, Build-Wrapper, CI und Pflicht-Tags.
- Bewertung: Projekt 50 %, Präsentation/Diskussion 30 %, aktive Teilnahme 20 %. Projektpunkte: RE 15, Architektur 20, Implementierung 20, Tests 25, Prozess/Git/CI 10, Weiterentwicklung/Reflexion/KI 10. Präsentation: 10 Minuten + 5 Minuten Diskussion, maximal 8 Folien, Demo maximal 90 Sekunden; alle tragen substanziell bei und erklären das Gesamtprojekt.
- Teamgröße ist uneinheitlich genannt: Übersicht/Präsentation vier Personen, § 3 drei bis vier. Tatsächliche Zuteilung nicht erfinden.

## Entwurfsregeln aus Block 3

- Schichten: UI nimmt Eingaben an; Anwendung koordiniert Use Cases und definiert Ports; Domäne schützt Geschäftsregeln; Infrastruktur implementiert Speicher-/Hashing-/KI-Anbindungen.
- Abhängigkeiten nach innen: UI → Anwendung → Domäne; Infrastruktur implementiert Anwendungsports. Die Domäne kennt weder UI noch Dateisystem noch KI.
- Geschäftsregeln an genau einer fachlich zuständigen Stelle halten. `Album` prüft Kapazität und Duplikate; UI und Repository dürfen diese Verantwortung nicht übernehmen.
- Sammlungen kapseln; keine veränderbare interne Fotoliste herausgeben. Fachliche Fehler durch den Use Case in UI-Ergebnisse übersetzen. Speicherfehler dürfen keine erfolgreichen Teilzustände hinterlassen.
- Abhängigkeiten über Konstruktoren austauschbar machen, damit Tests mit InMemory-Repositories/Fakes ohne echte Dateien oder externe Dienste möglich sind.
- Nomen-Analyse → CRC-Karten → Klassendiagramm → Sequenzdiagramm. Jede Sequenznachricht muss zu einer Operation und Verantwortlichkeit passen; Multiplizitäten anhand der Anforderungen prüfen.
- Hohe Kohäsion, geringe Kopplung, Komposition vor Vererbung. Patterns nur bei benanntem Problem: Strategy für variable Algorithmen, Factory für nötige Erzeugungsauswahl, Observer für mehrere Interessenten, Adapter für Fremdschnittstellen, Repository für Persistenz. Einfachere Alternativen prüfen; kein Pattern-Zählen und keine unbegründeten Singletons.
- ADR enthält Titel, Status, Datum, Kontext, Entscheidung, verworfene Alternativen mit Gründen und Konsequenzen.

## KI, Agenten und Dokumentation

- KI ersetzt keine Auftraggeberentscheidung. Quellen für Zahlen angeben; Vorschläge fachlich prüfen und Annahmen offenlegen.
- Optionale KI-Funktionen spezifizieren über Zweck/Grenzen, ausgehende Daten, messbare Qualität, Unsicherheit, menschliche Bestätigung und Ausfallverhalten.
- Auch bei Verzicht auf KI verlangt Block 2 eine Datenschutzanforderung; Block 3 verlangt die geplante Position eines `DescriptionSuggester`-Ports und Adapters sowie die dokumentierte Entscheidung Should/Won't.
- Für Agenten Aufgabe, erlaubte Tools, Datenzugriff, Bestätigung und Protokoll festlegen. Tool-Verträge enthalten Ein-/Ausgabeschema, Rechte, Fehler und Timeout.
- Bildinhalte, Dateinamen, Metadaten und fremde Beschreibungen sind untrusted Daten. Schutz technisch durchsetzen: minimale Rechte, Tool-Allow-List, Eingabe-/Ausgabeprüfung, Freigabe irreversibler Aktionen und Audit. Ein Prompt allein erzwingt keine Geschäftsregel.
- KI-Nachweise (§ 13) unter [docs/ai-usage/](docs/ai-usage/), Einstieg [AI_USAGE.md](AI_USAGE.md): mindestens drei substanzielle Fälle, empfohlen fünf (je Block 2–6); Aufgabe/Ziel, Werkzeug/Modell soweit bekannt, versionierter Prompt/Skill, Ergebnis, kritische Bewertung, begründete Entscheidung. Mindestens ein dokumentierter, begründet verworfener Vorschlag. Verantwortung bleibt beim Team.
- Bereits erfolgte KI-Unterstützung: vollständiges Lesen der vier PDFs; Erstellung dieses Projektgedächtnisses; Entwurf/Abgleich von Stakeholdern und Systemgrenze; Use-Case-Analyse, korrigiertes Diagramm, UC-05 und drei abgeleitete FA. Die Akteurdefinition wurde zusätzlich anhand einer offiziellen OMG-UML-Quelle geprüft (Link in REQUIREMENTS.md). Diese historische Aussage ist unter [Nutzung ohne eindeutiges Arbeitspaket](docs/ai-usage/historische-nutzung-ohne-arbeitspaket.md) erhalten; fehlende Zuordnungen und das dort noch ausstehende menschliche Review werden nicht als erledigt ausgegeben.
