# KI-Nachweis: NFA-05-Windows-Messung (Tom)

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Prüfprotokoll](../pruefprotokolle/NFA-05_Windows_Zehnerserie_Tom_2026-11-22.md)

## Kurzangaben (Tom, 22.11.2026)

- **Datum:** 22.11.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic), Chat mit Lesezugriff auf das Repository und auf den lokalen Messordner
- **Aufgabe / Ziel:** Anhand von `docs/NFA-05.md` die PowerShell-Befehle für Probe- und Zehnerserie zusammenstellen, Fehlschläge der Kalibrierung eingrenzen, die erzeugten JSON-/PNG-Dateien auswerten und dieses Protokoll entwerfen
- **Übernommen:** Separater Checkout außerhalb von OneDrive; JDK 21 als ZIP statt der zuerst verwendeten Java-25-Installation; PowerShell vor jedem Lauf minimieren; Auswertung der Einzelwerte und Aufbau des Protokolls nach dem Muster der Mac-Serie
- **Verworfen / geändert:** Der erste Vorschlag, JDK 21 per `winget` zu installieren, ließ sich nicht umsetzen (Befehl auf dem Gerät nicht vorhanden). Der Vorschlag, das Terminal nur „klein in eine Ecke“ zu schieben, reichte nicht: Die Kalibrierung scheiterte weiter und bestand erst mit minimiertem Fenster. Die Ursache von Lauf 1 (Verdeckung durch PowerShell) bleibt ausdrücklich eine Vermutung.
- **Eigene Prüfung:** Messungen selbst am eigenen Laptop ausgeführt; Bildschirmnachweise von Lauf 1 und 4 gesichtet; Werte im Protokoll gegen `serie.json` abgeglichen; Akkustand ehrlich als nicht protokolliert vermerkt

## Nachtrag: v1.0-Kandidat `7c2cdac` (29.11.–01.12.2026)

- **Aufgabe:** Befehle für Kalibrierung und Zehnerserie auf dem v1.0-Kandidaten, Auswertung aller Serien, Entwurf des Windows-Abnahmeprotokolls.
- **Übernommen:** Kontrollserie auf `2fbf5f2`, um Code-Effekt und Gerätezustand zu trennen; Hilfsskripte, die vor dem Start alle Fenster minimieren und den Akkustand protokollieren; letzter Versuch nach Neustart nur mit PowerShell.
- **Verworfen / geändert:** Der Vorschlag, nur das PowerShell-Fenster zu minimieren bzw. Win + D zu drücken, reichte nicht (drei verdeckte Kalibrierungen). **Verworfen:** weitere Serien bis zu einem besseren Ergebnis – es wird die erste gültige Serie nach dem angekündigten letzten Versuch verwendet, und alle Serien werden dokumentiert.
- **Eigene Prüfung:** Serien selbst ausgeführt, Akkustand per Skript erfasst, Sichtnachweise von Lauf 1 und 3 gesichtet, Werte gegen die `serie.json` abgeglichen; Abstimmung der Formulierung mit Lennart.

## Nachtrag: Funktionsabnahme, D6 und 999er-Probe (01.12.2026)

- **Aufgabe:** Ablauf der manuellen Windows-Abnahme mit eigenem Datenordner vorbereiten (Testbilder, Hashliste, Startskript mit `-Dframevault.home`), D6-Fehler gezielt herbeiführen, 999er-Probe für #48 planen, Ergebnisse ins Protokoll übertragen.
- **Übernommen:** blockierte `framevault-data.json.tmp` als nicht leerer Ordner für den Speicherfehler, ein kaputtes Journal für den unklaren Zustand, Hashvergleich der Originale vor und nach der Abnahme, 999er-Probe in beiden Reihenfolgen.
- **Verworfen / geändert:** Der erste 999er-Durchgang wurde nicht gewertet, weil im Dateidialog nur ein Bild markiert war. Die Erwartungen für den zweiten Anlauf wurden angepasst, weil „Testfoto 3“ statt `A-gelb` entfernt worden war; `A-gelb` bleibt dadurch ein Duplikat.
- **Eigene Prüfung:** Alle Schritte selbst in der App ausgeführt und Meldungen per Screenshot festgehalten. Die zwei Bedienbefunde (Enter im Textdialog, abgeschnittene Fehlermeldung) habe ich selbst bemerkt. `verify` lief selbst auf dem Laptop.
