# NFA-05 – lokale Mac-Diagnose am 19.11.2026

Teil von [#14](https://github.com/tgl234/photo-album-se/issues/14). Die ersten 30
Vorschauen des Albums mit 1.000 Fotos waren in beiden unveränderten Mac-Proben nach **551,15 ms**
und **535,56 ms** vollständig sichtbar. Der instrumentierte Lauf ergab **512,52 ms**.
Die formale Abnahme nach AK-NFA-05.1 steht aus. [Evidenz-JSON](NFA-05_Mac_Diagnose_2026-11-19_Evidenz.json)

## Aufbau und Ergebnis

- Funktionsstand [`2fbf5f222ebaf81e14d9403a89c377a6788480d5`](https://github.com/tgl234/photo-album-se/commit/2fbf5f222ebaf81e14d9403a89c377a6788480d5).
  MacBook Air Mac16,13, Apple M4 mit 10 Kernen, 16 GB RAM, macOS 26.6.2 (25G83)
  arm64, JetBrains JBR 21.0.8, JavaFX 21.0.6+3 und Maven 3.9.11.
- Retina-Panel 2880 × 1864 Pixel. JavaFX meldete 1710 × 1107 logische
  Bildschirmkoordinaten mit Skalierung 2,0 × 2,0. Die fokussierte Scene maß
  1280 × 800 logische Pixel. Während der Messungen Akkubetrieb bei 45–46 %,
  Low Power Mode aus, Stromquelle sekündlich kontrolliert.
- Gemeinsames v2-Archiv mit 1.000 synthetischen Bildern, je 500 JPEG und PNG.
  ZIP-SHA-256 `553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf`.
  Manifest-SHA-256 `e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf`.
  Bestandscheck und separate Bildschirmkalibrierung bestanden. Quelle und
  isolierte Laufkopien bestanden die Nachkontrolle. Jede Probe startete in
  einer frischen JVM ohne vorgeladene Vorschauen. Bestandsprüfung und Kopieren
  konnten den OS-Dateicache erwärmen. [Messverfahren](../NFA-05.md#messverfahren-und-grenzen)

| Probe | Ende (MEZ) | JVM-PID | Ende-zu-Ende |
| --- | --- | ---: | ---: |
| Basis | 23:34:11 | 37614 | 551,15 ms |
| Instrumentierte Phasenprobe | 23:36:22 | 38539 | 512,52 ms |
| Unveränderte Kontrolle | 23:37:28 | 39199 | 535,56 ms |

Jeder Lauf endete regulär mit Exit 0 und zwei Bildschirmaufnahmen. Die drei
gesichteten Erfolgs-PNGs zeigen dieselben 30 Vorschauen vollständig in fünf Reihen
mit je sechs Kacheln, ohne Scrollen. Die Messung beginnt unmittelbar vor der
Albumöffnung per `Button.fire()` und endet mit der bestätigten Bildschirmprüfung.
Aufnahme und Prüfung sind in der Zeit enthalten. Das Schreiben des PNGs folgt danach.

## Phasen im instrumentierten Lauf

Der lokale JVM-Agent protokollierte Methodenzeitspannen relativ zum Öffnungszeitpunkt.
Er schrieb sie nach Laufende. Die temporäre Ergänzung im Teststarter wurde vor
dem unveränderten Kontrolllauf zurückgenommen.

| Phase | Ergebnis |
| --- | --- |
| Galerie-Dienst | 57,81 ms, darin 7,59 ms JSON-Laden und 46,19 ms für 1.000 Dateistatusprüfungen |
| Galerie-Einbau | Start bei 95,77 ms, Dauer 4,77 ms. Zwischen Dienstende und Einbaubeginn liegen 36,45 ms. |
| CSS und Layout | 9,29 ms in `Scene.doCSSPass` und 71,65 ms in `Scene.doLayoutPass`. Längster Layoutpass 53,02 ms. |
| Lesen und Dekodieren | Für die ersten 30 Vorschauen parallel im Zeitfenster von 172,23 bis 363,28 ms. Median je Ladeaufgabe 14,02 ms. Die kombinierte Laufzeit enthält Dateiöffnung, Lesen und Dekodieren. |
| Rückmeldung und Geometrie | Letzte der ersten 30 FX-Rückmeldungen bei 366,24 ms verarbeitet. Decoderende bis FX-Callback maximal 30,54 ms. Geometrieprüfungen zusammen 8,42 ms. |
| Bildschirmprüfung | Bildschirmaufnahmen 76,78 und 47,65 ms. Farbmarkenprüfung 0,92 und 0,24 ms. Die zweite Aufnahme bestätigte den Bildinhalt. |

Die Phasen überlappen teilweise. Die Gründe für die Lücke vor dem Galerie-Einbau
und die fehlende Bestätigung beim ersten Bildabruf wurden in diesem Lauf nicht
aufgelöst. Die früheren [Windows-Vorabwerte](NFA-05_Tooltips_Windows_2026-11-17_Vergleich.md)
stammen aus einer anderen Messreihe. Für den Plattformvergleich folgt ein
Windows-Probelauf auf demselben Funktionscommit und mit demselben Archiv.
Rechner, Anzeige und Energiebedingungen sind vor den formalen Zehnerserien abzustimmen.

Das Evidenz-JSON enthält einen Auszug aus den drei Serien, die Phasenauswertung
und SHA-256-Werte der Rohbelege. Vollständige Logs, Serien-JSONs, PNGs und
Instrumentierungsquellen liegen lokal im Diagnoseordner unter `.codex-work/`.
