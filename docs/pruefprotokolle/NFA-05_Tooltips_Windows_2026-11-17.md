# NFA-05 – Tooltip-Kandidat und offene Windows-Vergleichsläufe, 17.11.2026

**Datierter Fortsetzungsnachtrag:** Die Entsperrung, tatsächlichen Vergleichs-/Profilwerte und der abschließende vollständige Verify sind im [Folgebericht](NFA-05_Tooltips_Windows_2026-11-17_Vergleich.md) dokumentiert. Die nachstehenden Vorbereitungsangaben bleiben als damaliger Stand erhalten.

**Lokaler Versuch, keine Performancefreigabe.** Der Produktkandidat erzeugt einen Tooltip erst bei Hover/Fokus und verwendet dieselbe Instanz pro Kachel erneut. Vollständiger Titel, Originaldateiname und Beschreibung stehen unabhängig davon im zugänglichen Text. Beim Recycling werden Popup und Inhalt geleert, vor Anzeige eines anderen Fotos aktualisiert. Auswahl, Tastatur, Einzelansicht und Bildladepfade wurden nicht umgebaut.

## Festgehaltene Stände

- Neuer Branch `feature/pl-05-tooltip-bei-bedarf`, Worktree `tooltip-20261117`, von frisch abgerufenem main **`ddad2838adaa10fc02272d8da3a7905b24926197`**. #33 und #34 sind gemergt, #32 und #35 zu Arbeitsbeginn offen. Produktionskandidat **`b96efecb4216eed36fba2ba915863efe506c05b5`** (nur KachelGalerie und zwei neue Fensterregressionen).
- Erneut geprüfter Werkzeugstand #32: **`7f64f778f8ff5887c0b7a0e33df55e2f6a1b6867`**. Produktionscode identisch zum genannten main, alle sechs Werkzeugquellen unverändert gegenüber `45f0895`. [Erneutes Approve](https://github.com/tgl234/photo-album-se/pull/32#pullrequestreview-5936699252); alle drei CI-Checks dieses Heads grün.
- Separater lokaler Mess-Worktree `tooltip-messung-20261117`, Branch `docs/nfa05-tooltip-vergleich`: **`7fface7e14dcefadc58669cdd68a4ec76b343cfc`**, Werkzeugstand plus ausschließlich dem Produktkandidaten. Kein Diagnosecode im Produktbranch, keine Änderungen nach #32/#33 gepusht. Als Vergleich A dient der unveränderte `7f64f77`, als B `7fface7`.
- Diagnoseprotokoll **`d2e88efb1c41343d7c0fabd6994f2762697a808b`**, Beleg **`a216a50a24a547081c21926200bd3def6001d2c5`**, und sämtliche Vorreihen bleiben im bestehenden Worktree `nfa05-diagnose-20261116`. Beide Vorabserien aus **`ef6456fbf259c0eee75781ee2af6050de70f3d20`** bleiben im Worktree `nfa05-windows-20261116`. Keine historischen Messungen hier als neue Läufe wiederholt dokumentiert.

**Integrationsnachtrag:** Lennart hat #32 nach dem erneuten Review gemergt. Neuer `origin/main` **`eac22ce4e6ea0fe88cf9dcf4a39024e8a72935c7`** im Produktbranch übernommen. Einziger Konflikt TESTING; sämtliche Abschnittsblöcke beider Eltern vor weiteren Nachträgen vollständig und genau einmal erhalten. `src/main` und `pom.xml` entsprechen exakt der festgehaltenen Messkombination `7fface7`, die sechs Werkzeugquellen weiterhin `7f64f77`. Somit kein neuer Produktionscode gegenüber dem geprüften Kandidaten. Keine neuen Messwerte oder Wiederholung der offenen Mausprobe durch den Merge behauptet.

## Tatsächlich geprüft

- JDK **21.0.12.1+1-LTS-4**, Maven **3.9.11**, JavaFX **21.0.6**, Windows 11 Home **10.0.26300 amd64**. JAVA_HOME/PATH nur im gestarteten Prozess geändert.
- #32: vollständiger `verify -Dframevault.javafxTests=true -DreuseForks=false`: **319 Definitionen, 317 bestanden, 0 Fehler/Fehlschläge, zwei gesonderte Opt-ins ausgelassen** (Serienwerkzeug und Bildschirmkalibrierung), Ende **11:21:37 Europe/Berlin**, 3:25 min. Produktionsgleichheit, unveränderte Werkzeugquellen und sämtliche 23/27 historischen TESTING-Blöcke beider Eltern jeweils vollständig und genau einmal geprüft; 74 relative Links/12 Anker gültig.
- Gemeinsames ZIP `C:\Users\nikla\Downloads\nfa05-bestand-v2.zip`: SHA-256 **`553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf`** stimmt. Vorhandener entpackter Bestand unter `.review-artifacts/20261116-nfa05-windows/bestand-v2`: vollständiger Java-Werkzeugcheck aller 1.000 Fotos erfolgreich, Ende **11:23:53**, ein Test. Manifest **`e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf`**. Keine neuen Bilder erzeugt.
- Neue Accessibility-Regression mit echten JavaFX-Zellen: alle **1.000 eindeutigen Foto-IDs** samt vollständigem Titel/Dateinamen/langer Beschreibung durchlaufen; keine Tooltip-Instanz an den nur durch Accessibility angeforderten Kacheln. Ein Test erfolgreich, Ende **11:29:28**, 24,425 s einschließlich Maven. Kein Screenreader-End-to-End-Nachweis.
- Produktkandidat `b96efec`: `verify` mit JavaFX-Opt-in/getrennten Forks und Selektor `*Test,!KachelTooltipJavaFxTest#ersterMaushinweisWirdBeimRecyclingGeschlossenAktualisiertUndWiederverwendet`: **276 bestanden, 0 Fehler/Fehlschläge/übersprungen**, Ende **11:32:47**, 2:39 min. Darin elf Galerie-Fensterausführungen (30/1.000 Fotos, Auswahl/Einzelansicht, Scrollen/Größenwechsel, Tastatur, Platzhalterkontrast), Main und verspätete Modellantworten sowie die neue Accessibility-Probe. Der Selektor erfasst neben dem absichtlich ausgenommenen nativen Maustest auch die 33 verschachtelten Importfälle nicht; kein vollständiger Standard-Verify behauptet. Diese Importfälle werden gesondert nachgeholt. Ein abschließender Default-Verify einschließlich Maus bleibt erforderlich.
- Erster kombinierter Tooltip-Testlauf: **ein Erfolg, ein Fehlschlag** („Maushinweis nicht sichtbar“). Windows meldete eine gesperrte Sitzung. Zusätzlich hatte die erste Testhilfe keine Bildstatuswerte geliefert und dadurch FX-Ausnahmen ausgelöst; auf echte `BildAnzeige`-Werte mit `FEHLT` korrigiert. Der Maustest bleibt ausdrücklich offen; sein Fehlschlag wird nicht ausschließlich dem Sperrbildschirm zugeschrieben. Keine Tooltip-Sichtprüfung behauptet.
- Aktuell belegte Energiebedingungen: Netzbetrieb, Battery Saver 0, Akku 99 %, **Ausbalanciert**, GUID `381b4222-f694-41f0-9685-ff5bb260df2e`. Windows-Sitzungsflag **0 (gesperrt)**. Keine neuen Mess-JVMs unter diesen unbrauchbaren Bildschirmbedingungen gestartet. Entsperren und ungestörtes Fenster per Rückfrage angefordert.

Rohlogs, Ausgangszustände/Protokollhashes, Reviewtext und vorbereitete Aufrufe liegen im Arbeitsbereich unter `.review-artifacts/20261117-tooltip/`. Der erste falsch gequotete Maven-Aufruf scheiterte vor dem Build; erfolgreicher #32-Lauf danach mit korrekt übergebenen Eigenschaften. Nicht als Testfehler des PRs gewertet.

**Nachgeholt:** `mvnw.cmd -B '-Dtest=ImportServiceTest*' test`: **33/33 erfolgreich**, Ende **11:33:57**, 6,163 s. Damit 276 + 33 erfolgreiche Ausführungen; nativer Maustest und abschließender unbeschränkter Verify bleiben offen.

## Vergleich und verbleibender Rückstau

| Vergleich am neuen Produktkandidaten | Status |
| --- | --- |
| Vier frische JVMs A und vier B, Reihenfolge A/B/B/A/A/B/B/A | Offen; keine Zeiten erhoben |
| Getrennte JFR-Diagnose, A/B/B/A | Offen; Profiler nur kompiliert, Laufpfad noch nicht am freien Desktop validiert |
| Erster Maushinweis, Wiederverwendung, Foto-/Leerwechsel | Offen; native Mausprüfung erfordert freien Desktop |
| Formale Mac-/Windows-Zehnerserien | Offen, erst auf gemeinsam festgelegtem integriertem Commit |

Historischer Beleg `a216a50`: 1.000 Tooltip-Konstruktionen / 632,0 ms gegenüber null, längste Decoder-FX-Wartezeit 2784,8 gegenüber 2168,9 ms, größter CSS-Aufruf 1253,2 gegenüber 1224,7 ms. Das war eine Diagnosevariante ohne Tooltip-Hilfe, kein Messwert des jetzigen funktionsfähigen Kandidaten. Die verbliebene CSS-/Zellmaterialisierung ist daher weiter gezielt zu prüfen. Ohne neue A/B-Zeiten keine belegte Verbesserung oder neue Lücke zum Zwei-Sekunden-Ziel nennen. Die frühere kontrollierte Vorabserie bleibt 3,90–4,26 s / 0 von 10; spätere JFR-Werte bleiben eigene Diagnosereihen.

## Fortsetzung auf dem entsperrten Rechner

Netzteil angeschlossen, Ausbalanciert, dieselbe Anzeige wie im früheren Protokoll: native 2880×1800, 200 % Skalierung. Die App-Szene muss **1280×800 logische Pixel** haben, einschließlich Bedienung/Innenabständen, ohne OS-Rahmen. Der Vergleichsrunner prüft 200 % aus jedem Ergebnis und Energie-/Entsperrbedingungen pro Sekunde; keine globalen Einstellungen werden geändert. Abweichungen machen den Lauf ungültig. Fenster unüberdeckt lassen, währenddessen keine andere App fokussieren.

PowerShell aus dem Arbeitsbereich `Projekt_Fotoalbum`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
Push-Location '.review-worktrees\tooltip-20261117'
.\mvnw.cmd -B verify '-Dframevault.javafxTests=true' '-DreuseForks=false'
if ($LASTEXITCODE -ne 0) { Pop-Location; throw 'Fensterprüfung fehlgeschlagen' }
Pop-Location
# Erst nach erfolgreicher Maus-/Fensterprüfung:
python .review-artifacts/20261117-tooltip/compare_series.py
```

Vorbereiteter Runner startet pro Lauf eine frische JVM (`-Xms256m -Xmx1024m`), unverändertes Werkzeug und Originalsichtkriterien, 10-s-Beobachtungsfrist, ohne JaCoCo/geerbte Java-Zusatzoptionen. Jede Ergebnisdauer enthält die Bildschirmaufnahme/Auswertung, keine Zeit wird abgezogen. Derselbe bereits geprüfte v2-Bestand wird vor/nach der Serie nach Hashmanifest kontrolliert. OS-Dateicache wird nicht geleert; wechselnde Reihenfolge begrenzt den Reihenfolgeeffekt, Temperatur/Hintergrundlast bleiben mögliche Störgrößen.

JFR-Proben separat: lokaler Agent außerhalb des Produktcheckouts erfasst verschachtelte CSS-/Layout-/Tooltip-/UIA-Phasen und Decoder-Rückmeldungen. Anker beim Eintritt in `Button.fire`, unmittelbar nach dem offiziellen Start; die offizielle Messuhr und das Sichtende bleiben unverändert. Profile/Marken verursachen zusätzlichen Aufwand und gehören nicht in die uninstrumentierten Vergleichswerte. Überlappende/geschachtelte Phasen nicht addieren. Skript, Argumente, Energieprotokoll und Roh-JFRs pro Lauf sichern; nach Erhebung Profile auf CSS-Rückstau und erste 30 Decoder auswerten sowie PNGs sichten. Die vorbereitete Instrumentierung ist noch kein tatsächlich ausgeführter Profilnachweis.

Erst nach bestätigtem Nutzen und grüner vollständiger Maus-/Fensterprüfung Folge-PR nach main veröffentlichen und Lennart (`Nufner`) anfragen. #35 bleibt bei Tom und Lennart: auf geprüftem main baut `Main` noch keinen `DateiAenderungskoordinator`, `AlbumService` schreibt direkt. Die spätere Importoberfläche muss denselben produktiv angebundenen Koordinator verwenden; hier wurde kein Import-/Löschcode verändert.
