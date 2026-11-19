# NFA-05 – bedarfsgesteuerte Tooltips, Windows-Vergleich am 17.11.2026

**Ergebnis:** Der kleine Produktfix vermeidet die vorzeitige Popup-Erzeugung und erhält die Metadatenhilfe. Vier zeitnahe A/B-Paare mit unverändertem Sichtwerkzeug zeigen B jeweils schneller, im Mittel **416 ms / 8,8 %**. Die Paarabstände streuen stark; keine statistische Absicherung und keine NFA-05-Freigabe. B braucht **4,223–4,371 s**, also noch **2,223–2,371 s über dem Ziel**, **0/4 ≤2 s**. Der nachfolgende CSS-/FX-Rückstau bleibt belegt.

## Stände, Produktänderung und Bedingungen

- Ausgangs-main **`eac22ce4e6ea0fe88cf9dcf4a39024e8a72935c7`** mit #33, #34 und dem inzwischen von Lennart gemergten #32. Neuer Produktbranch `feature/pl-05-tooltip-bei-bedarf`; geprüfter integrierter Produktstand **`462d1d75ce2b84d2c6f214623f02a32ba52ce283`**, Produktcode aus **`b96efecb4216eed36fba2ba915863efe506c05b5`**. Danach nur Dokumentation ergänzt. Keine Änderungen in #32/#33 gepusht.
- A: **`7f64f778f8ff5887c0b7a0e33df55e2f6a1b6867`**, Produktionscode identisch zu main. B: **`7fface7e14dcefadc58669cdd68a4ec76b343cfc`**, derselbe Stand plus dem Produktfix. Eigener Mess-Worktree. Produktionsquellen/Build exakt gleich zum integrierten Produktbranch, sechs Werkzeugquellen bytegleich zum erneut freigegebenen #32. Beide Vergleichscheckouts sauber, keine Diagnoseeigenschaft im Produktcode.
- `KachelGalerie.Kachel`: Tooltip erst bei Hover/Fokus anlegen, Instanz pro Kachel wiederverwenden. Titel/Dateiname/Beschreibung bleiben unabhängig im zugänglichen Text und in der Einzelansicht. Beim Recycling alten Popup schließen, Inhalt und zugänglichen Text leeren, bei anderem Foto vollständig aktualisieren. Auswahl, Tastatur, Einzelansicht und Lade-/Anfrageschutz nicht umgebaut.
- **JDK 21.0.12.1+1-LTS-4**, JavaFX **21.0.6+3**, frische JVM je Lauf, `-Xms256m -Xmx1024m`, ohne JaCoCo/geerbte Java-Zusatzoptionen. Dasselbe unveränderte v2-ZIP mit 1.000 Bildern: SHA-256 **`553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf`**, Manifest **`e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf`**. Vorhandenen Bestand verwendet, nicht neu erzeugt; vollständiger Java-Bestandscheck davor und nach allen Läufen erfolgreich, letzter Ende **13:08:53 Europe/Berlin**.
- Lenovo **83DJ**, Intel **Core Ultra 7 155H**, 16 Kerne/22 Threads, **33.752.997.888 Byte RAM**, Windows 11 Home **10.0.26300 amd64**. JavaFX-Bildschirm 1440×900 logisch bei Scale 2, entsprechend 2880×1800 nativ/200 %. Szene **1280×800 logisch**, mit Bedienung/Innenabständen, ohne OS-Rahmen.
- Gültige Vergleichs-/Profilreihen pro Sekunde überwacht: **Netzbetrieb**, Battery Saver 0, **Ausbalanciert** (`381b4222-f694-41f0-9685-ff5bb260df2e`), entsperrte Sitzung. Keine globale Einstellung geändert. OS-Dateicache nicht geleert; Temperatur, CPU-Turbo, Hintergrundlast und Umfang nativer Accessibility-Anfragen nicht festgehalten. Wechselnde Reihenfolge begrenzt den Reihenfolgeeffekt, beseitigt diese Streuquellen nicht.

## Uninstrumentierter Vergleich – alle Einzelwerte

Unverändertes Werkzeug und Sichtende: erste 30 erwartete Bilder vollständig im sichtbaren Bereich, danach reale Bildschirmaufnahme samt Prüfung der vier Bildmarken je Foto. Kein Zeitabzug. Alle acht Prozesse Exit 0, jeweils zwei Aufnahmen, jeweils 30 bestätigt. Reihenfolge **A1/B1/B2/A2/A3/B3/B4/A4**, 12:17:48–12:19:00 Europe/Berlin, keine parallelen Fensterprüfungen.

| Zeitnahes Paar | A ohne Fix ms | B mit Fix ms | A minus B ms |
| --- | ---: | ---: | ---: |
| 1 · A/B | 4468,1 | 4370,7 | 97,4 |
| 2 · B/A | 5284,7 | 4332,6 | 952,2 |
| 3 · A/B | 4938,7 | 4333,9 | 604,8 |
| 4 · B/A | 4232,2 | 4223,0 | 9,2 |
| Mittelwert | **4730,9** | **4315,0** | **415,9** |
| Median | 4703,4 | 4333,2 | — |

Die zwei gesichteten uninstrumentierten PNGs (A1/B3) zeigen alle ersten 30 Bilder vollständig in sechs Spalten/fünf Reihen ohne Platzhalter oder Überdeckung. Die weiteren normalen Läufe sind automatische Bildschirmnachweise, keine zusätzlich behaupteten menschlichen Einzelabnahmen. Die kleine Stichprobe stützt den Nutzen der begrenzten Änderung; aus 8,8 % wird keine garantierte Beschleunigung für andere Rechner oder Sammlungen abgeleitet.

## Getrennte JFR-Diagnose nach erneutem Netzanschluss

Eigene frische Reihe **A/B/B/A**, Gruppenpräfix `jfr-neu-20261117-130435-4ab6ac`, vier gültige Bildschirmnachweise, konstante überwachte Bedingungen. Keine JFR-Zeit in die vorigen acht Vergleichswerte gemischt. Profile verwenden 10-ms-Sampling, Stacktiefe 128 und lokale monotone Marken außerhalb des Produktcheckouts. Startanker am Eintritt in `Button.fire`, unmittelbar nach dem offiziellen Start; offizielles Sichtende unverändert. Das Markieren jeder Tooltip-Konstruktion erhöht gerade in A den Messaufwand. Profilzeiten sind Diagnosewerte.

| Profil | Gesamt ms | Tooltip-Bau Anzahl / ms | größter CSS-Aufruf ms | längstes Decoder-FX-Warten ms |
| --- | ---: | ---: | ---: | ---: |
| A1 | 5523,9 | 1000 / 894,9 | 1134,7 | 2905,5 |
| B1 | 4174,9 | 0 / 0 | 1243,9 | 2265,7 |
| B2 | 5709,6 | 1 / 23,9 | 1732,7 | 2973,5 |
| A2 | 8277,4 | 1000 / 957,2 | 1348,0 | 3263,7 |

Eine bei tatsächlichem Hover erzeugte Instanz in B2 ist zulässiger Bedarf, keine Materialisierung von 1.000 Popups. Die beiden B-PNGs zusätzlich gesichtet: erste 30 vollständig, kein Popup über den Bildflächen. In B1 steht am äußersten oberen Szenenrand ein fremder „Schließen“-Hinweis ohne Galerieüberdeckung. Die Zahl der UIA-Aufrufe schwankt **1872 / 1985 / 1868 / 34510**; deshalb keine isolierte quantitative Kausalbehauptung allein aus den vier Gesamtzeiten. Die Konstruktorzahl und die kurzen nativen Navigationszeiten in B stützen den konkreten vermiedenen Aufwand.

**CSS bleibt in beiden B-Profilen ein deutlicher Engpass.** Im längsten B2-Rückmeldefenster **1240,6–4214,2 ms** nach Start warten Decoder-Rückmeldungen **2973,5 ms**. Darin liegen ein äußerer CSS-Aufruf von **1732,7 ms**, Layout **462,2 ms**, UIA-Navigation ≥1-ms-Spannen **279,5 ms**, GC-Pausen **48,4 ms**. Von 110 FX-Samples (Java/native) enthalten 55 `CssStyleHelper`, 18 Layout, drei native UIA-Navigation und zwei `getPrivateCell`; keine Tooltip-Konstruktion in diesem Fenster. Kategorien sind geschachtelt bzw. überlappen: **nicht addieren**. Kurze Spannen unter 1 ms erscheinen nicht einzeln; Gesamtsummen im JSON sind getrennt.

Repräsentative verbleibende CSS-Stacks: `Control.getCssMetaData → CssStyleHelper.transitionToState → Node.doProcessCSS / Parent.doProcessCSS` sowie `BorderStroke.<init> → BorderConverter.convert → CssStyleHelper.lookup`. Der Tooltip-Fix beseitigt diese CSS-Arbeit nicht. Nächster konkreter Diagnoseschritt: in **`KachelGalerie.KachelZeile`**, Konstruktor und `updateItem`, die vollständige Button-/Grafikerzeugung für unsichtbare `VirtualFlow.getPrivateCell`-Zellen gegen eine leichte zugängliche Repräsentation vergleichen. Metadaten und Assistenzbedienung erhalten; nicht Accessibility abschalten. Diese größere Änderung gehört nicht in diesen PR. Native Runloop-/Schedulinganteile sind weiter nicht lückenlos zugeordnet.

## Tests, Fehlversuche und Erhalt

- Zwei Tooltip-Fenstertests am entsperrten Desktop **2/2 erfolgreich**, Ende **12:17:03**: erster nativer Hover zeigt den vollständigen Hinweis, Foto-/Leerwechsel schließt und leert ihn, dieselbe Instanz wird wiederverwendet. Accessibility fordert alle 1.000 Foto-IDs an; vollständige lange Metadaten, keine vorzeitig installierten Tooltips.
- Abschließender vollständiger `mvnw.cmd -B verify '-Dframevault.javafxTests=true' '-DreuseForks=false' '-Dsurefire.runOrder=reversealphabetical'`: **321 Definitionen, 319 bestanden, 0 Fehler/Fehlschläge, zwei separate Opt-ins ausgelassen** (Serienwerkzeug und Bildschirmkalibrierung), **2:26 min**, Ende **13:02:59**. Keine Testauswahl/-ausschlüsse. Reihenfolge ausdrücklich geändert, damit native Maustests innerhalb des zugesagten freien Desktopfensters laufen. Enthalten: 30-/1.000-Bilder-Geometrie, Auswahl, Einzelansicht, Tastatur, Scrollen/Recycling, AK-IMG-01-Platzhalter/Kontrast, Main und verspätete Ladeantworten. Keine neue manuelle Neustartabnahme.
- Vorheriger Gesamt-Verify um **12:23:16**: 321 Definitionen, ein Maustest fehlgeschlagen, zwei ausgelassen. Kurz nach Ende meldete Windows erneut eine gesperrte Sitzung; keine sekundengenaue Sperrüberwachung dieses Verify. Der frühere Erfolg und dieser Fehllauf bleiben getrennt; kein Test verändert oder Timeout erhöht. Nachfolger oben erfolgreich.
- Erste JFR-Probe A um 12:19 gültig (**6373,1 ms**), danach B (**9517,2 ms**) wegen gemessenem Netz→Akku-Wechsel **ungültig**, nicht in Vergleiche aufgenommen. Nach erneutem Anschluss A um 12:59 mit 30 geometrischen Kandidaten/34 Aufnahmen, aber **ohne bestätigten Bildinhalt**: kein Erfolgszeitwert, ebenfalls ausgeschlossen; Ursache nicht gesichert. Eine weitere B-Fensterdiagnose um 13:04 (**7530,1 ms**, CSS-Maximum 1270,1 ms) konstant/gültig, aber separat von der späteren Viererreihe. Computer-Use-Inventur lieferte dort kein offenes FrameVault-Fenster; keine native Eingabe oder Fensteraktivierung durchgeführt. Dadurch keine zusätzliche Tooltip-Sichtfreigabe behauptet.
- Alte Vorabserien `ef6456f`, Diagnoseprotokolle `d2e88ef`/Beleg `a216a50`, übrige Worktrees und ihre Änderungen unverändert erhalten. Der [Vorbereitungsbericht](NFA-05_Tooltips_Windows_2026-11-17.md) bleibt historisch. Seine damaligen offenen Punkte werden durch diesen datierten Folgebericht ergänzt. Neue Rohdaten unter `.review-artifacts/20261117-tooltip/`; keine Binärbestände/Profile in Git.

[Alle Werte und Phasen als JSON](NFA-05_Tooltips_Windows_2026-11-17_Vergleich.json) · [CSV](NFA-05_Tooltips_Windows_2026-11-17_Vergleich.csv) · [Hashes/Rohdatenzuordnung](NFA-05_Tooltips_Windows_2026-11-17_Vergleich_Evidenz.json).

**Weitere Freigabe:** Folge-PR mit Lennart als Reviewer nach grünem geprüften Stand; CI am veröffentlichten Commit kontrollieren. Formale Mac-/Windows-Zehnerserien erst auf gemeinsam festgelegtem integriertem Commit mit demselben v2-Archiv. #35 bleibt Tom/Lennart; produktive Main-Anbindung des Koordinators fehlt auf geprüftem main noch. Die spätere Importoberfläche soll denselben Koordinator verwenden.
