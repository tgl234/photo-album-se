# FrameVault – Klassendiagramm

Block 3 · Implementierungsstand `main` (`19660ff`, abgeglichen am 19.11.2026) · [CRC-Karten](crc-karten.md)

Nachtrag 02.12.2026: `Photo` und seine Multiplizität zeigen den CR-1-Persistenzanteil
nach [ADR-005](../adr/ADR-005-datenformat-v2.md). Die Anwendungsdienste und
Löschoperationen sind weiterhin der v1.0-Stand; deren CR-1-Anpassung liegt bei Tom.

Das Diagramm zeigt das Domänenmodell und die Anwendungsdienste mit ihren Speicher-, Analyse- und Koordinationsschnittstellen. Die Anbindung an die Oberfläche ist in der [Architekturübersicht](../../ARCHITECTURE.md#1-schichten) beschrieben.

```mermaid
classDiagram
    direction TB

    namespace Domaene {
        class Bestand {
            +List~Album~ alben
            +List~Photo~ fotos
            +long naechsteImportPosition
            +albenSortiert() List~Album~
            +fotosVon(AlbumId) List~Photo~
            +namensKollision(AlbumName, AlbumId) Optional~Album~
            +pruefeHinzufuegen(AlbumId, Sha256) Set~HinzufuegenFehler~
            +nichtZugeordnet() List~Photo~
            +fotoMitInhalt(Sha256) Optional~Photo~
            +mitAlbum(Album) Bestand
            +mitUmbenanntemAlbum(AlbumId, AlbumName) Bestand
            +ohneAlbum(AlbumId) Bestand
            +mitFoto(Photo) Bestand
            +mitZuordnung(PhotoId, AlbumId) Bestand
            +ohneZuordnung(PhotoId, AlbumId) Bestand
            +ohneFoto(PhotoId) Bestand
            +mitGeaendertemFoto(Photo) Bestand
        }
        class Album {
            +AlbumId id
            +AlbumName name
            +Instant erstelltAm
            +mitName(AlbumName) Album
        }
        class AlbumName {
            +String wert
            +kollidiertMit(AlbumName) boolean
            +mitAnhangEins() Optional~AlbumName~
        }
        class Photo {
            +PhotoId id
            +List~AlbumId~ albumIds
            +List~String~ tags
            +mitTags(List~String~) Photo
            +mitAlbumIds(List~AlbumId~) Photo
            +istZugeordnet() boolean
            +BildPfad bildDatei
            +Bildformat format
            +Sha256 sha256
            +long groesseBytes
            +String originalDateiname
            +Optional~FotoTitel~ titel
            +Optional~FotoBeschreibung~ beschreibung
            +long importPosition
            +Instant importiertAm
        }
    }

    namespace Anwendung {
        class AlbumService {
            +alle() List~Album~
            +fotosVon(AlbumId) List~Photo~
            +erstellen(String) AenderungsErgebnis~NamensErgebnis~
            +umbenennen(AlbumId, String) AenderungsErgebnis~NamensErgebnis~
            +loeschInfo(AlbumId) LoeschInfo
            +loeschen(AlbumId) AenderungsErgebnis~Album~
            +nichtZugeordnete() List~Photo~
            +beimStartPruefen() StartZustand
            +bearbeitungsZustand() StartZustand
        }
        class NamensErgebnis {
            +Album album
            +String eingegebenerName
            +angepasst() boolean
            +hinweis() String
        }
        class ImportService {
            +importiere(AlbumId, List~Path~) ImportBericht
            +aendereTitel(PhotoId, String) AenderungsErgebnis~Photo~
            +aendereBeschreibung(PhotoId, String) AenderungsErgebnis~Photo~
            +zuAlbumHinzufuegen(PhotoId, AlbumId) AenderungsErgebnis~Photo~
            +entferne(AlbumId, PhotoId) AenderungsErgebnis~Photo~
            +loescheEndgueltig(PhotoId) AenderungsErgebnis~Photo~
        }
        class ImportBericht {
            +List~ImportErgebnis~ ergebnisse
            +Optional~Abbruch~ abbruch
        }
        class ImportErgebnis {
            <<interface>>
            +dateiname() String
        }
        class NeueKopie {
            +Path original
            +PhotoId id
            +Bildformat format
            +Sha256 erwartet
            +ziel() BildPfad
        }
        class AenderungsErgebnis {
            <<interface>>
            +sperrtWeitereAenderungen() boolean
        }
        class BildAnzeigeService {
            +bildFuer(PhotoId) BildAnzeige
            +bilderVon(AlbumId) List~BildAnzeige~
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
            +Bestand neu
            +List~NeueKopie~ neueKopien
            +List~BildPfad~ zuEntfernen
            +T wert
        }
        class BestandSpeicher {
            <<interface>>
            +laden() Bestand
            +speichern(Bestand) void
        }
        class BildAnalyse {
            <<interface>>
            +analysiere(Path) Ergebnis
        }
        class BildAblage {
            <<interface>>
            +uebernehmen(Path, PhotoId, Bildformat, Sha256) BildPfad
            +verwerfen(BildPfad) void
            +pruefen(BildPfad) BildStatus
            +existiert(BildPfad) boolean
            +aufloesen(BildPfad) Path
        }
    }

    namespace Infrastruktur {
        class DateiAenderungskoordinator
        class JsonBestandSpeicher
        class DateiBildAblage
        class InMemoryBestandSpeicher
        class InMemoryAenderungskoordinator
        class DateiBildAnalyse
    }

    Bestand --> "0..*" Album : alben
    Bestand --> "0..*" Photo : fotos
    Photo "0..1000" --> "0..*" Album : albumIds
    Album --> AlbumName : name

    AlbumService --> BestandSpeicher : liest
    AlbumService --> Aenderungskoordinator : schreibt
    AlbumService ..> NamensErgebnis : liefert
    NamensErgebnis --> Album : album
    ImportService --> BestandSpeicher : liest
    ImportService --> BildAnalyse : prüft Original
    ImportService --> Aenderungskoordinator : schreibt
    BildAnzeigeService --> BestandSpeicher : liest
    BildAnzeigeService --> BildAblage : prüft und löst Pfade auf
    Aenderungskoordinator ..> Aenderungsplaner : ruft unter Sperre auf
    Aenderungsplaner ..> Bestand : liest aktuellen Stand
    Aenderungsplaner ..> Plan : berechnet
    Plan --> Bestand : neu
    Plan --> "0..*" NeueKopie : neueKopien
    ImportService ..> ImportBericht : liefert
    ImportBericht --> "0..*" ImportErgebnis : ergebnisse
    Aenderungskoordinator ..> AenderungsErgebnis : liefert
    BestandSpeicher ..> Bestand : lädt und speichert

    DateiAenderungskoordinator ..|> Aenderungskoordinator
    JsonBestandSpeicher ..|> BestandSpeicher
    InMemoryBestandSpeicher ..|> BestandSpeicher
    InMemoryAenderungskoordinator ..|> Aenderungskoordinator
    DateiBildAblage ..|> BildAblage
    DateiBildAnalyse ..|> BildAnalyse
    DateiAenderungskoordinator --> JsonBestandSpeicher : lädt und speichert
    DateiAenderungskoordinator --> DateiBildAblage : legt Kopien an
```

`ImportErgebnis` umfasst die Varianten `Erfolg`, `Abgelehnt`, `NichtBearbeitet` und `Ungeklaert`. `AenderungsErgebnis` umfasst `Abgeschlossen`, `BereinigungAusstehend`, `NichtUebernommen` und `WiederherstellungErforderlich`.

Ein `Photo` kann über `albumIds` keinem, einem oder mehreren Alben zugeordnet sein.
Jedes Album enthält bis zu 1.000 Fotos. `Bestand` prüft alle Referenzen, Kapazität
und SHA-256-Duplikate je Album. Tags und Texte gehören global zum Foto.
Die Listen sind unveränderlich. [Geschäftsregeln](../../REQUIREMENTS.md#geschäftsregeln)

`Main.Start` verdrahtet `AlbumService`, `BildAnzeigeService` und `ImportService`. Album- und Importdienst verwenden dieselbe Koordinatorinstanz. `FrameVaultApp` erhält getrennte Executor-Parameter für Leseaufträge und Import aus `HintergrundAufgaben`. [Startpunkt](../../src/main/java/de/dhbw/framevault/Main.java)
