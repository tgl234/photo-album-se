package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.AlbumName;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.domain.Tag;
import de.dhbw.framevault.domain.TagFilter;
import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Use Cases für Alben (UC-01 erstellen, UC-02 anzeigen, UC-03 umbenennen, UC-04 löschen).
 *
 * <p>Gelesen wird über den {@link BestandSpeicher}, geschrieben ausschließlich über den
 * {@link Aenderungskoordinator} (Datenvertrag D6, §5). Namensprüfung und Änderung laufen im
 * Planer unter der Bearbeitungssperre; eine {@link RegelVerletzung} ändert nichts.
 *
 * <p>Der Dienst merkt sich, ob weitere Änderungen erlaubt sind ({@link #bearbeitungsZustand()}):
 * nach dem Startcheck und nach jedem Ergebnis, das weitere Änderungen sperrt.
 */
public class AlbumService {

    private final BestandSpeicher speicher;
    private final Aenderungskoordinator koordinator;
    private final Clock uhr;
    private volatile StartZustand zustand = StartZustand.BEREIT;

    public AlbumService(BestandSpeicher speicher, Aenderungskoordinator koordinator, Clock uhr) {
        this.speicher = Objects.requireNonNull(speicher);
        this.koordinator = Objects.requireNonNull(koordinator);
        this.uhr = Objects.requireNonNull(uhr);
    }

    public AlbumService(BestandSpeicher speicher, Aenderungskoordinator koordinator) {
        this(speicher, koordinator, Clock.systemUTC());
    }

    /** Angaben für die Löschbestätigung (GR-08): Album und Anzahl der enthaltenen Fotos. */
    public record LoeschInfo(Album album, int anzahlFotos) {
    }

    // ------------------------------------------------------------------ Bearbeitungszustand

    /**
     * Wertet beim Start ein offenes Journal aus (vor jeder Änderung aufrufen). Dauert ggf.
     * (Rollback/Bereinigung), daher nicht auf dem UI-Thread.
     */
    public StartZustand beimStartPruefen() {
        zustand = koordinator.beimStartPruefen();
        return zustand;
    }

    /** Ob Änderungen erlaubt sind; die Oberfläche sperrt sonst alle Schreibaktionen. */
    public StartZustand bearbeitungsZustand() {
        return zustand;
    }

    // ------------------------------------------------------------------ Lesen

    /** Alle Alben nach Erstellzeitpunkt (D4). */
    public List<Album> alle() {
        return speicher.laden().albenSortiert();
    }

    /** Fotos eines Albums nach Importreihenfolge (D4). */
    public List<Photo> fotosVon(AlbumId albumId) {
        Bestand bestand = speicher.laden();
        if (bestand.album(albumId).isEmpty()) {
            throw albumNichtGefunden();
        }
        return bestand.fotosVon(albumId);
    }

    /**
     * Fotos eines Albums nach Tag gefiltert (UC-11, CR-1.4), in Importreihenfolge. Die
     * Trefferzahl ist die Größe der Liste; {@link TagFilter#keiner()} liefert alle Fotos.
     * Nur lesend: Filtern und Aufheben ändern nichts (A-10).
     */
    public List<Photo> fotosVon(AlbumId albumId, TagFilter filter) {
        Objects.requireNonNull(filter, "Der Filter darf nicht fehlen.");
        return filter.anwenden(fotosVon(albumId), Photo::fotoTags);
    }

    /**
     * Alle Tags der Fotos eines Albums, etwa zur Auswahl des Filters: je Bedeutung einmal
     * (ohne Groß-/Kleinschreibung) in der Schreibweise des ersten Vorkommens, alphabetisch.
     */
    public List<Tag> tagsIn(AlbumId albumId) {
        List<Tag> gefunden = new ArrayList<>();
        for (Photo foto : fotosVon(albumId)) {
            for (Tag tag : foto.fotoTags().alle()) {
                if (gefunden.stream().noneMatch(tag::gleichBedeutend)) {
                    gefunden.add(tag);
                }
            }
        }
        gefunden.sort(Comparator.comparing(tag -> tag.wert().toLowerCase(Locale.ROOT)));
        return List.copyOf(gefunden);
    }

    /** Fotos ohne Albumzuordnung nach Importreihenfolge (GR-13/GR-16 ab v1.1). */
    public List<Photo> nichtZugeordnete() {
        return speicher.laden().nichtZugeordnet();
    }

    /** Für die Bestätigungsabfrage vor dem Löschen. */
    public LoeschInfo loeschInfo(AlbumId id) {
        Bestand bestand = sperrtBeiUnklaremZustand(speicher::laden);
        Album album = bestand.album(id).orElseThrow(AlbumService::albumNichtGefunden);
        return new LoeschInfo(album, bestand.anzahlFotos(id));
    }

    // ------------------------------------------------------------------ Ändern

    /**
     * Legt ein leeres Album an (UC-01). Bei einer Namenskollision wird einmal „1“ angehängt;
     * ist auch dieser Name vergeben oder zu lang, wird nichts gespeichert (GR-02, UD-15).
     *
     * @throws RegelVerletzung bei leerem, zu langem oder nicht anpassbarem Namen
     * @throws SpeicherFehler  wenn der Bestand vor der Änderung nicht geladen werden kann; bei
     *                         {@code UNKLARER_ZUSTAND} sind danach alle Änderungen gesperrt
     */
    public AenderungsErgebnis<NamensErgebnis> erstellen(String eingabe) {
        AlbumName gewuenscht = new AlbumName(eingabe);
        return ausfuehren(aktuell -> {
            AlbumName name = freierName(aktuell, gewuenscht, null);
            Album album = new Album(AlbumId.neu(), name, uhr.instant());
            return Plan.nurBestand(aktuell.mitAlbum(album), new NamensErgebnis(album, gewuenscht.wert()));
        });
    }

    /**
     * Benennt ein Album um (UC-03). Es gelten dieselben Regeln wie beim Erstellen; der eigene
     * unveränderte Name ist keine Kollision (A-04). Fotos und Zuordnungen bleiben erhalten.
     */
    public AenderungsErgebnis<NamensErgebnis> umbenennen(AlbumId id, String eingabe) {
        AlbumName gewuenscht = new AlbumName(eingabe);
        return ausfuehren(aktuell -> {
            Album alt = aktuell.album(id).orElseThrow(AlbumService::albumNichtGefunden);
            if (alt.name().equals(gewuenscht)) {
                return Plan.nurBestand(aktuell, new NamensErgebnis(alt, gewuenscht.wert()));
            }
            Bestand neu = aktuell.mitUmbenanntemAlbum(id, freierName(aktuell, gewuenscht, id));
            return Plan.nurBestand(neu, new NamensErgebnis(neu.album(id).orElseThrow(), gewuenscht.wert()));
        });
    }

    /**
     * Löscht ein Album (UC-04, ab v1.1: GR-16, AK-07.4). Entfernt nur das Album und die
     * Zuordnungen seiner Fotos; es wird keine Bildkopie gelöscht. Fotos ohne weitere Zuordnung
     * bleiben unter „Nicht zugeordnete Fotos“. Die Bestätigung holt die Oberfläche vorher ein
     * (GR-08). Reiner Bestandsvorgang ohne Dateioperation.
     *
     * @return eines der vier Ergebnisse; der Wert ist das gelöschte Album
     * @throws RegelVerletzung {@code ALBUM_NICHT_GEFUNDEN}, wenn das Album nicht (mehr) existiert
     */
    public AenderungsErgebnis<Album> loeschen(AlbumId id) {
        Objects.requireNonNull(id);
        return ausfuehren(aktuell -> {
            Album album = aktuell.album(id).orElseThrow(AlbumService::albumNichtGefunden);
            return Plan.nurBestand(aktuell.ohneAlbum(id), album);
        });
    }

    private <T> AenderungsErgebnis<T> ausfuehren(Aenderungsplaner<T> planer) {
        AenderungsErgebnis<T> ergebnis = sperrtBeiUnklaremZustand(() -> koordinator.ausfuehren(planer));
        if (ergebnis instanceof AenderungsErgebnis.BereinigungAusstehend<T>) {
            zustand = StartZustand.BEREINIGUNG_AUSSTEHEND;
        } else if (ergebnis instanceof AenderungsErgebnis.WiederherstellungErforderlich<T>) {
            zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
        } else if (ergebnis.sperrtWeitereAenderungen() && zustand == StartZustand.BEREIT) {
            zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
        }
        return ergebnis;
    }

    /**
     * Ein {@link SpeicherFehler.Art#UNKLARER_ZUSTAND} beim Laden vor einer Änderung heißt: Eine
     * frühere Speicherung wurde möglicherweise unterbrochen. Wie bei
     * {@link AenderungsErgebnis.WiederherstellungErforderlich} sind danach keine Änderungen mehr
     * erlaubt. Die Sperre gilt im gemeinsamen Koordinator und damit auch für andere Dienste; die
     * Ausnahme wird unverändert weitergegeben.
     */
    private <T> T sperrtBeiUnklaremZustand(Supplier<T> aufruf) {
        try {
            return aufruf.get();
        } catch (SpeicherFehler fehler) {
            if (fehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
                zustand = StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH;
                koordinator.unklarenZustandMelden();
            }
            throw fehler;
        }
    }

    private static AlbumName freierName(Bestand bestand, AlbumName gewuenscht, AlbumId ausser) {
        if (bestand.namensKollision(gewuenscht, ausser).isEmpty()) {
            return gewuenscht;
        }
        return gewuenscht.mitAnhangEins()
                .filter(kandidat -> bestand.namensKollision(kandidat, ausser).isEmpty())
                .orElseThrow(() -> new RegelVerletzung(RegelVerletzung.Art.NAME_VERGEBEN,
                        "Der Name „" + gewuenscht.wert() + "“ ist bereits vergeben. Bitte gib einen anderen Namen ein."));
    }

    private static RegelVerletzung albumNichtGefunden() {
        return new RegelVerletzung(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, "Das Album wurde nicht gefunden.");
    }
}
