package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.NamensErgebnis;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * UI-Zustand des Albumformulars für UC-01 (erstellen) und UC-03 (umbenennen), ohne JavaFX.
 *
 * <p>Enthält keine Namensregeln: Länge, Leerraum, Eindeutigkeit und die „1“-Anpassung prüft
 * ausschließlich {@link AlbumService}. Das Modell übersetzt nur dessen Ergebnis bzw. Fehler in
 * Meldungen. Aufrufe erfolgen auf dem UI-Thread, der Dienst läuft im Hintergrund.
 */
final class AlbumFormularModell {

    /** Was das Formular tut. */
    enum Vorgang { ERSTELLEN, UMBENENNEN }

    /**
     * @param speichert {@code true}, solange der Dienst arbeitet; dann keine zweite Eingabe
     * @param fehler    Meldung zur letzten Eingabe; leer, wenn keine
     * @param ergebnis  gesetzt nach erfolgreichem Speichern, sonst {@code null}
     * @param gesperrt  {@code true}, wenn der Koordinator weitere Änderungen sperrt (D6);
     *                  dann ist nur noch Schließen/Abbrechen möglich
     */
    record Zustand(boolean speichert, String fehler, NamensErgebnis ergebnis, boolean gesperrt) {
        Zustand {
            Objects.requireNonNull(fehler);
        }

        Zustand(boolean speichert, String fehler, NamensErgebnis ergebnis) {
            this(speichert, fehler, ergebnis, false);
        }

        boolean fertig() {
            return ergebnis != null;
        }
    }

    private final AlbumService service;
    private final Executor hintergrund;
    private final Executor oberflaeche;
    private final Vorgang vorgang;
    private final AlbumId album;
    private final Consumer<Zustand> beiAenderung;
    private Zustand zustand = new Zustand(false, "", null);
    private boolean geschlossen;

    private AlbumFormularModell(AlbumService service, Executor hintergrund, Executor oberflaeche,
                                Vorgang vorgang, AlbumId album, Consumer<Zustand> beiAenderung) {
        this.service = Objects.requireNonNull(service);
        this.hintergrund = Objects.requireNonNull(hintergrund);
        this.oberflaeche = Objects.requireNonNull(oberflaeche);
        this.vorgang = Objects.requireNonNull(vorgang);
        this.album = album;
        this.beiAenderung = Objects.requireNonNull(beiAenderung);
    }

    static AlbumFormularModell erstellen(AlbumService service, Executor hintergrund, Executor oberflaeche,
                                         Consumer<Zustand> beiAenderung) {
        return new AlbumFormularModell(service, hintergrund, oberflaeche, Vorgang.ERSTELLEN, null, beiAenderung);
    }

    static AlbumFormularModell umbenennen(AlbumService service, Executor hintergrund, Executor oberflaeche,
                                          AlbumId album, Consumer<Zustand> beiAenderung) {
        return new AlbumFormularModell(service, hintergrund, oberflaeche, Vorgang.UMBENENNEN,
                Objects.requireNonNull(album), beiAenderung);
    }

    Vorgang vorgang() {
        return vorgang;
    }

    Zustand zustand() {
        return zustand;
    }

    /** Übergibt die Eingabe unverändert an den Dienst. Während des Speicherns oder danach ohne Wirkung. */
    void absenden(String eingabe) {
        if (geschlossen || zustand.speichert() || zustand.fertig() || zustand.gesperrt()) {
            return;
        }
        if (!service.bearbeitungsZustand().aenderungenErlaubt()) {
            anzeigen(new Zustand(false, AenderungsMeldungen.GESPERRT, null, true));
            return;
        }
        String text = eingabe == null ? "" : eingabe;
        anzeigen(new Zustand(true, "", null));
        try {
            hintergrund.execute(() -> {
                try {
                    AenderungsErgebnis<NamensErgebnis> ergebnis = vorgang == Vorgang.ERSTELLEN
                            ? service.erstellen(text)
                            : service.umbenennen(album, text);
                    Zustand neu = switch (ergebnis) {
                        case AenderungsErgebnis.Abgeschlossen<NamensErgebnis> ok -> new Zustand(false, "", ok.wert());
                        case AenderungsErgebnis.BereinigungAusstehend<NamensErgebnis> ok ->
                                new Zustand(false, "", ok.wert());
                        default -> new Zustand(false,
                                AenderungsMeldungen.fehler(ergebnis, "Das Album wurde nicht gespeichert."), null,
                                ergebnis.sperrtWeitereAenderungen());
                    };
                    oberflaeche.execute(() -> uebernehmen(neu));
                } catch (RuntimeException fehler) {
                    oberflaeche.execute(() -> uebernehmen(fehlerZustand(fehler)));
                }
            });
        } catch (RuntimeException fehler) {
            anzeigen(new Zustand(false, meldung(fehler), null));
        }
    }

    /** Ein unklarer Speicherzustand sperrt wie „Wiederherstellung erforderlich“ (D6); sonst ist eine neue Eingabe möglich. */
    private static Zustand fehlerZustand(RuntimeException fehler) {
        if (fehler instanceof SpeicherFehler speicherFehler
                && speicherFehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
            return new Zustand(false, AenderungsMeldungen.WIEDERHERSTELLUNG, null, true);
        }
        return new Zustand(false, meldung(fehler), null);
    }

    /** Formular wurde geschlossen; spätere Ergebnisse werden nicht mehr gemeldet. */
    void schliessen() {
        geschlossen = true;
    }

    private void uebernehmen(Zustand neu) {
        if (!geschlossen) {
            anzeigen(neu);
        }
    }

    private void anzeigen(Zustand neu) {
        zustand = neu;
        beiAenderung.accept(neu);
    }

    /** Verständliche Meldung (NFA-01, höchstens 50 Wörter) ohne technische Details. */
    static String meldung(RuntimeException fehler) {
        if (fehler instanceof RegelVerletzung regel) {
            return switch (regel.art()) {
                case NAME_LEER -> "Bitte gib einen Albumnamen ein.";
                case NAME_ZU_LANG -> "Der Albumname darf höchstens 50 Zeichen lang sein.";
                case NAME_VERGEBEN -> "Dieser Name ist bereits vergeben, auch mit angehängter „1“. "
                        + "Bitte gib einen anderen Namen ein.";
                case ALBUM_NICHT_GEFUNDEN -> "Das Album ist nicht mehr vorhanden. "
                        + "Bitte schließe das Formular und lade die Übersicht neu.";
                default -> "Der Name wurde nicht übernommen. Bitte prüfe die Eingabe.";
            };
        }
        if (fehler instanceof SpeicherFehler speicherFehler) {
            if (speicherFehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
                return "Eine Speicherung wurde möglicherweise unterbrochen. Bitte FrameVault schließen. "
                        + "Vorhandene Dateien im Datenordner nicht löschen oder ersetzen.";
            }
            return "Das Album konnte nicht gespeichert werden. Bitte versuche es erneut.";
        }
        return "Ein unerwarteter Fehler ist aufgetreten. Bitte versuche es erneut.";
    }
}
