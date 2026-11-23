# NFA-05 – formale Mac-Zehnerserie am 22.11.2026

Teil von [#14](https://github.com/tgl234/photo-album-se/issues/14). Gemessen wurde von
00:02:22 bis 00:03:10 Uhr MEZ auf
[`2fbf5f222ebaf81e14d9403a89c377a6788480d5`](https://github.com/tgl234/photo-album-se/commit/2fbf5f222ebaf81e14d9403a89c377a6788480d5)
mit dem [NFA-05-Messwerkzeug](../NFA-05.md).

**Mac-Referenzserie bestanden.** In **10 von 10 Läufen** waren bei 1.000 Fotos die ersten
30 Vorschauen innerhalb von 2.000 ms vollständig und gleichzeitig ohne Scrollen sichtbar.
Gefordert sind mindestens 9 von 10. Die gemessenen Zeiten lagen bei **457,454–540,136 ms**,
der Median bei **476,936 ms**. Alle zehn JVMs endeten mit Exitcode 0. Maven meldete BUILD SUCCESS.

## Einzelwerte

| Lauf | Ende-zu-Ende (ms) | Vollständig sichtbare Vorschauen | Bildschirmaufnahmen | ≤ 2.000 ms |
| ---: | ---: | ---: | ---: | --- |
| 1 | 495,381 | 30 | 2 | Ja |
| 2 | 478,370 | 30 | 2 | Ja |
| 3 | 540,136 | 30 | 2 | Ja |
| 4 | 481,144 | 30 | 2 | Ja |
| 5 | 467,248 | 30 | 2 | Ja |
| 6 | 457,454 | 30 | 2 | Ja |
| 7 | 477,155 | 30 | 2 | Ja |
| 8 | 461,918 | 30 | 2 | Ja |
| 9 | 476,717 | 30 | 2 | Ja |
| 10 | 466,414 | 30 | 2 | Ja |

Die Uhr startete unmittelbar vor dem Öffnen des Albums und endete nach der erfolgreichen
Bildschirmaufnahme und Auswertung der Farbmarken. Jeweils die zweite Aufnahme bestätigte
den Bildschirminhalt. Die zehn erfolgreichen PNGs sind bytegleich. Der
[Sichtnachweis](NFA-05_Mac_Zehnerserie_2026-11-22_Sichtnachweis.png) zeigt Testfoto 1 bis 30
vollständig in fünf Reihen zu sechs Bildern. Das
[Evidenz-JSON](NFA-05_Mac_Zehnerserie_2026-11-22_Evidenz.json) enthält die exakten Zeiten,
Prüfsummen und Zustände der zehn Läufe.

## Messbedingungen und Integrität

| Merkmal | Dokumentierter Stand |
| --- | --- |
| Rechner | MacBook Air Mac16,13, Apple M4 mit 10 Kernen, 16 GB RAM, macOS 26.6.2 (25G83), arm64 |
| Laufzeit | JetBrains JBR 21.0.8+9-b1038.72, JavaFX 21.0.6+3, Maven 3.9.11 |
| Anzeige | Scene 1280 × 800 logische Pixel bei 2× Skalierung. JavaFX-Bildschirm 1710 × 1107 logische Koordinaten, Panel 2880 × 1864 physische Pixel. |
| Energie | Akkubetrieb, 80 % vor und nach der Serie. Energiesparmodus aus. Kein Wechsel der Stromquelle während der Messung. |
| Kalibrierung | Ein Test mit echter Bildschirmaufnahme bestanden. Null Fehler, Fehlschläge oder Skips. |
| Cache und JVM | Frische JVM je Lauf mit 256 MiB Start- und 1.024 MiB Maximalheap, ohne vorgeladene Vorschauen. Der OS-Dateicache wurde nicht geleert und konnte durch Kopieren und Hashprüfung erwärmt sein. |
| Gemeinsamer v2-Bestand | 1.000 künstliche Fotos, 500 JPEG und 500 PNG. ZIP-SHA-256 `553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf`, Manifest-SHA-256 `e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf`. |

Beim Vorabcheck mit 98 % Akku begann noch kein Messlauf. Die formale Serie bei 80 %
enthält alle zehn anschließend begonnenen Läufe. Die Nachprüfung bestätigte je 2.002 Dateien
inklusive Manifest in Quelle und Laufkopien. Dateigrößen und SHA-256-Werte blieben unverändert.
Je Laufkopie kam die reguläre, leere Betriebsdatei `daten/framevault.lock` hinzu.
Die Rohprotokolle und Laufbestände sind lokal archiviert.

## Plattformvergleich

Niklas meldete für die formale Windows-Serie auf demselben Commit und v2-Archiv
**0 von 10 Läufen innerhalb von 2.000 ms** bei **4,59–7,46 s**, mit 30 bestätigten
Vorschauen in jedem Lauf. Er verwendete 1280 × 800 logische Szenenpixel bei 200 %
Skalierung und meldete 45 bis 41 % Akku. Seine [früheren Proben](https://github.com/tgl234/photo-album-se/pull/51) auf diesem Stand
lagen bei 1,866 und 2,059 s. Die Serien-Rohbelege standen für diese Auswertung
noch aus. Das Mac-Referenzgerät erfüllt das Zeitkriterium. Die Zeitüberschreitung
unter Windows und ihre Ursache bleiben offen.
