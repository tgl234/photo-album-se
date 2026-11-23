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
