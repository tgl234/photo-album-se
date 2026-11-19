# Sequenzdiagramm: Foto hinzufügen (UC-05) mit Duplikat-Fehlerpfad

Block 3 · Implementierungsstand `main` (`19660ff`, 19.11.2026) · [Anforderungen](../../REQUIREMENTS.md) · [Datenvertrag](../DATENVERTRAG.md)

Das Diagramm zeigt einen Mehrfachimport so, wie er im Code abläuft: die Nutzerin wählt im geöffneten
Album mehrere Dateien, jede Datei wird einzeln geprüft und über den gemeinsamen Änderungskoordinator
übernommen. Der hervorgehobene Fehlerpfad ist das Duplikat (GR-04, UC-05/A1, AK-02.x): Es wird unter
der Bearbeitungssperre erkannt, bevor eine Kopie angelegt wird; der Bestand bleibt unverändert, der
Import geht mit der nächsten Datei weiter.

```mermaid
sequenceDiagram
    autonumber
    actor N as Nutzerin
    participant UI as AlbumNavigation / ImportAblauf
    participant IS as ImportService
    participant BS as JsonBestandSpeicher
    participant BA as DateiBildAnalyse
    participant K as DateiAenderungskoordinator
    participant B as Bestand
    participant AB as DateiBildAblage

    N->>UI: „Fotos importieren …“, Dateien im Dialog wählen
    UI->>IS: importiere(albumId, dateien) im Import-Hintergrundthread
    IS->>BS: laden()
    BS-->>IS: Bestand
    Note over IS: Album fehlt → RegelVerletzung ALBUM_NICHT_GEFUNDEN, nichts geprüft

    loop je Datei in Auswahlreihenfolge
        IS->>BA: analysiere(datei)
        alt Datei unzulässig (Format, Größe, kein Bild)
            BA-->>IS: Abgelehnt(grund)
            Note over IS: Ergebnis Abgelehnt(grund), ggf. zusätzlich ALBUM_VOLL – nächste Datei
        else Datei geprüft
            BA-->>IS: Geprueft(format, groesse, sha256)
            IS->>K: ausfuehren(planer)
            K->>K: Bearbeitungssperre holen
            K->>BS: laden()
            BS-->>K: aktueller Bestand
            K->>IS: planer.planen(aktuell)
            IS->>B: pruefeHinzufuegen(albumId, sha256)
            alt Duplikat im Album (Fehlerpfad)
                B-->>IS: DUPLIKAT_IM_ALBUM (ggf. auch ALBUM_VOLL)
                IS-->>K: Ablehnung (RegelVerletzung)
                Note over K: kein Journal, keine Kopie, kein Speichern
                K-->>IS: Ablehnung weitergereicht, Sperre freigegeben
                Note over IS: Ergebnis Abgelehnt(DUPLIKAT_IM_ALBUM) – nächste Datei
            else zulässig
                B-->>IS: keine Fehler
                IS->>B: mitFoto(neues Photo)
                B-->>IS: neuer Bestand
                IS-->>K: Plan.mitNeuerKopie(neu, NeueKopie)
                K->>K: Journal schreiben
                K->>AB: uebernehmen(original, id, format, sha256)
                AB-->>K: Kopie angelegt und geprüft
                K->>BS: speichern(neu)
                Note over K,BS: Commitpunkt: aktive Bestandsdatei atomar ersetzt
                K->>K: bereinigen, Journal abschließen, Sperre freigeben
                K-->>IS: Abgeschlossen(id, neu)
                Note over IS: Ergebnis Erfolg(dateiname, fotoId) – nächste Datei
            end
        end
    end

    IS-->>UI: ImportBericht(ergebnisse, abbruch)
    UI-->>N: Ergebnisübersicht je Datei (ImportErgebnisFenster), Album neu geladen
```

## Nachrichten und Zuständigkeiten

Jede Nachricht entspricht einer vorhandenen Operation. Geschäftsregeln prüft nur `Bestand`; der
`ImportService` koordiniert, der Koordinator schreibt.

| Nr. | Nachricht | Operation im Code | Zuständig für |
| --- | --- | --- | --- |
| 2 | `importiere` | [ImportService.importiere](../../src/main/java/de/dhbw/framevault/application/ImportService.java), aufgerufen aus [ImportAblauf.starten](../../src/main/java/de/dhbw/framevault/ui/ImportAblauf.java) | Use Case UC-05, ein Ergebnis je Datei (GR-12) |
| 3, 10 | `laden` | `BestandSpeicher.laden` ([JsonBestandSpeicher](../../src/main/java/de/dhbw/framevault/infrastructure/JsonBestandSpeicher.java)) | Bestand lesen |
| 5 | `analysiere` | `BildAnalyse.analysiere` ([DateiBildAnalyse](../../src/main/java/de/dhbw/framevault/infrastructure/DateiBildAnalyse.java)) | Original lesen, Format/Größe/Aufbau prüfen, SHA-256 bilden (GR-05/06); Original bleibt unverändert |
| 8, 9 | `ausfuehren`, Sperre | `Aenderungskoordinator.ausfuehren` ([DateiAenderungskoordinator](../../src/main/java/de/dhbw/framevault/infrastructure/DateiAenderungskoordinator.java)) | einziger Schreibweg (D6), Sperre über Prüfen und Ändern |
| 12 | `planen` | `Aenderungsplaner.planen`, im `ImportService` als Lambda | Änderung aus dem aktuellen Bestand berechnen, ohne Dateizugriff |
| 13 | `pruefeHinzufuegen` | [Bestand.pruefeHinzufuegen](../../src/main/java/de/dhbw/framevault/domain/Bestand.java) | Duplikat (SHA-256 im Album) und Kapazität (1.000 Fotos), alle zutreffenden Gründe (GR-03/04) |
| 14–16 | Ablehnung | private `Ablehnung extends RegelVerletzung` im `ImportService` | fachliche Ablehnung; der Koordinator ändert nichts und gibt sie weiter |
| 18 | `mitFoto` | `Bestand.mitFoto` | neuer Bestand; prüft dieselbe Regel erneut (Datenvertrag H) |
| 20 | `Plan.mitNeuerKopie` | [Plan](../../src/main/java/de/dhbw/framevault/application/Plan.java), [NeueKopie](../../src/main/java/de/dhbw/framevault/application/NeueKopie.java) | neuer Bestand plus anzulegende Kopie |
| 22 | `uebernehmen` | [DateiBildAblage.uebernehmen](../../src/main/java/de/dhbw/framevault/infrastructure/DateiBildAblage.java) | Kopie anlegen und gegen den erwarteten Hash prüfen (GR-11) |
| 24 | `speichern` | `BestandSpeicher.speichern` | Commitpunkt |
| 26 | Ergebnis | [AenderungsErgebnis](../../src/main/java/de/dhbw/framevault/application/AenderungsErgebnis.java) | einer von vier Ausgängen |
| 27 | `ImportBericht` | [ImportBericht](../../src/main/java/de/dhbw/framevault/application/ImportBericht.java), [ImportErgebnis](../../src/main/java/de/dhbw/framevault/application/ImportErgebnis.java) | Ergebnisse in Auswahlreihenfolge, optional Abbruchgrund |

## Weitere Ausgänge, nicht im Diagramm

Das Diagramm zeigt den Erfolg und das Duplikat. Die übrigen Ausgänge des Koordinators ordnet der
`ImportService` so zu (Abstimmung Joseph/Lennart/Tom, 10.11.2026; getestet in `ImportServiceTest` und
`ImportIntegrationTest`):

| Ausgang je Datei | Ergebnis der Datei | Mehrfachimport |
| --- | --- | --- |
| `NichtUebernommen` (Kopie oder Speichern gescheitert, sicher zurückgesetzt) | `Abgelehnt(SPEICHERFEHLER)` | geht weiter; frühere Erfolge bleiben (AK-10.5) |
| `NichtUebernommen(GESPERRT)` | `NichtBearbeitet` | endet, Abbruch `GESPERRT` |
| `BereinigungAusstehend` | `Erfolg` | endet, Abbruch `BEREINIGUNG_AUSSTEHEND` als Hinweis |
| `WiederherstellungErforderlich` | `Ungeklaert` | endet, Abbruch `WIEDERHERSTELLUNG_ERFORDERLICH` |
| `SpeicherFehler` beim Laden im Koordinator | `NichtBearbeitet` | endet, Abbruch `BESTAND_NICHT_LESBAR` |
| Album während des Imports entfernt | `NichtBearbeitet` | endet, Abbruch `ALBUM_NICHT_GEFUNDEN` |

Nach einem Abbruch erhalten alle übrigen Dateien `NichtBearbeitet`; sie werden nicht mehr analysiert.
