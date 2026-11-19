# KI-Nachweis: Review des Klassendiagramms (Block 3)

[Übersicht und Zuordnung](README.md) · [Gemeinsame Regeln](../../AI_USAGE.md) · [Architektur](../../ARCHITECTURE.md)

## Kurzangaben (Tom, 18.11.2026)

- **Datum:** 18.11.2026
- **Person:** Tom
- **Werkzeug:** Claude (Anthropic), Chat mit Lesezugriff auf das Repository
- **Aufgabe / Ziel:** Das Klassendiagramm in `ARCHITECTURE.md` §2 gegen den Code auf `main` (`db72366`) und gegen die Entwurfsregeln aus Block 3 prüfen lassen; zusätzlich Entwurf von ADR-004 (KI-Komponente, Won't)
- **Übernommen:** V1–V3 (siehe unten): fehlende Koordinator-Typen und Import-Klassen ergänzt, Schichtenbild und Pakettabelle aktualisiert
- **Verworfen / geändert:** **Verworfen:** V4 – `Album` soll eine eigene Fotoliste halten und Kapazität/Duplikate selbst prüfen (wie im Folienbeispiel). **Zurückgestellt:** V5 – Multiplizität Foto → Album schon jetzt auf `1..*` ändern.
- **Eigene Prüfung:** Jede Klasse und Signatur im Diagramm mit dem Quellcode verglichen; Mermaid-Diagramme lokal gerendert; Review im Team über den PR

## Prompt (v1)

> Prüfe das Klassendiagramm in ARCHITECTURE.md §2 gegen den aktuellen Code auf main und gegen diese Entwurfsregeln aus Block 3: Geschäftsregeln an genau einer Stelle, Abhängigkeiten nur nach innen, Multiplizitäten passend zu den Anforderungen, keine Klasse ohne Verantwortung. Nenne jede Abweichung mit Fundstelle und schlage Verbesserungen mit Begründung vor. Ändere nichts, bevor ich entschieden habe.

## Vorschläge der KI und Entscheidung

| Nr. | Vorschlag der KI | Entscheidung | Begründung |
| --- | --- | --- | --- |
| V1 | `AlbumService --> Aenderungskoordinator` steht im Diagramm, die Klasse selbst fehlt; ebenso `Aenderungsplaner`, `Plan` und `AenderungsErgebnis` | übernommen | Seit #24/#35 schreiben alle Änderungen über den Koordinator (D6); ohne diese Typen ist der wichtigste Ablauf im Diagramm nicht nachvollziehbar |
| V2 | `ImportService`, Port `BildAnalyse` und die Adapter `DateiAenderungskoordinator`, `DateiBildAnalyse`, `InMemoryAenderungskoordinator` fehlen | übernommen | Seit #30/#34 auf `main`; die Sequenz „Foto hinzufügen“ in `docs/design/` braucht sie |
| V3 | Pakettabelle in §1 nennt für `AlbumService` nur vier Methoden; Schichtenbild ohne Koordinator und Import | übernommen | Tabelle und Bild beschreiben laut Kopf den implementierten Stand und waren veraltet |
| V4 | `Album` soll eine `List<Photo>` halten und `addPhoto` mit Kapazitäts- und Duplikatprüfung anbieten, wie im Klassendiagramm-Beispiel der Vorlesung | **verworfen** | Bei uns ist `Bestand` das Aggregat aus Alben und Fotos: Beide werden gemeinsam atomar gespeichert (ADR-002/003), und mit CR-1 gehört ein Foto zu mehreren Alben – eine Fotoliste in jedem Album würde das doppelt halten. Die Regel steht trotzdem an genau einer Stelle (`Bestand.pruefeHinzufuegen`). Begründung als Hinweis unter dem Diagramm ergänzt. |
| V5 | Multiplizität `Photo --> Album` schon jetzt als `1..*` zeichnen, da CR-1 bekannt ist | zurückgestellt | Das Diagramm beschreibt v1.0 (`Photo.albumId`, genau ein Album). Die Änderung gehört in die Impact Analysis von CR-1 (`CHANGE_REQUEST.md`) und wird mit v1.1.0 nachgezogen |

## Bewertung

Die KI hat die veralteten Stellen schnell und vollständig gefunden; das Abgleichen von über 30 Signaturen hätte von Hand deutlich länger gedauert. V4 zeigt aber, dass sie Lehrbuchbeispiele ohne unseren Kontext übernimmt: Ohne Blick auf CR-1 und den atomaren Austausch wäre der Vorschlag plausibel, für uns aber ein Rückschritt. Die Verantwortung für das Diagramm bleibt beim Team; die Änderungen werden im PR fremd reviewt.
