package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.ImportBericht;
import de.dhbw.framevault.application.ImportService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Ein Hintergrundauftrag mit festem Zielalbum; Zustandswechsel nur auf dem UI-Thread. */
final class ImportAblauf {
    record Ausgabe(ImportBericht bericht, String fehler, boolean unklar) {
        Ausgabe(ImportBericht bericht, String fehler) { this(bericht, fehler, false); }
    }

    private final AlbumService alben;
    private final ImportService dienst;
    private final Executor hintergrund;
    private final Executor oberflaeche;
    private final Runnable beiAenderung;
    private final Consumer<AlbumId> beiAbschluss;
    private final Map<AlbumId, Ausgabe> ausgaben = new HashMap<>();
    private AlbumId ziel;
    private String importSperre = "";
    private boolean geschlossen;

    ImportAblauf(AlbumService alben, ImportService dienst, Executor hintergrund, Executor oberflaeche,
                 Runnable beiAenderung, Consumer<AlbumId> beiAbschluss) {
        this.alben = alben;
        this.dienst = dienst;
        this.hintergrund = hintergrund;
        this.oberflaeche = oberflaeche;
        this.beiAenderung = beiAenderung;
        this.beiAbschluss = beiAbschluss;
    }

    boolean laeuft() { return ziel != null; }
    AlbumId ziel() { return ziel; }
    Ausgabe ausgabe(AlbumId album) { return ausgaben.get(album); }

    String sperrHinweis() {
        String albumSperre = AenderungsMeldungen.sperrHinweis(alben.bearbeitungsZustand());
        return importSperre.isEmpty() ? albumSperre : importSperre;
    }

    void starten(AlbumId album, List<Path> dateien) {
        if (geschlossen || laeuft() || !sperrHinweis().isEmpty() || dateien.isEmpty()) {
            return;
        }
        List<Path> auswahl = List.copyOf(dateien);
        ziel = album;
        beiAenderung.run();
        try {
            hintergrund.execute(() -> {
                Ausgabe ausgabe;
                try {
                    ausgabe = new Ausgabe(dienst.importiere(album, auswahl), "");
                } catch (RuntimeException fehler) {
                    boolean vorBeginn = fehler instanceof SpeicherFehler s
                            && s.art() != SpeicherFehler.Art.UNKLARER_ZUSTAND
                            || fehler instanceof RegelVerletzung r
                            && r.art() == RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN;
                    ausgabe = new Ausgabe(null, ImportMeldungen.fehler(fehler), !vorBeginn);
                }
                Ausgabe fertig = ausgabe;
                oberflaeche.execute(() -> abschliessen(album, fertig));
            });
        } catch (RuntimeException fehler) {
            abschliessen(album, new Ausgabe(null, "Der Import konnte nicht gestartet werden. Bitte erneut versuchen."));
        }
    }

    private void abschliessen(AlbumId album, Ausgabe ausgabe) {
        if (geschlossen) { return; }
        ziel = null;
        ausgaben.put(album, ausgabe);
        if (ausgabe.unklar()) { importSperre = AenderungsMeldungen.WIEDERHERSTELLUNG; }
        if (ausgabe.bericht() != null) {
            ausgabe.bericht().abbruch().ifPresent(grund -> {
                switch (grund) {
                    case BEREINIGUNG_AUSSTEHEND, WIEDERHERSTELLUNG_ERFORDERLICH ->
                            importSperre = ImportMeldungen.abbruch(grund);
                    // GESPERRT beendet den Batch, kann aber nur eine kurz belegte Dateisperre sein.
                    // Ein neuer Versuch läuft wieder vollständig durch den Koordinator.
                    case GESPERRT -> { }
                    default -> { }
                }
            });
        }
        beiAenderung.run();
        beiAbschluss.accept(album);
    }

    void schliessen() { geschlossen = true; }
}
