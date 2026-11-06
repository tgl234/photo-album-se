package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.AlbumName;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Use Cases für Alben (UC-01 erstellen, UC-02 anzeigen, UC-03 umbenennen; FA-03/05/06).
 *
 * <p>Jede Änderung lädt den Bestand, ändert ihn im Speicher und speichert ihn vollständig.
 * Bei einer Ablehnung oder einem Speicherfehler bleibt der gespeicherte Bestand unverändert
 * (NFA-02). Löschen folgt mit dem Änderungskoordinator (D6).
 */
public class AlbumService {

    private final BestandSpeicher speicher;
    private final Clock uhr;

    public AlbumService(BestandSpeicher speicher, Clock uhr) {
        this.speicher = Objects.requireNonNull(speicher);
        this.uhr = Objects.requireNonNull(uhr);
    }

    public AlbumService(BestandSpeicher speicher) {
        this(speicher, Clock.systemUTC());
    }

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
     * Legt ein leeres Album an (UC-01). Bei einer Namenskollision wird einmal „1“ angehängt;
     * ist auch dieser Name vergeben oder zu lang, wird nichts gespeichert (GR-02, UD-15).
     *
     * @throws RegelVerletzung bei leerem, zu langem oder nicht anpassbarem Namen
     * @throws SpeicherFehler  wenn nicht gespeichert werden konnte
     */
    public NamensErgebnis erstellen(String eingabe) {
        AlbumName gewuenscht = new AlbumName(eingabe);
        Bestand bestand = speicher.laden();
        AlbumName name = freierName(bestand, gewuenscht, null);
        Album album = new Album(AlbumId.neu(), name, uhr.instant());
        speicher.speichern(bestand.mitAlbum(album));
        return new NamensErgebnis(album, gewuenscht.wert());
    }

    /**
     * Benennt ein Album um (UC-03). Es gelten dieselben Regeln wie beim Erstellen; der eigene
     * unveränderte Name ist keine Kollision (A-04). Fotos und Zuordnungen bleiben erhalten.
     */
    public NamensErgebnis umbenennen(AlbumId id, String eingabe) {
        AlbumName gewuenscht = new AlbumName(eingabe);
        Bestand bestand = speicher.laden();
        Album alt = bestand.album(id).orElseThrow(AlbumService::albumNichtGefunden);
        if (alt.name().equals(gewuenscht)) {
            return new NamensErgebnis(alt, gewuenscht.wert());
        }
        AlbumName name = freierName(bestand, gewuenscht, id);
        Bestand neu = bestand.mitUmbenanntemAlbum(id, name);
        speicher.speichern(neu);
        return new NamensErgebnis(neu.album(id).orElseThrow(), gewuenscht.wert());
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
