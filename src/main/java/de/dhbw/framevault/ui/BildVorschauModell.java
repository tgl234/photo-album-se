package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.BildAnzeige;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;

/** Nur UI-Ladezustand; alle Aufrufe einschließlich Rückmeldungen erfolgen auf dem UI-Thread. */
final class BildVorschauModell<T> {

    static final String FEHLT = "Die Bilddatei fehlt. Der Eintrag bleibt erhalten.";
    static final String NICHT_LESBAR = "Die Bilddatei kann nicht gelesen werden. Der Eintrag bleibt erhalten.";
    static final String LADEFEHLER = "Die Bilddatei kann nicht geladen werden. Der Eintrag bleibt erhalten.";
    private final Lader<T> lader;
    private final Consumer<Zustand<T>> beiAenderung;
    private Runnable abbrechen = () -> { };
    private Zustand<T> zustand = new Zustand<>(null, "");
    private long anfrage;
    private boolean geschlossen;

    BildVorschauModell(Lader<T> lader, Consumer<Zustand<T>> beiAenderung) {
        this.lader = Objects.requireNonNull(lader);
        this.beiAenderung = Objects.requireNonNull(beiAenderung);
    }

    Zustand<T> zustand() {
        return zustand;
    }

    void anzeigen(BildAnzeige anzeige) {
        if (geschlossen) {
            return;
        }
        stoppen();
        long nummer = anfrage;
        switch (anzeige.status()) {
            case FEHLT -> uebernehmen(null, FEHLT);
            case KEINE_REGULAERE_DATEI, NICHT_LESBAR -> uebernehmen(null, NICHT_LESBAR);
            case VORHANDEN -> {
                uebernehmen(null, "Bild wird geladen …");
                try {
                    abbrechen = lader.laden(anzeige.datei().orElseThrow(),
                            bild -> {
                                if (aktuell(nummer)) {
                                    uebernehmen(bild, "");
                                }
                            },
                            () -> {
                                if (aktuell(nummer)) {
                                    uebernehmen(null, LADEFEHLER);
                                }
                            });
                } catch (RuntimeException fehler) {
                    if (aktuell(nummer)) {
                        uebernehmen(null, LADEFEHLER);
                    }
                }
            }
        }
    }

    void hinweis(String text) {
        if (!geschlossen) {
            stoppen();
            uebernehmen(null, text);
        }
    }

    void schliessen() {
        geschlossen = true;
        stoppen();
    }

    private void stoppen() {
        anfrage++;
        abbrechen.run();
        abbrechen = () -> { };
    }

    private boolean aktuell(long nummer) {
        return !geschlossen && nummer == anfrage;
    }

    private void uebernehmen(T bild, String hinweis) {
        zustand = new Zustand<>(bild, hinweis);
        beiAenderung.accept(zustand);
    }

    record Zustand<T>(T bild, String hinweis) {
    }

    /** Startet asynchrones Dekodieren; Rückgabe entfernt Listener und bricht den Ladeversuch ab. */
    @FunctionalInterface
    interface Lader<T> {
        Runnable laden(Path datei, Consumer<T> geladen, Runnable fehlgeschlagen);
    }
}
