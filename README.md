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
Beispielalben mehr. Über „Neues Album …“ und „Umbenennen …“ lassen sich Alben anlegen und
umbenennen; die Namensregeln prüft ausschließlich der `AlbumService`. Startbefehle und Prüfschritte stehen in
[docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md), die tatsächlich ausgeführten Prüfungen in
[TESTING.md](TESTING.md).

Main bindet den Importdienst seit #39 ein: Mehrfachauswahl, Hintergrundimport und geordnete
Ergebnisübersicht sind ausführbar. Import und Navigation verwenden getrennte Worker;
AlbumService und ImportService behalten denselben Speicher und Koordinator. Der produktive
Konstruktor ist `FrameVaultApp(AlbumService, BildAnzeigeService, ImportService, Executor, Executor)`;
die bisherigen Aufrufer bleiben funktionsfähig. Der echte Windows-Mehrfachdialog, Dialogabbruch
und vollständige Prozessneustart sind auf `c96955f` bestanden;
der [Windows-Abnahmenachweis vom 18.11.2026](docs/pruefprotokolle/PL-05_Import_Windows_2026-11-18.md)
dokumentiert die tatsächlich ausgeführten Schritte und ihre Grenzen.
[Prüfumfang und nächste Schritte](docs/ENTWICKLUNG.md#import-oberfläche-vorbereiteter-stand-vom-17112026).

## Team und Zuständigkeiten

| Person | GitHub | Arbeitspaket |
| --- | --- | --- |
| Lennart | `Nufner` | PL-01: Build, CI, Recovery-Konzept (D6), macOS-Nachweis |
| Tom | `tgl234` | PL-02: Domänenmodell, AlbumService, Albumformulare; Repository-Owner |
| Robin | `RRobinRR` | PL-03: JSON-Persistenz, Bildablage, Datenordner |
| Joseph | `joseppe2007` | PL-04: Fotoimport und Fotometadaten |
| Niklas | `niklas2606-stg` | PL-05: JavaFX-Oberfläche und Navigation |

Tom und Robin bearbeiten PL-02/PL-03 gemeinsam und reviewen sich deshalb nie gegenseitig. Details: [Umsetzungsplan](docs/UMSETZUNGSPLAN.md).

## Vorgehen

**Iterativ-inkrementell, mit Kanban-Prinzipien** (sichtbarer Arbeitsfluss, begrenzte parallele Arbeit). Jeder Kursblock endet mit einem prüfbaren Stand und einem Git-Tag (`block-1` … `block-6`); vorhandene Ergebnisse werden durch Reviews und Feedback der Auftraggeberin verbessert. Die Arbeitspakete PL-01 bis PL-05 sind als GitHub-Issues (#14–#18) mit Checklisten geführt; jeder Pull Request verweist auf sein Issue („Teil von #xx“ bzw. „Closes #xx“). Pro Person ist höchstens ein Paket gleichzeitig in Arbeit, Reviews werden vor neuer Arbeit erledigt (Umsetzungsplan §9). Auf ein separates Board verzichten wir, weil Issues, Pull Requests und Reviews den Arbeitsfluss bereits abbilden.

Warum nicht Scrum: Die Blöcke geben den Takt vor, es gibt keinen festen Sprint-Rhythmus und keinen Product Owner im Team. Warum nicht Wasserfall: Anforderungen haben sich durch Rückfragen und den angekündigten Change Request (CR-1) bereits geändert.

Jede Änderung: Issue → eigener Branch → Pull Request → Review durch eine andere Person (auf GitHub mit „Approve“) → grüne CI auf Windows, macOS und Linux → Merge. `main` ist per Ruleset geschützt: Gemergt wird nur mit mindestens einer Freigabe einer anderen Person, wenn alle Review-Threads aufgelöst und alle drei CI-Prüfungen grün sind. Ein weiterer Push nach der Freigabe macht eine neue Freigabe erforderlich. Den Merge führt die Autorin bzw. der Autor nach der Freigabe aus. Commits folgen Conventional Commits mit Bezug, z. B. `feat(FA-05): …`.

## Dokumentation

| Dokument | Inhalt |
| --- | --- |
| [REQUIREMENTS.md](REQUIREMENTS.md) | Anforderungen, Use Cases, Geschäftsregeln, Akzeptanzkriterien |
| [docs/prototyp/](docs/prototyp/README.md) | Aktueller evolutionärer UI-Prototyp: echte UC-01-/UC-05-Fensteraufnahmen mit App-Commit |
| [Issues.md](Issues.md) | User-Story-Backlog für v1.0 mit UC-/FA-/AK-Bezügen und Versionsgrenzen |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Schichten, Klassen- und Sequenzdiagramme |
| [docs/adr/](docs/adr/) | Architekturentscheidungen (ADR-001 Build/Oberfläche, ADR-002 JSON/Datenordner, ADR-003 Ports und Adapter, ADR-004 KI-Komponente als Entwurf/Won't) |
| [docs/DATENVERTRAG.md](docs/DATENVERTRAG.md) | Datenformat, Schnittstellen, Lösch- und Recovery-Regeln (D1–D6) |
| [TESTING.md](TESTING.md) | ausgeführte Tests und Prüfprotokolle |
| [docs/COVERAGE.md](docs/COVERAGE.md) | JaCoCo je Schicht, Vergleich Standard/JavaFX und priorisierte Testlücken |
| [CHANGE_REQUEST.md](CHANGE_REQUEST.md) | CR-1 für v1.1.0 |
| [AI_USAGE.md](AI_USAGE.md) | Gemeinsame Regeln und [KI-Nachweise pro Arbeitspaket](docs/ai-usage/) |
| [CHANGELOG.md](CHANGELOG.md) | Änderungen je Version |
| [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md) | Bauen, Testen, Starten |
| [docs/archiv/](docs/archiv/) | frühere Requirements-Entwürfe (nicht mehr maßgeblich) |
