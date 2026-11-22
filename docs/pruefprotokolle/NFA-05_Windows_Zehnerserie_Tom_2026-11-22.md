# NFA-05 – formale Windows-Zehnerserie (Toms Laptop) am 22.11.2026

Teil von [#14](https://github.com/tgl234/photo-album-se/issues/14), ergänzt die
[Mac-Zehnerserie aus #53](https://github.com/tgl234/photo-album-se/pull/53). Gemessen wurde von
13:11:59 bis 13:14:49 Uhr MEZ auf
[`2fbf5f222ebaf81e14d9403a89c377a6788480d5`](https://github.com/tgl234/photo-album-se/commit/2fbf5f222ebaf81e14d9403a89c377a6788480d5)
mit dem [NFA-05-Messwerkzeug](../NFA-05.md) im Modus `messen`.

**Fazit:** Das Zeitkriterium ist **auf diesem Gerät erfüllt** (9 von 10 Läufen). Damit ist
NFA-05 für Windows aber **nicht abgenommen**: Der vereinbarte Akkubereich 40–80 % ist nicht
belegt, weil der Akkustand vor und nach der Serie nicht protokolliert wurde, und welches Gerät
als Windows-Referenz für die Abnahme gilt, ist noch offen.

In **9 von 10 Läufen** waren bei 1.000 Fotos die ersten
30 Vorschauen innerhalb von 2.000 ms vollständig und gleichzeitig ohne Scrollen sichtbar.
Gefordert sind mindestens 9 von 10. Die neun erfolgreichen Läufe lagen bei
**953,304–1.325,734 ms**, der Median aller zehn Läufe bei **1.171,697 ms**. Lauf 1 lag mit
6.808,149 ms über der Grenze. Alle zehn JVMs endeten mit Exitcode 0, Maven meldete BUILD SUCCESS.
Das Werkzeug wertet die Serie selbst als erfüllt (`nfa05Erfuellt: true`).

## Einzelwerte

| Lauf | Ende-zu-Ende (ms) | Vollständig sichtbare Vorschauen | Bildschirmaufnahmen | ≤ 2.000 ms |
| ---: | ---: | ---: | ---: | --- |
| 1 | 6.808,149 | 30 | 46 | Nein |
| 2 | 1.254,889 | 30 | 2 | Ja |
| 3 | 1.186,447 | 30 | 2 | Ja |
| 4 | 953,304 | 30 | 2 | Ja |
| 5 | 1.325,734 | 30 | 2 | Ja |
| 6 | 1.080,051 | 30 | 2 | Ja |
| 7 | 1.114,611 | 30 | 2 | Ja |
| 8 | 1.156,946 | 30 | 2 | Ja |
| 9 | 1.078,531 | 30 | 2 | Ja |
| 10 | 1.248,229 | 30 | 2 | Ja |

In den Läufen 2–10 bestätigte jeweils die zweite Aufnahme den Bildschirminhalt, und die
neun PNGs sind bytegleich. Der [Sichtnachweis](NFA-05_Windows_Zehnerserie_Tom_2026-11-22_Sichtnachweis.png)
(Lauf 4) zeigt Testfoto 1 bis 30 vollständig in fünf Reihen zu sechs Bildern. Das
[Evidenz-JSON](NFA-05_Windows_Zehnerserie_Tom_2026-11-22_Evidenz.json) enthält die
unveränderte `serie.json` mit allen zehn Läufen sowie Umgebung und Prüfsummen.

**Lauf 1:** Die 30 Vorschauen waren geometrisch vollständig sichtbar, aber erst die 46. Aufnahme
bestätigte den Bildschirminhalt. Das PNG weicht byteweise von den übrigen ab, zeigt bei Sichtung
aber dieselben 30 vollständigen Vorschauen. **Vermutung, nicht belegt:** Das PowerShell-Fenster
lag zu Beginn noch über dem Testfenster. Dafür spricht, dass am selben Vormittag zwei
Kalibrierungen mit sichtbarem PowerShell-Fenster scheiterten (Bildschirmfarbe `#252627` bzw.
`#121314` statt der Bildmarke) und erst nach dem Minimieren bestanden (siehe unten).

## Messbedingungen und Integrität

| Merkmal | Dokumentierter Stand |
| --- | --- |
| Rechner | Laptop mit Intel Core Ultra 7 155U (14 logische Prozessoren), 32 GB RAM, Windows 11 Home, amd64 |
| Laufzeit | Eclipse Temurin 21.0.13.1+2-LTS (als ZIP entpackt, nur für diese Sitzung über `JAVA_HOME`), JavaFX 21.0.6+3, Maven 3.9.11 über den Wrapper |
| Anzeige | Scene 1280 × 800 logische Pixel bei 200 % Skalierung. JavaFX-Bildschirm 1440 × 900 logische Koordinaten, Panel 2880 × 1800 physische Pixel, 122 dpi. |
| Energie | Laut Angabe Akkubetrieb ohne Netzteil, Energiemodus „Ausbalanciert“, Energiesparmodus aus. **Akkustand vor und nach der Serie nicht protokolliert** (weder im Messwerkzeug noch in den Logs erfasst); ob der vereinbarte Bereich 40–80 % eingehalten wurde, ist damit nicht belegt. |
| Fenster | PowerShell direkt nach dem Start (`Start-Sleep 5`) minimiert, während der Serie keine Eingaben. |
| Kalibrierung | `Nfa05SichtpruefungJavaFxTest` mit echter Bildschirmaufnahme um 09:44 Uhr bestanden (7 Tests, 0 Fehler). Zwei vorherige Versuche (09:35 mit Java 25, 09:43 mit JDK 21) scheiterten bei sichtbarem PowerShell-Fenster. |
| Cache und JVM | Frische JVM je Lauf mit 256 MiB Start- und 1.024 MiB Maximalheap, ohne vorgeladene Vorschauen. Der OS-Dateicache wurde nicht geleert und konnte durch Kopieren, Hashprüfung und die Proben am Vormittag erwärmt sein. |
| Gemeinsamer v2-Bestand | ZIP-SHA-256 `553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf` vor dem Entpacken geprüft, Manifest-SHA-256 `e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf`. Strenge Bestandsprüfung (`pruefen`) bestanden. |
| Checkout | Separater Klon unter `C:\Users\tomgr\nfa05-messung`, außerhalb von OneDrive, detached auf `2fbf5f2`, keine lokalen Änderungen |

Ausgangsbestand und alle zehn Laufkopien blieben laut Werkzeug unverändert
(`ausgangsbestandUnveraendert`, `laufbestaendeUnveraendert`, `bestandUnveraendert` jeweils `true`).
Die Laufbestände, Logs und alle zehn PNGs sind lokal archiviert.

## Vorabproben am selben Tag (keine Abnahme)

Im Modus `probe`, jeweils ein Lauf, ohne festgehaltenen Akkustand:

| Uhrzeit | JDK | Ergebnis |
| --- | --- | --- |
| 09:36 | Oracle 25 (versehentlich, kein JDK 21 installiert) | 1.649 ms · nicht bestätigt (13 Aufnahmen) · 2.774 ms |
| 09:45 | Temurin 21.0.13 | 1.579 ms · nicht bestätigt (14 Aufnahmen) · 1.122 ms |

Die Java-25-Proben verletzen die Messbedingung „JDK 21“ und dienen nur als Hinweis.

## Plattformvergleich

| Gerät | Ergebnis auf `2fbf5f2` | Quelle |
| --- | --- | --- |
| MacBook Air M4 (Lennart) | 10/10, 457–540 ms | [#53](https://github.com/tgl234/photo-album-se/pull/53) |
| Windows, Core Ultra 7 155U (Tom) | **9/10**, 953–1.326 ms (Lauf 1: 6.808 ms) | dieses Protokoll |
| Windows, Core Ultra 7 155H (Niklas) | 0/10, 4,59–7,46 s, jeweils 2 Aufnahmen | Rohbelege im Archiv auf `docs/nfa05-windows-rohbelege` |

Beide Windows-Serien nutzen denselben Commit, dasselbe v2-Archiv und 1280 × 800 bei 200 %.
Dass zwei Bildschirmaufnahmen je Lauf genügten, sagt allein nichts darüber, wann die erste
Aufnahme begann oder wie lange sie dauerte. Belegt wird die Verzögerung **vor** der ersten
Aufnahme durch Niklas' zwei instrumentierte Phasenproben vom 22.11.2026 (gleicher Commit und
Bestand, Oracle JDK 21.0.12.1, Java-Kindprozess ohne Konsolenfenster, Energieschema
„Ausbalanciert“, laut Niklas am Netz; Rohdaten: `phasenproben_2026-11-22/diagnose-evidenz.json`
im Archiv [`NFA05_Windows_Laufvergleich_Niklas.zip`](https://github.com/tgl234/photo-album-se/blob/2373263b1ed056286075c71c9513e836b74738b2/NFA05_Windows_Laufvergleich_Niklas.zip)
auf dem Branch `docs/nfa05-windows-rohbelege`):

| Phasenprobe | Galerieknoten bereit | Erste 30 geometrisch vollständig (vor der ersten Aufnahme) | Ende-zu-Ende | Danach bis zur Bestätigung |
| ---: | ---: | ---: | ---: | ---: |
| Lauf 2 | 642,974 ms | 7.251,790 ms | 7.706,884 ms | 455,094 ms |
| Lauf 3 | 583,202 ms | 4.846,913 ms | 5.568,562 ms | 721,649 ms |

Auf Niklas' Gerät vergehen also mehrere Sekunden, bis die ersten 30 Vorschauen überhaupt
geometrisch vollständig vorliegen; Bildschirmaufnahme und Auswertung kosten danach unter einer
Sekunde. Für Toms Gerät liegen keine Phasenproben vor; seine Werte lassen sich deshalb nur als
Ende-zu-Ende-Zeiten vergleichen. **Welche Einstellung oder Komponente den Unterschied
verursacht, ist offen.** Welches Gerät als Windows-Referenz für die Abnahme gilt, legt das Team
gemeinsam fest.
