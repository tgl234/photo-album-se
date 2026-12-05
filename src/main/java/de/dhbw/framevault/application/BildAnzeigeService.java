package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Nur lesender Anzeigezugriff über Foto- oder Album-ID (UC-02/06, GR-13, AK-IMG-01).
 * Fehlende oder unlesbare Kopien ändern weder Metadaten noch Zuordnungen. Aufrufe können
 * Datei-I/O auslösen und gehören in den Hintergrund-Executor der Oberfläche.
 */
public final class BildAnzeigeService {

    private final BestandSpeicher speicher;
    private final BildAblage ablage;

    public BildAnzeigeService(BestandSpeicher speicher, BildAblage ablage) {
        this.speicher = Objects.requireNonNull(speicher);
        this.ablage = Objects.requireNonNull(ablage);
    }

    /** @throws RegelVerletzung wenn die Foto-ID nicht im Bestand enthalten ist */
    public BildAnzeige bildFuer(PhotoId id) {
        Objects.requireNonNull(id, "Die Foto-ID darf nicht fehlen.");
        Photo foto = speicher.laden().foto(id).orElseThrow(() ->
                new RegelVerletzung(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN,
                        "Das Foto wurde nicht gefunden."));
        return anzeige(foto);
    }

    /** Lädt den Bestand einmal und liefert nur die Fotos dieses Albums in Importreihenfolge. */
    public List<BildAnzeige> bilderVon(AlbumId album) {
        Objects.requireNonNull(album, "Die Album-ID darf nicht fehlen.");
        Bestand bestand = speicher.laden();
        if (bestand.album(album).isEmpty()) {
            throw new RegelVerletzung(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN,
                    "Das Album wurde nicht gefunden.");
        }
        return bestand.fotosVon(album).stream().map(this::anzeige).toList();
    }

    /** Zeigt Fotos ohne Albumzuordnung aus einem einzigen Bestandsstand (GR-13). */
    public List<BildAnzeige> nichtZugeordneteBilder() {
        return speicher.laden().nichtZugeordnet().stream().map(this::anzeige).toList();
    }

    private BildAnzeige anzeige(Photo foto) {
        BildStatus status = ablage.pruefen(foto.bildDatei());
        Optional<Path> datei = status == BildStatus.VORHANDEN
                ? Optional.of(ablage.aufloesen(foto.bildDatei())) : Optional.empty();
        return new BildAnzeige(foto, status, datei);
    }
}
