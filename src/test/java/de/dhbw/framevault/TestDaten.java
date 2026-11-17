package de.dhbw.framevault;

import static org.junit.jupiter.api.Assertions.fail;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BestandSpeicher;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.AlbumName;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.Sha256;

import de.dhbw.framevault.infrastructure.InMemoryAenderungskoordinator;
import java.time.Clock;
import java.time.Instant;

/** Hilfen zum Erzeugen von Testdaten. */
public final class TestDaten {

    public static final Instant ZEIT = Instant.parse("2026-11-05T09:15:00Z");

    private TestDaten() {
    }

    public static Album album(String name) {
        return new Album(AlbumId.neu(), new AlbumName(name), ZEIT);
    }

    /** Eindeutiger, gültiger SHA-256-Wert aus einer Zahl. */
    public static Sha256 hash(long nummer) {
        return new Sha256(String.format("%064x", nummer));
    }

    public static Photo foto(AlbumId album, long position, Sha256 inhalt) {
        PhotoId id = PhotoId.neu();
        return new Photo(id, album, BildPfad.fuer(id, Bildformat.JPEG), Bildformat.JPEG, inhalt, 1024,
                "IMG_" + position + ".jpg", FotoTitel.aus("Strand"), FotoBeschreibung.aus(""), position,
                ZEIT.plusSeconds(position));
    }

    /** AlbumService, der über den In-Memory-Koordinator auf denselben Speicher schreibt. */
    public static AlbumService albumService(BestandSpeicher speicher) {
        return new AlbumService(speicher, new InMemoryAenderungskoordinator(speicher));
    }

    public static AlbumService albumService(BestandSpeicher speicher, Clock uhr) {
        return new AlbumService(speicher, new InMemoryAenderungskoordinator(speicher), uhr);
    }

    /** Wert einer übernommenen Änderung; schlägt sonst fehl. */
    public static <T> T wert(AenderungsErgebnis<T> ergebnis) {
        return switch (ergebnis) {
            case AenderungsErgebnis.Abgeschlossen<T> ok -> ok.wert();
            case AenderungsErgebnis.BereinigungAusstehend<T> ok -> ok.wert();
            default -> fail("Änderung nicht übernommen: " + ergebnis);
        };
    }
}
