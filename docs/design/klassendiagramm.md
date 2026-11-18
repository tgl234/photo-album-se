# FrameVault – Klassendiagramm

Block 3 · Implementierungsstand `main` (`9017bca`, 18.11.2026) · [CRC-Karten](crc-karten.md)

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
            +mitAlbum(Album) Bestand
            +mitUmbenanntemAlbum(AlbumId, AlbumName) Bestand
            +ohneAlbum(AlbumId) Bestand
            +mitFoto(Photo) Bestand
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
            +AlbumId albumId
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
        class DateiBildAnalyse
    }

    Bestand --> "0..*" Album : alben
    Bestand --> "0..*" Photo : fotos
    Photo "0..1000" --> "1" Album : albumId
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
    BestandSpeicher ..> Bestand : lädt und speichert

    DateiAenderungskoordinator ..|> Aenderungskoordinator
    JsonBestandSpeicher ..|> BestandSpeicher
    DateiBildAblage ..|> BildAblage
    DateiBildAnalyse ..|> BildAnalyse
    DateiAenderungskoordinator --> JsonBestandSpeicher : lädt und speichert
    DateiAenderungskoordinator --> DateiBildAblage : legt Kopien an
```

Jedes `Photo` gehört über `albumId` zu genau einem `Album`. Ein Album enthält bis zu 1.000 Fotos. `Bestand` prüft die Zuordnung, die Kapazität und SHA-256-Duplikate im jeweiligen Album. [Geschäftsregeln](../../REQUIREMENTS.md#geschäftsregeln)

`ImportService` und `DateiBildAnalyse` sind implementiert. Die JavaFX-Verdrahtung auf diesem Stand bindet `AlbumService` und `BildAnzeigeService` ein. [Startpunkt](../../src/main/java/de/dhbw/framevault/Main.java)
