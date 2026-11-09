# ADR-003: Schichten mit Ports und Adaptern

Status: angenommen · Datum: 09.11.2026 (Entscheidung aus Block 3, nachträglich als ADR festgehalten) · Bezug: NFA-03, Block 3 (Entwurfsmuster) · Umsetzung: PR #3, #8, #9, #11

## Problem

Die Geschäftsregeln (Albumname, Kapazität, Duplikate, Textlängen) müssen auf jedem Weg ins System gelten und ohne Oberfläche, Dateisystem und Netzwerk testbar sein (NFA-03, AK-NFA-03.1). Gleichzeitig arbeiten fünf Personen parallel an Domäne, Speicherung und Oberfläche und brauchen stabile Schnittstellen.

## Entscheidung

Vier Pakete mit Abhängigkeiten nur nach innen:

| Paket | Inhalt | darf abhängen von |
| --- | --- | --- |
| `domain` | Wertobjekte und Regeln (`AlbumName`, `Album`, `Photo`, `Bestand`, `TextRegeln` …) | nichts außer der Java-Standardbibliothek |
| `application` | Anwendungsfälle (`AlbumService`) und **Ports** (`BestandSpeicher`, `BildAblage`) | `domain` |
| `infrastructure` | **Adapter** für die Ports (`JsonBestandSpeicher`, `DateiBildAblage`, `InMemoryBestandSpeicher`) | `application`, `domain` |
| `ui` | JavaFX-Oberfläche | `application`, `domain` |

Die Ports sind Interfaces in `application`; die Infrastruktur implementiert sie (Dependency Inversion). Nur der Startpunkt `Main.Start` setzt die konkreten Adapter zusammen. Der Bestand ist unveränderlich: Jede Änderung erzeugt einen neuen `Bestand`, der erst nach erfolgreichem Speichern gilt.

## Alternativen

| Alternative | Warum nicht |
| --- | --- |
| Logik direkt in der Oberfläche | Regeln wären an JavaFX gebunden, nicht ohne UI testbar und könnten von einem zweiten Weg umgangen werden |
| Klassische Schichten (UI → Logik → Datei) ohne Ports | Die Logik hinge vom Dateiformat ab; Tests bräuchten echte Dateien |
| Repository je Entität (Album-, Foto-Repository) | Album und Fotos müssen gemeinsam konsistent gespeichert werden; ein Port für den ganzen Bestand passt besser zum atomaren Austausch (ADR-002) |

## Konsequenzen

- Regeltests laufen mit `InMemoryBestandSpeicher` ohne Dateien und ohne UI; Integrationstests prüfen die Adapter mit echten temporären Ordnern.
- Die Oberfläche konnte zuerst mit Testdaten und später ohne Änderungen am Dienst an den echten Speicher angebunden werden (PR #7 → #11).
- Neue Speicherarten erfordern nur einen weiteren Adapter. Mehr Indirektion als bei einer kleinen Direktlösung; dafür ist die Paketgrenze in Reviews leicht prüfbar.
