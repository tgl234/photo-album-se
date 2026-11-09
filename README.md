# photo-album-se
Gruppenprojekt Software Engineering II.1: Java-21-Anwendung zum Erstellen und Verwalten digitaler Fotoalben, von Requirements über Architektur und Tests bis zum Release.

## Arbeitsgrundlage für die Umsetzung

REQUIREMENTS.md, Version 2.3 vom 09.11.2026, ist die maßgebliche Arbeitsdatei,
mit der jetzt die konkrete Umsetzung von FrameVault beginnt. Anforderungen,
Use Cases, Geschäftsregeln und Akzeptanzkriterien werden daraus abgeleitet.
Die übrigen Requirements-Dateien im Repository sind historische Entwürfe und
keine parallelen Spezifikationen.

Zuerst wird eine funktionsfähige v1.0.0 umgesetzt; anschließend folgen CR-1
und Migration für v1.1.0. TW-01 (direkte globale Fotolöschung) bleibt bis zur
Auftraggeberfreigabe ausgeschlossen. Issue → Branch → Pull Request → Review
→ grüne CI → Merge bleibt der vorgesehene Arbeitsablauf. Maven-Wrapper und
CI-Konfiguration sind vorhanden; das belegt noch keinen vollständigen Funktionsumfang.

Der [Umsetzungsplan](docs/UMSETZUNGSPLAN.md) enthält die vorgeschlagene Aufgabenaufteilung auf Lennart, Tom, Robin, Joseph und Niklas, Abhängigkeiten und interne Zieltermine bis zur Abgabe. Die Verteilung ist eine Planung, kein Umsetzungsnachweis.

## Aktuell ausführbar: PL-05-Navigation

Albumübersicht → Album mit Fotoeinträgen oder Leerhinweis → zurück zur Übersicht.
Die Übersicht liest über den vorhandenen `AlbumService` aus dem JSON-Speicher von PL-03.
Auswahl und Öffnen verwenden stabile Album-IDs; Ladevorgänge laufen im Hintergrund,
Fehler werden gesondert mit Wiederholungsmöglichkeit angezeigt. Es gibt keine eingebauten
Beispielalben mehr. Toms Albumformulare sind noch nicht vorhanden; Anlegen und Umbenennen
sind deshalb bisher nur als Service-Operationen verfügbar. Startbefehle und Prüfschritte stehen in
[docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md), die tatsächlich ausgeführten Prüfungen in
[TESTING.md](TESTING.md).
