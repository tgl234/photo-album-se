# FrameVault – Architektur

Stand: 18.11.2026 · Grundlage: REQUIREMENTS.md v2.3, [Datenvertrag](docs/DATENVERTRAG.md) · Entscheidungen: [ADR-001](docs/adr/ADR-001-build-und-oberflaeche.md) (Build und Oberfläche), [ADR-002](docs/adr/ADR-002-json-und-datenordner.md) (JSON und Datenordner), [ADR-003](docs/adr/ADR-003-schichten-ports-adapter.md) (Schichten mit Ports und Adaptern), [ADR-004](docs/adr/ADR-004-ki-beschreibungsvorschlag.md) (KI-Komponente, Entwurf, Won't)

Dieses Dokument beschreibt den **implementierten** Stand einschließlich der Main-Anbindung (Teil von #14). Geplante, noch nicht umgesetzte Teile sind ausdrücklich als „geplant“ markiert.

## 1 Schichten

**Ergänzung 18.11.2026 (Teil von #18, #39 im UI-Branch gemergt):** Main übergibt AlbumService,
BildAnzeigeService und ImportService an den Fünfer-Konstruktor von `FrameVaultApp`, dazu zwei
getrennte Worker aus `HintergrundAufgaben`. Derselbe JSON-Speicher versorgt alle drei Dienste;
AlbumService und ImportService verwenden exakt dieselbe Koordinatorinstanz. Der Startcheck bleibt
vor jeder möglichen Änderung erhalten. Main beendet beim Schließen beide Worker.

- Lesen: `Main` → `FrameVaultApp` → `AlbumNavigation`/`AlbumNavigationModell` → AlbumService und
  BildAnzeigeService über `framevault-laden`. Vorschau-Dekodierung bleibt im JavaFX-Hintergrundladen.
- Import: dieselben Übergabepunkte → `ImportAblauf` → ImportService über `framevault-import`.
  Ein Batch bindet sich an Album-ID und Dateiauswahl. Ein zweiter Import ist währenddessen gesperrt;
  Navigation, Galerie und Einzelansicht können ihre Leseaufträge unabhängig ausführen.
- Berichte bleiben nach Album-ID gespeichert. Eine verspätete Antwort öffnet kein verlassenes Album
  und ersetzt keine fremde Galerie. Nach Erfolgen wird nur das noch angezeigte Zielalbum neu geladen;
  bei geöffneter Einzelansicht erst bei Rückkehr zur Galerie.
- `GESPERRT` allein unterscheidet eine kurz belegte Dateisperre nicht vom offenen Journal. Es beendet
  den Batch, wird aber nicht als dauerhafte UI-Wiederherstellungssperre gespeichert. Ein erneuter
  Versuch läuft vollständig durch den Koordinator, der ein weiterhin offenes Journal ablehnt.
  Gemeldete Bereinigung, Wiederherstellung und der bekannte Album-Bearbeitungszustand sperren
  weiter. Keine Runtime-Startprüfung oder eigene Dateisystemprüfung der UI zur Entsperrung.

Die bisherigen Zwei-/Drei-/Vierer-Konstruktoren bleiben erhalten. Für produktiven parallelen Import
und Navigation verwendet Main die getrennten Executor-Parameter des Fünfer-Konstruktors.

Abhängigkeiten zeigen nur nach innen. Die Domäne kennt weder JavaFX noch Dateien noch JSON (NFA-03). Nur der Startpunkt `Main.Start` kennt alle Schichten und setzt die konkreten Klassen zusammen.

```mermaid
flowchart TB
    subgraph ui["ui (JavaFX)"]
        App[FrameVaultApp] --> Nav[AlbumNavigation] --> Modell[AlbumNavigationModell]
    end
    subgraph application["application"]
        AS[AlbumService]
        IS[ImportService]
        BILD[BildAnzeigeService]
        BS{{"«Port» BestandSpeicher"}}
        BA{{"«Port» BildAblage"}}
        AK{{"«Port» Aenderungskoordinator"}}
        AN{{"«Port» BildAnalyse"}}
    end
    subgraph domain["domain"]
        Bestand --- Album --- Photo
    end
    subgraph infrastructure["infrastructure"]
        JSON[JsonBestandSpeicher]
        DBA[DateiBildAblage]
        DAK[DateiAenderungskoordinator]
        DAN[DateiBildAnalyse]
        MEM[InMemoryBestandSpeicher / InMemoryAenderungskoordinator]
    end
    Main["Main.Start (Verdrahtung)"] -.erzeugt.-> App & AS & BILD & JSON & DBA & DAK
    Modell --> AS & BILD
    BILD --> BS & BA
    AS --> BS & AK
    IS --> BS & AK & AN
    AS & IS --> Bestand
    JSON -. implementiert .-> BS
    MEM -. implementiert .-> BS & AK
    DBA -. implementiert .-> BA
    DAK -. implementiert .-> AK
    DAN -. implementiert .-> AN
```

| Paket | Verantwortung | Wichtige Klassen |
| --- | --- | --- |
| `domain` | Regeln und Wertobjekte, unveränderlich | `AlbumName` (1–50 Codepoints, Vergleich ohne Groß-/Kleinschreibung, „1“-Anhang), `Album`, `Photo`, `Bestand` (Integrität, Kapazität 1.000, Duplikate per SHA-256), `TextRegeln`, `FotoTitel`, `FotoBeschreibung`, `BildPfad`, `Sha256`, `RegelVerletzung` |
| `application` | Anwendungsfälle und Ports | `AlbumService` (`alle`, `fotosVon`, `erstellen`, `umbenennen`, `loeschInfo`, `loeschen`, `beimStartPruefen`), `ImportService` (`importiere`, `aendereTitel`, `aendereBeschreibung`), `BildAnzeigeService`, `BildAnzeige`, `BildStatus`, `NamensErgebnis`, `ImportBericht`, `ImportErgebnis`; Ports `BestandSpeicher`, `BildAblage`, `Aenderungskoordinator` (mit `Aenderungsplaner`, `Plan`, `AenderungsErgebnis`, `StartZustand`), `BildAnalyse`; `SpeicherFehler` |
| `infrastructure` | Adapter für Dateien und JSON | `JsonBestandSpeicher`, `DateiBildAblage`, `DateiAenderungskoordinator` (Journal, Recovery, Sperre), `DateiBildAnalyse`, `Datenordner`, `Hashing`, `InMemoryBestandSpeicher` und `InMemoryAenderungskoordinator` (Tests) |
| `ui` | Anzeige, Eingaben, Meldungen | `FrameVaultApp`, `AlbumNavigation`, `AlbumNavigationModell`, `AlbumFormular`, `AlbumFormularModell`, `AlbumLoeschAblauf`, `AenderungsMeldungen`, `KachelGalerie`, `BildVorschau`, `BildVorschauModell` |

## 2 Klassendiagramm (Domäne und Anwendung)

```mermaid
classDiagram
    direction LR
    class AlbumService {
        +alle() List~Album~
        +fotosVon(AlbumId) List~Photo~
        +erstellen(String) AenderungsErgebnis~NamensErgebnis~
        +umbenennen(AlbumId, String) AenderungsErgebnis~NamensErgebnis~
        +loeschInfo(AlbumId) LoeschInfo
        +loeschen(AlbumId) AenderungsErgebnis~Album~
        +beimStartPruefen() StartZustand
        +bearbeitungsZustand() StartZustand
    }
    class BestandSpeicher {
        <<interface>>
        +laden() Bestand
        +speichern(Bestand)
    }
    class BildAblage {
        <<interface>>
        +uebernehmen(Path, PhotoId, Bildformat, Sha256) BildPfad
        +verwerfen(BildPfad)
        +existiert(BildPfad) boolean
        +aufloesen(BildPfad) Path
    }
    class ImportService {
        +importiere(AlbumId, List~Path~) ImportBericht
        +aendereTitel(PhotoId, String) AenderungsErgebnis~Photo~
        +aendereBeschreibung(PhotoId, String) AenderungsErgebnis~Photo~
    }
    class Aenderungskoordinator {
        <<interface>>
        +ausfuehren(Aenderungsplaner~T~) AenderungsErgebnis~T~
        +beimStartPruefen() StartZustand
    }
    class Aenderungsplaner {
        <<interface>>
        +planen(Bestand) Plan~T~
    }
    class Plan {
        +neu Bestand
        +neueKopien List~NeueKopie~
        +zuEntfernen List~BildPfad~
        +wert T
    }
    class AenderungsErgebnis {
        <<sealed>>
        Abgeschlossen
        BereinigungAusstehend
        NichtUebernommen
        WiederherstellungErforderlich
    }
    class BildAnalyse {
        <<interface>>
        +analysiere(Path) Ergebnis
    }
    class NamensErgebnis {
        +album Album
        +eingegebenerName String
        +angepasst() boolean
        +hinweis() String
    }
    class Bestand {
        +alben List~Album~
        +fotos List~Photo~
        +naechsteImportPosition long
        +albenSortiert() List~Album~
        +fotosVon(AlbumId) List~Photo~
        +namensKollision(AlbumName, AlbumId) Optional~Album~
        +pruefeHinzufuegen(AlbumId, Sha256) Set~HinzufuegenFehler~
        +mitAlbum(Album) Bestand
        +mitUmbenanntemAlbum(AlbumId, AlbumName) Bestand
        +mitFoto(Photo) Bestand
    }
    class Album {
        +id AlbumId
        +name AlbumName
        +erstelltAm Instant
    }
    class AlbumName {
        +wert String
        +vergleichsSchluessel() String
        +mitAnhangEins() Optional~AlbumName~
    }
    class Photo {
        +id PhotoId
        +albumId AlbumId
        +bildDatei BildPfad
        +format Bildformat
        +sha256 Sha256
        +groesseBytes long
        +originalDateiname String
        +titel Optional~FotoTitel~
        +beschreibung Optional~FotoBeschreibung~
        +importPosition long
        +importiertAm Instant
    }
    AlbumService --> BestandSpeicher : liest
    AlbumService --> Aenderungskoordinator : schreibt
    ImportService --> BestandSpeicher : liest
    ImportService --> Aenderungskoordinator : schreibt
    ImportService --> BildAnalyse : prüft Datei
    Aenderungskoordinator ..> Aenderungsplaner : ruft unter Sperre
    Aenderungsplaner ..> Plan : liefert
    Aenderungskoordinator ..> AenderungsErgebnis : liefert
    DateiAenderungskoordinator ..|> Aenderungskoordinator
    InMemoryAenderungskoordinator ..|> Aenderungskoordinator
    DateiBildAnalyse ..|> BildAnalyse
    AlbumService ..> NamensErgebnis
    BestandSpeicher ..> Bestand
    Bestand "1" *-- "0..*" Album
    Bestand "1" *-- "0..*" Photo
    Album --> AlbumName
    Photo --> "1" Album : albumId
    JsonBestandSpeicher ..|> BestandSpeicher
    InMemoryBestandSpeicher ..|> BestandSpeicher
    DateiBildAblage ..|> BildAblage
```

In v1.0 gehört jedes Foto zu genau einem Album (`Photo.albumId`). Mehrfachzuordnung kommt erst mit CR-1 in v1.1.

Kapazität (GR-03) und Duplikate (GR-04) prüft `Bestand.pruefeHinzufuegen` – an genau einer Stelle. `Bestand` ist das Aggregat aus Alben und Fotos, weil beide gemeinsam atomar gespeichert werden (ADR-002/003) und Fotos mit CR-1 mehreren Alben zugeordnet werden. Deshalb hält `Album` keine eigene Fotoliste (abweichend vom Folienbeispiel, begründet in [KI-Review des Klassendiagramms](docs/ai-usage/architektur-klassendiagramm-review.md)). **Geplante Folgearbeit (Block 3, #42):** CRC-Karten und Klassendiagramm (Robin) sowie die Sequenz „Foto hinzufügen“ mit Duplikat-Fehlerpfad (Joseph) kommen in eigenen PRs unter `docs/design/`; der Ordner existiert noch nicht.

## 3 Sequenz: Album erstellen mit Namenskollision (UC-01, GR-02) – implementiert

Seit #35 schreibt `AlbumService` ausschließlich über den Änderungskoordinator (D6). Namensprüfung und neuer Bestand entstehen im `Aenderungsplaner`, den der Koordinator **unter der Bearbeitungssperre** mit dem aktuell geladenen Bestand aufruft; einen direkten Schreibweg über `BestandSpeicher.speichern` gibt es im Dienst nicht. Rückgabe ist `AenderungsErgebnis<NamensErgebnis>`. In der Oberfläche ruft `AlbumFormular` über `AlbumFormularModell` den Dienst im Hintergrund auf; bei Regelverletzung oder „nicht übernommen“ bleibt der Dialog mit der Eingabe offen.

```mermaid
sequenceDiagram
    actor N as Nutzer:in
    participant UI as AlbumFormular
    participant S as AlbumService
    participant K as Aenderungskoordinator
    participant D as Bestand / AlbumName
    N->>UI: Name „Urlaub“ eingeben
    UI->>S: erstellen("Urlaub")
    S->>D: new AlbumName("Urlaub") – bereinigen, Länge prüfen
    S->>K: ausfuehren(planer)
    K->>K: Bearbeitungssperre holen, aktuellen Bestand laden
    K->>S: planer.planen(aktuell)
    S->>D: namensKollision("Urlaub") → „urlaub“ existiert
    S->>D: mitAnhangEins() → „Urlaub1“, erneut prüfen
    alt „Urlaub1“ frei
        S-->>K: Plan.nurBestand(aktuell.mitAlbum(neu), NamensErgebnis)
        K->>K: Bestandsdatei atomar ersetzen (Commitpunkt)
        K-->>S: Abgeschlossen(NamensErgebnis angepasst = true)
        S-->>UI: AenderungsErgebnis
        UI-->>N: Hinweis: gespeichert als „Urlaub1“
    else auch „Urlaub1“ vergeben oder zu lang
        S-->>K: RegelVerletzung NAME_VERGEBEN
        K-->>S: Ausnahme weitergegeben, nichts geändert
        S-->>UI: RegelVerletzung
        UI-->>N: bitte anderen Namen eingeben (nichts gespeichert)
    else Sperre belegt oder Speichern scheitert
        K-->>S: NichtUebernommen(GESPERRT / SPEICHERN_FEHLGESCHLAGEN), alter Bestand erhalten
        S-->>UI: AenderungsErgebnis
        UI-->>N: Grund anzeigen (AenderungsMeldungen)
    end
```

Kann schon der aktuelle Bestand nicht geladen werden, wirft der Koordinator `SpeicherFehler`, bevor geplant wird (nichts verändert). Ein unklarer Commit ergibt `WiederherstellungErforderlich`; der Dienst sperrt dann weitere Änderungen.

## 4 Sequenz: Album löschen mit Commitpunkt (UC-04, D6)

Festgelegt im Datenvertrag (D6, §5) und in REQUIREMENTS v2.3. Umgesetzt: Koordinator `DateiAenderungskoordinator` (PL-03, #34), `AlbumService.loeschen` mit Bestätigung in der Übersicht (PL-02). Alle Schreibvorgänge des `AlbumService` (Erstellen, Umbenennen, Löschen) laufen über den Koordinator; `Main.Start.init()` ruft beim Start **einmal** `AlbumService.beimStartPruefen()` auf, bevor die Oberfläche Änderungen anbietet; danach merkt sich der Dienst den Zustand aus jedem Ergebnis (`bearbeitungsZustand()`). Meldet der Koordinator „Bereinigung ausstehend“ oder „Wiederherstellung erforderlich“, sperrt die Übersicht „Neues Album“, „Umbenennen“ und „Löschen“ und zeigt einen Hinweis.

```mermaid
sequenceDiagram
    participant S as AlbumService
    participant K as DateiAenderungskoordinator
    participant J as Journal
    participant B as Bildkopien
    participant P as JSON-Datei
    S->>K: ausfuehren(planer) nach Bestätigung
    K->>S: planer.planen(aktuell) → Plan.mitEntfernen(ohneAlbum, Kopien, Album)
    K->>J: alten und neuen Bestand sichern
    K->>B: Kopien des Albums reversibel in Recovery-Ordner verschieben
    alt Fehler vor dem Commit
        K->>B: zurückverschieben
        K-->>S: nicht übernommen (alter Zustand nachweislich erhalten)
    else
        K->>P: aktive Datei atomar ersetzen = Commitpunkt
        K->>B: Recovery-Ordner bereinigen
        alt Bereinigung ok
            K->>J: Journal abschließen
            K-->>S: übernommen – abgeschlossen
        else Bereinigung scheitert
            K-->>S: übernommen – Bereinigung ausstehend (nächster Start versucht erneut)
        end
    end
    Note over K,P: Unklarer Commit oder gescheiterter Rollback → „Wiederherstellung erforderlich“, weitere Änderungen gesperrt
```

Bei **„übernommen – Bereinigung ausstehend“** bleiben Journal und Bearbeitungssperre erhalten. Beim nächsten Start wird die Bereinigung vor jeder weiteren Änderung erneut versucht. Scheitert sie wieder, bleiben Journal, Sperre und der Hinweis weiterhin bestehen; der bereits übernommene Bestand wird dabei nicht zurückgesetzt.

## 5 Fehlerbehandlung

- **Regelfehler** (`RegelVerletzung` mit `Art`, z. B. `NAME_LEER`, `NAME_VERGEBEN`) entstehen in der Domäne bzw. im Dienst und werden nicht gespeichert.
- **Speicherfehler** (`SpeicherFehler` mit `Art`: nicht lesbar, beschädigt, unbekannte Version, unklarer Zustand, Schreibfehler, Kopie fehlerhaft; dazu die Unterklasse `OrdnerpfadBelegt`, wenn im Datenordnerpfad eine Datei statt eines Ordners liegt) entstehen in den Adaptern. Die UI übersetzt die Art in verständliche Meldungen ohne technische Details.

## 6 Oberfläche (PL-05)

Stand: 19.11.2026 im Integrationsbranch von #38. Dieser Abschnitt dokumentiert Navigation, Galerie und Importanbindung. Technische Grundlage: [ADR-001](docs/adr/ADR-001-build-und-oberflaeche.md), gemeinsame Verträge: [DATENVERTRAG](docs/DATENVERTRAG.md).

- `Main.Start` übernimmt die zentrale Verdrahtung außerhalb der UI-Schicht. Datenordner und Speicher werden einmal erzeugt; AlbumService und ImportService teilen sich denselben Dateikoordinator. Der Fünfer-Konstruktor von `FrameVaultApp` erhält getrennte Import-/Lese-Worker aus `HintergrundAufgaben`; beide werden beim Schließen beendet.
- `FrameVaultApp` baut das Fenster und reicht Dienste und Executor-Parameter an `AlbumNavigation` weiter. Die bisherigen Konstruktoren bleiben kompatibel. Die UI kennt keine Infrastruktur und verwendet die gemeinsamen `Album`-, `AlbumId`-, `Photo`-, `BildAnzeige`-, `ImportBericht`- und `BildStatus`-Typen; keine Beispiele im Anwendungsstart.
- `AlbumNavigationModell` hält ausschließlich UI-Zustand, Auswahl, Lade- und Fehlerstatus. Es ruft die Anwendungsdienste im Hintergrund auf; Ergebnisse werden über `Platform.runLater` auf dem JavaFX-Thread angezeigt. Anfragenummern für Album und Einzelfoto verwerfen verspätete Antworten. `BildVorschau` übernimmt asynchrones JavaFX-Laden und Platzhalter; ihr eigenes UI-Lademodell entwertet alte Bildantworten und beim Verlassen werden Listener/Ladeaufträge entfernt. Die Zustandsmodelle sind mit kontrollierten Testdoubles ohne JavaFX prüfbar.
- `AlbumService.alle()` liefert `List<Album>` nach Erstellzeit und ID. Die Übersicht zeigt Namen, da `Album` keine Fotoanzahl enthält. Ein zusätzlicher vollständiger Bestandsabruf pro Album wird vermieden.
- Mit Bilddienst lädt die Galerie `BildAnzeigeService.bilderVon(AlbumId)`, die Einzelansicht `bildFuer(PhotoId)`. Bildstatus und Pfad stammen ausschließlich vom Dienst. Titel/Beschreibung bleiben bei fehlenden Kopien und Ladefehlern sichtbar; bei fehlgeschlagenem Einzelabruf bleiben die zuletzt gelieferten Metadaten erhalten. Der weiterhin verfügbare Zweier-Konstruktor verwendet `AlbumService.fotosVon(AlbumId)` für die Metadatenansicht. Die Navigation übernimmt keine Fachregeln und speichert nie.
- Beim Zurückkehren oder Aktualisieren wird die Übersicht neu geladen. Die Auswahl wird anhand von `AlbumId` wiederhergestellt, auch wenn Name oder Listenposition geändert wurden; bei fehlender ID wird sie aufgehoben.
- `KachelGalerie` gruppiert Fotos in Importreihenfolge in virtualisierten `ListView`-Reihen mit bis zu sechs Kacheln. Niklas bestätigt am 16.11.2026 als gemeinsame Messreferenz eine Szene von 1280 × 800 logischen Pixeln (ohne OS-Rahmen, einschließlich Bedienung/Innenabständen): fünf vollständige Reihen mit 30 Vorschauen. Das Messwerkzeug aus #32 verwendet dieselbe bestätigte Geometrie; [Messdefinition und Grenzen](docs/NFA-05.md) bleiben vom Geometrienachweis getrennt. Schmalere Fenster haben weniger Spalten und bleiben scrollbar. Vorschauen starten nach dem Layout nur für sichtbare Zellen samt VirtualFlow-Puffer; unsichtbare Mess-/Accessibility-Zellen starten keine Bildladungen. Beim Recycling werden alte Ladungen entwertet, beim Ansichtswechsel vollständig geschlossen. Die Fotoauswahl bleibt über `PhotoId` beim Neuladen, Größenwechsel und Rückkehr aus der Einzelansicht erhalten. Das separat gespeicherte Scrollziel bleibt beim Spaltenumbau erhalten; die zugehörige Zeile wird erst nach aktuellem Skin-/Zeilenlayout berechnet. Titel stehen auf der Kachel, vollständige Texte zusätzlich im Tooltip/zugänglichen Text und in der Einzelansicht. [Bedienung und Prüfung](docs/BILDANZEIGE.md#kompakte-kachelgalerie--16112026).

PL-03 ist vorhanden und für das Lesen eingebunden. `JsonBestandSpeicher` verwendet `framevault-data.json` im bestehenden plattformspezifischen Datenordner (Windows: `%LOCALAPPDATA%\FrameVault`, macOS: `~/Library/Application Support/FrameVault`). `framevault.home` kann den Ort für Tests überschreiben. Ein fehlender Erstbestand ist leer; unlesbare, beschädigte, unbekannte oder unklare Bestände werden als Fehler gemeldet. Auch JSON `null` und eine Datei im Datenordnerpfad gelten nicht als leer. Die UI übersetzt Fehlerarten in verständliche Meldungen und bietet Wiederholen an, ohne technische Ausnahmeinhalte anzuzeigen. Die Navigation liest ausschließlich.

Die Schichtengrenzen bleiben: UI → Anwendung → Domäne; Infrastruktur implementiert Anwendungsports. Nur der Startpunkt setzt die konkreten Komponenten zusammen. Die getrennten Import-/Lese-Worker halten Leseaufträge während eines Imports frei; Schreibschutz und Instanzsperre liefert weiterhin der gemeinsame Änderungskoordinator (§4).

Integrationsstand und offene Nachweise:

- **Albumformulare:** integriert; gemeinsame Formular-/Galerietests prüfen Neuladen und ID-Auswahl. Der bestehende Windows-Neustartnachweis und die automatisierten Prüfungen sind in TESTING.md getrennt dokumentiert.
- **Main/Bildanzeige (12.11.):** Verdrahtung implementiert; `MainJavaFxTest` prüft Main.Start, dekodiertes Einzelbild, Metadaten und Executor-Ende. Lennart bestätigt die Mac-Sichtprüfung von Galerie/Einzelansicht, fehlender Kopie nach echtem Neustart und Dekodierfehler. Fremdes Review/CI des Main-Pakets, weitere Plattformen und NFA-05 bleiben offen. Import- und Fotometadatendienste sind nicht an den Start/UI angebunden. [Vertrag und Nachweise](docs/BILDANZEIGE.md).
- **D6 (Integrationsstand 19.11.):** integriert. `DateiAenderungskoordinator` mit Journal, Recovery und Sperre (#34); `AlbumService` schreibt nur noch über ihn, Album löschen mit Bestätigung und Sperrhinweis in der Übersicht (#35, siehe §3/§4). Die Abschnitte oben vom 12.11. zu „nur lesender Navigation“ sind historisch; Formulare, Löschen und im vorliegenden #38-Branch der seit #39 angebundene Import verwenden denselben Koordinator. Offen bleiben die Fototextbearbeitung in der Oberfläche, Mehrfachzuordnung (CR-1) und die NFA-05-Abnahme.

## 7 KI-Komponente (Entwurf, nicht umgesetzt)

Nach UD-08 enthält die App keine KI-Funktion. Der im Kurs verlangte Entwurf steht in [ADR-004](docs/adr/ADR-004-ki-beschreibungsvorschlag.md): ein Port `DescriptionSuggester` in `application`, ein Adapter in `infrastructure` und ein Anwendungsfall, der Vorschläge nur nach Bestätigung über `ImportService.aendereBeschreibung` speichert. Priorität **Won't (diese Version)**. Im Code existieren weder Port noch Adapter.
