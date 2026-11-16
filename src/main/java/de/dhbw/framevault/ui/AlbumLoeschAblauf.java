package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Ablauf von UC-04 ohne JavaFX: Löschinfo laden → bestätigen lassen → löschen → melden.
 *
 * <p>Dienstaufrufe laufen im Hintergrund, Rückmeldungen auf dem UI-Thread. Jede Anfrage trägt
 * eine Nummer; nach {@link #schliessen()} oder einer neueren Anfrage werden verspätete
 * Antworten verworfen, damit nach dem Schließen des Fensters kein Dialog mehr erscheint.
 */
final class AlbumLoeschAblauf {

    /** Was die Oberfläche anbieten muss. Alle Aufrufe kommen auf dem UI-Thread. */
    interface Oberflaeche {
        /** Fragt nach; ruft genau einen der beiden Callbacks auf. */
        void bestaetigen(AlbumService.LoeschInfo info, Runnable loeschen, Runnable abbrechen);

        void melden(String text, boolean fehler);

        void neuLaden();
    }

    private final AlbumService service;
    private final Executor hintergrund;
    private final Executor oberflaeche;
    private final Oberflaeche ui;
    private long anfrage;
    private boolean laeuft;
    private boolean geschlossen;

    AlbumLoeschAblauf(AlbumService service, Executor hintergrund, Executor oberflaeche, Oberflaeche ui) {
        this.service = Objects.requireNonNull(service);
        this.hintergrund = Objects.requireNonNull(hintergrund);
        this.oberflaeche = Objects.requireNonNull(oberflaeche);
        this.ui = Objects.requireNonNull(ui);
    }

    /** {@code true} vom Start bis zur letzten Rückmeldung; die Oberfläche sperrt so lange Schreibaktionen. */
    boolean laeuft() {
        return laeuft;
    }

    /** Startet das Löschen; ohne Wirkung, solange schon eine Anfrage läuft oder nach dem Schließen. */
    void starten(AlbumId id) {
        Objects.requireNonNull(id);
        if (geschlossen || laeuft) {
            return;
        }
        long nummer = ++anfrage;
        laeuft = true;
        imHintergrund(nummer, () -> {
            AlbumService.LoeschInfo info = service.loeschInfo(id);
            return () -> ui.bestaetigen(info,
                    () -> bestaetigt(nummer, id),
                    () -> beenden(nummer, "", false));
        });
    }

    /** Fenster wird geschlossen: laufende Anfrage entwerten, keine Rückmeldungen mehr. */
    void schliessen() {
        geschlossen = true;
        anfrage++;
        laeuft = false;
    }

    private void bestaetigt(long nummer, AlbumId id) {
        if (!gueltig(nummer)) {
            return;
        }
        imHintergrund(nummer, () -> {
            AenderungsErgebnis<Album> ergebnis = service.loeschen(id);
            return () -> {
                if (ergebnis instanceof AenderungsErgebnis.BereinigungAusstehend<Album>) {
                    beenden(nummer, AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND, false);
                } else {
                    beenden(nummer, AenderungsMeldungen.fehler(ergebnis, "Das Album wurde nicht gelöscht."),
                            !ergebnis.uebernommen());
                }
            };
        });
    }

    /** Führt {@code arbeit} im Hintergrund aus und deren Ergebnis-Aktion auf dem UI-Thread, falls noch gültig. */
    private void imHintergrund(long nummer, java.util.function.Supplier<Runnable> arbeit) {
        try {
            hintergrund.execute(() -> {
                Runnable danach;
                try {
                    danach = arbeit.get();
                } catch (RuntimeException fehler) {
                    String text = AlbumFormularModell.meldung(fehler);
                    danach = () -> beenden(nummer, text, true);
                }
                Runnable aktion = danach;
                oberflaeche.execute(() -> {
                    if (gueltig(nummer)) {
                        aktion.run();
                    }
                });
            });
        } catch (RuntimeException fehler) {
            beenden(nummer, AlbumFormularModell.meldung(fehler), true);
        }
    }

    private void beenden(long nummer, String text, boolean fehler) {
        if (!gueltig(nummer)) {
            return;
        }
        laeuft = false;
        ui.neuLaden();
        if (!text.isEmpty()) {
            ui.melden(text, fehler);
        }
    }

    private boolean gueltig(long nummer) {
        return !geschlossen && nummer == anfrage;
    }
}
