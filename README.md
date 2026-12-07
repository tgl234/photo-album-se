# photo-album-se
Gruppenprojekt Software Engineering II.1: Java-21-Anwendung zum Erstellen und Verwalten digitaler Fotoalben, von Requirements über Architektur und Tests bis zum Release.

## Stand der Abgabe (Tag `final`, 07.12.2026)

**FrameVault 1.1.0** ist die abgegebene Version ([Release](https://github.com/tgl234/photo-album-se/releases/tag/v1.1.0), [CHANGELOG](CHANGELOG.md)). Sie enthält die Pflichtfunktionen aus v1.0.0 und den Change Request CR-1:

- Alben anlegen, öffnen, umbenennen und löschen
- Fotos importieren (Mehrfachauswahl), anzeigen, Titel und Beschreibung pflegen
- ein Foto in mehreren Alben, ohne zweite Kopie
- Entfernen und Album löschen nehmen nur die Zuordnung weg; nicht zugeordnete Fotos lassen sich endgültig löschen
- bis zu 5 Tags je Foto, Filtern eines Albums nach einem Tag
- v1.0-Daten werden gelesen und beim ersten Speichern in Formatversion 2 geschrieben. **Vor dem ersten Start von v1.1.0 den Datenordner sichern**, siehe Release Notes.

**Starten** (Java 21): `.\mvnw.cmd javafx:run` (Windows) bzw. `./mvnw javafx:run` (macOS/Linux). Bauen und Tests: `mvnw verify`. Einzelheiten stehen in [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md).

**Abnahme von v1.1.0** auf dem Commit `0841121`: [Windows](docs/pruefprotokolle/V1.1_Windows_Abnahme_2026-12-06.md) und [macOS](docs/pruefprotokolle/V1.1_macOS_Abnahme_2026-12-06.md). Die Freigabe „ja, unter Bedingungen“ und ihre Quality Gates stehen in [RISK_ANALYSIS.md](RISK_ANALYSIS.md) §7.

### Bekannte Einschränkungen und offene Nachweise

Offen gelassen und nicht geschönt:

| Punkt | Stand |
| --- | --- |
| NFA-05 Windows | 8/10 Läufe ≤ 2 s statt 9/10 (macOS 10/10), vom Team als Ausnahme freigegeben |
| Nativer Tooltip-Test macOS | scheitert im JavaFX-Opt-in, vom Team als Ausnahme freigegeben |
| #65 Enter im Titeldialog | in v1.1.0 bekannte Einschränkung; nach v1.1.0 mit #78 behoben (im Tag `final` enthalten, siehe CHANGELOG „Unveröffentlicht“) |
| Usability-Protokoll (Block 5) | **nicht durchgeführt.** Es gab keine beobachtete Sitzung mit einer Testperson außerhalb des Teams. |
| Peer-Review durch ein anderes Team, „Grill me“-Durchlauf (Block 2) | **nicht durchgeführt**, siehe [Prototyp-Dokumentation](docs/prototyp/README.md) |
| Coverage je Schicht | zuletzt für `9017bca` (18.11.) ausgewertet ([COVERAGE](docs/COVERAGE.md)); für den Abgabestand nicht neu bewertet |

Der frühere Arbeitsstand dieser Seite (Navigation, Import-Anbindung, Umsetzungsplan) bleibt in der Git-Historie und in [docs/UMSETZUNGSPLAN.md](docs/UMSETZUNGSPLAN.md) nachvollziehbar.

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
