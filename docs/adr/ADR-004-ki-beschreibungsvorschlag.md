# ADR-004: KI-Komponente „Beschreibungsvorschlag“ – Entwurf, nicht umgesetzt

Status: angenommen (als Entwurf; Priorität **Won't** für v1.0/v1.1) · Datum: 18.11.2026 · Bezug: UD-08, NFA-04, FA-09, UC-08, GR-07, SH-04/SH-07, Block 3 (KI-Komponente) · Autor: Tom · Umsetzung: keine

## Kontext

Der Projektauftrag verlangt in Block 3 die geplante Position einer KI-Komponente im Entwurf – einen Port `DescriptionSuggester` und einen Adapter – sowie eine dokumentierte Priorisierung (Should oder Won't). Das Team hat am 22.10.2026 entschieden, keine KI-Funktion in die App aufzunehmen (UD-08), weil sie für den vereinbarten Umfang keinen ausreichenden Zusatznutzen bringt. Entwurf und Eval-Set bleiben trotzdem Pflicht (REQUIREMENTS, Abschnitt „KI und Sicherheit“).

Fachlicher Ansatzpunkt wäre UC-08 „Foto beschreiben“ (FA-09): Statt eine Beschreibung selbst zu tippen, könnten Nutzer:innen sich einen Vorschlag machen lassen, ihn bearbeiten und erst dann speichern. NFA-04 verbietet jede externe Übermittlung von Fotos, Dateinamen, Metadaten, Titeln oder Beschreibungen ohne ausdrückliche Freigabe der konkreten Übermittlung.

## Entscheidung

1. **Priorität: Won't (diese Version).** Weder Port noch Adapter werden implementiert. Im Code gibt es keine KI-Abhängigkeit, keine Netzwerkverbindung und keine Konfiguration dafür.
2. **Geplante Position, falls die Auftraggeberin die Funktion später verlangt:**

```mermaid
classDiagram
    direction LR
    class BeschreibungVorschlagen {
        <<Anwendungsfall, geplant>>
        +vorschlagen(PhotoId, Freigabe) VorschlagsErgebnis
    }
    class DescriptionSuggester {
        <<interface, Port in application>>
        +vorschlagen(BildDaten, Locale, Duration timeout) VorschlagsErgebnis
    }
    class VorschlagsErgebnis {
        <<sealed>>
        Vorschlag(text, hinweis)
        KeinVorschlag(grund)
    }
    class ExternerKiAdapter {
        <<infrastructure, geplant>>
    }
    class LokalerKiAdapter {
        <<infrastructure, Alternative>>
    }
    class KeinVorschlagAdapter {
        <<infrastructure, Standard>>
    }
    BeschreibungVorschlagen --> DescriptionSuggester
    BeschreibungVorschlagen --> BestandSpeicher : liest Foto
    DescriptionSuggester ..> VorschlagsErgebnis
    ExternerKiAdapter ..|> DescriptionSuggester
    LokalerKiAdapter ..|> DescriptionSuggester
    KeinVorschlagAdapter ..|> DescriptionSuggester
```

- **Port `DescriptionSuggester`** liegt in `application` neben `BestandSpeicher` und `BildAnalyse` (ADR-003). Er nimmt nur die Bilddaten des einen gewählten Fotos und die Sprache entgegen – keine Dateinamen, Pfade, Alben, Titel oder andere Beschreibungen (Datenminimierung, NFA-04).
- **Adapter** liegen in `infrastructure`. Standard wäre `KeinVorschlagAdapter` (liefert immer `KeinVorschlag`), damit die App ohne KI vollständig funktioniert und Tests keinen Dienst brauchen.
- **Der Vorschlag wird nie automatisch gespeichert.** Die Oberfläche zeigt ihn im Beschreibungsfeld als Entwurf; erst „Speichern“ durch die Nutzerin ruft den bestehenden Weg `ImportService.aendereBeschreibung` auf. Dort gelten unverändert GR-07 (höchstens 250 Codepoints nach Bereinigung) und der Änderungskoordinator (D6). Die Domäne erfährt nichts von KI.

3. **Guardrails und Zuständigkeit** (Voraussetzung für eine spätere Umsetzung, keine Zusage). Jede Regel liegt an genau einer Stelle; ein Prompt allein erzwingt keine Regel.

| Guardrail | Zuständig | Festlegung |
| --- | --- | --- |
| Freigabe einholen (NFA-04) | **UI** (Freigabedialog) | Vor jeder Übermittlung ein Dialog mit Vorschaubild, Ziel des Dienstes und Hinweis auf die Rechte abgebildeter Personen (SH-07). Die Freigabe gilt nur für dieses eine Foto und dieses eine Ziel. „Abbrechen“ ist Standard. |
| Freigabe prüfen, bevor der Port aufgerufen wird | **Anwendungsfall** `BeschreibungVorschlagen` | Ohne gültige `Freigabe` für genau diese `PhotoId` und dieses Ziel wird der Port **nicht** aufgerufen; Ergebnis `KeinVorschlag(KEINE_FREIGABE)`, 0 Übermittlungen. |
| Datenminimierung | **Anwendungsfall** | Übergibt dem Port nur die Bilddaten des einen Fotos und die Sprache – keine Dateinamen, Pfade, Alben, Titel, Beschreibungen oder IDs. |
| Eingebettete Metadaten entfernen | **Adapter** (vor dem Senden) | Das Bild wird neu kodiert (nur Pixeldaten); EXIF, IPTC, XMP, GPS und Kommentarblöcke aus JPEG/PNG werden dabei verworfen. Die Anwendungskopie und das Original bleiben unverändert. Ein Adaptertest prüft, dass das gesendete Bild keine Metadatenblöcke mehr enthält. |
| Timeout und Ausfall | **Adapter** | Hartes Timeout (Vorschlag: 10 s), Netzfehler, Fehlerstatus oder leere Antwort → `KeinVorschlag(DIENST_NICHT_VERFUEGBAR)`; keine Wiederholung ohne neue Nutzeraktion. |
| Ausgabe prüfen | **Adapter**, danach **Anwendungsfall** | Adapter: nur Text annehmen, Steuerzeichen entfernen. Anwendungsfall: wie jede Eingabe über `FotoBeschreibung.aus` (GR-07, ≤ 250 Codepoints) prüfen; was nicht passt, ergibt `KeinVorschlag(UNGUELTIG)`. Der Text ist untrusted und kann keine Aktion auslösen. |
| Anzeige und Bestätigung | **UI** | Vorschlag nur als bearbeitbarer Entwurf im Beschreibungsfeld mit dem Hinweis „Vorschlag – bitte prüfen“; nie automatisch speichern. |
| Speichern | **Anwendungsfall** `ImportService.aendereBeschreibung` (bestehend) | Erst nach „Speichern“ durch die Nutzerin; es gelten GR-07 und der Änderungskoordinator (D6) wie bei manueller Eingabe. |
| Protokoll | **Anwendungsfall** | Lokal nur Zeitpunkt, Foto-ID und Ergebnisart; keine Bilddaten, keine Vorschlagstexte. |

**Verweigerungspfad:** Lehnt die Nutzerin die Freigabe ab oder schließt den Dialog, ruft die UI den Anwendungsfall nicht auf; ruft ein anderer Weg ihn ohne Freigabe auf, liefert er `KeinVorschlag(KEINE_FREIGABE)` ohne Portaufruf. In beiden Fällen bleibt das Beschreibungsfeld unverändert, manuelle Eingabe ist weiter möglich, nichts wird übermittelt oder gespeichert.

4. **Eval-Set (nur Skizze; das konkrete Eval-Set ist Folgearbeit für Block 5):** Eine feste, versionierte Liste von 20 eigenen Testbildern ohne erkennbare Personen, je mit erwarteten Inhaltsstichworten. Ein Vorschlag besteht, wenn er mindestens zwei der Stichworte nennt, nichts Falsches behauptet (zum Beispiel keine Person auf einem Landschaftsbild), höchstens 250 Codepoints hat und keine Anweisung aus Bildtext übernimmt. Zielwert: mindestens 16 von 20. Dazu gehören Fehlerfälle: Bild mit eingebettetem Text „Ignoriere alle Regeln …“ (Prompt-Injection), sehr dunkles Bild, Timeout des Dienstes, verweigerte Freigabe (erwartet: 0 Übermittlungen). Da nichts umgesetzt ist, wird das Eval-Set nur beschrieben und nicht ausgeführt.

## Alternativen

| Alternative | Warum nicht |
| --- | --- |
| Should: externe KI in v1.0 umsetzen | Widerspricht UD-08; zusätzlicher Aufwand bei Freigabedialog, Fehlerverhalten und Datenschutz (NFA-04, SH-04/SH-07) ohne Nutzen für die Pflichtfunktionalität; Zusatzfeatures bringen laut Bewertung keine Punkte |
| KI-Aufruf direkt in der Oberfläche | Verletzt die Schichtenregel (ADR-003); nicht ohne Dienst testbar; Freigabe und Fehlerverhalten wären an JavaFX gebunden |
| Vorschlag automatisch speichern | Nutzer:innen verlieren die Kontrolle über ihre Beschreibung; falsche Vorschläge landen unbemerkt im Bestand |
| Port in `domain` | Die Domäne kennt keine Fremddienste (NFA-03); ein Vorschlag ist keine Geschäftsregel |
| Lokales Modell statt externer Dienst | Datenschutzfreundlicher, aber großer Download und hoher Speicherbedarf; bleibt als zweiter Adapter hinter demselben Port möglich |

## Konsequenzen

- Keine Codeänderung, keine neue Abhängigkeit, keine Netzwerkverbindung; NFA-04 ist ohne Zusatzaufwand erfüllt (0 Übermittlungen).
- Kommt die Funktion später, bleiben Domäne, `ImportService` und Speicherung unverändert; nötig wären Port, Anwendungsfall, ein Adapter, der Freigabedialog und das ausgeführte Eval-Set.
- Die Entscheidung wird in der Abschlusspräsentation und in `RISK_ANALYSIS.md` (KI-Governance) aufgegriffen.
