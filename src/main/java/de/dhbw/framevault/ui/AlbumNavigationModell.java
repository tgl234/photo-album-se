package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * UI-Zustand für UC-02, ohne JavaFX-Abhängigkeit oder eigene Fachregeln.
 * Aufrufe und Zustandsänderungen erfolgen auf dem UI-Thread, Service-Aufrufe im Hintergrund.
 */
final class AlbumNavigationModell {

    private final AlbumService service;
    private final Executor hintergrund;
    private final Executor oberflaeche;
    private final Consumer<Zustand> beiAenderung;
    private Zustand zustand = new Zustand(List.of(), null, null, List.of(), false, "");
    private long anfrage;
    private boolean geschlossen;

    AlbumNavigationModell(AlbumService service, Executor hintergrund, Executor oberflaeche,
                          Consumer<Zustand> beiAenderung) {
        this.service = Objects.requireNonNull(service);
        this.hintergrund = Objects.requireNonNull(hintergrund);
        this.oberflaeche = Objects.requireNonNull(oberflaeche);
        this.beiAenderung = Objects.requireNonNull(beiAenderung);
    }

    Zustand zustand() {
        return zustand;
    }

    void auswaehlen(AlbumId id) {
        if (geschlossen || zustand.laedt() || !zustand.fehler().isEmpty()) {
            return;
        }
        AlbumId auswahl = zustand.alben().stream().anyMatch(album -> album.id().equals(id)) ? id : null;
        zustand = new Zustand(zustand.alben(), auswahl, zustand.album(), zustand.fotos(), false, "");
    }

    void uebersichtLaden() {
        if (geschlossen) {
            return;
        }
        ladezustand(null);
        lade(service::alle, alben -> {
            AlbumId auswahl = alben.stream().anyMatch(album -> album.id().equals(zustand.auswahl()))
                    ? zustand.auswahl() : null;
            anzeigen(new Zustand(alben, auswahl, null, List.of(), false, ""));
        });
    }

    /**
     * Lädt die Übersicht nach einer Änderung (z. B. Album erstellt oder umbenannt) neu und wählt
     * das angegebene Album aus, falls es vorhanden ist. Ohne ID bleibt die bisherige Auswahl.
     */
    void nachAenderungLaden(AlbumId auswahl) {
        if (geschlossen) {
            return;
        }
        AlbumId neueAuswahl = auswahl != null ? auswahl : zustand.auswahl();
        zustand = new Zustand(zustand.alben(), neueAuswahl, null, List.of(), false, "");
        uebersichtLaden();
    }

    void albumOeffnen(AlbumId id) {
        if (geschlossen || zustand.laedt() || !zustand.fehler().isEmpty()) {
            return;
        }
        zustand.alben().stream().filter(album -> album.id().equals(id)).findFirst()
                .ifPresent(this::fotosLaden);
    }

    void erneutLaden() {
        if (geschlossen || zustand.laedt()) {
            return;
        }
        if (zustand.album() == null) {
            uebersichtLaden();
        } else {
            fotosLaden(zustand.album());
        }
    }

    void schliessen() {
        geschlossen = true;
        anfrage++;
    }

    private void fotosLaden(Album album) {
        ladezustand(album);
        lade(() -> service.fotosVon(album.id()), fotos -> anzeigen(
                new Zustand(zustand.alben(), album.id(), album, fotos, false, "")));
    }

    private void ladezustand(Album album) {
        anzeigen(new Zustand(zustand.alben(), album == null ? zustand.auswahl() : album.id(),
                album, List.of(), true, ""));
    }

    private <T> void lade(Supplier<T> laden, Consumer<T> uebernehmen) {
        long nummer = ++anfrage;
        try {
            hintergrund.execute(() -> {
                try {
                    T ergebnis = laden.get();
                    oberflaeche.execute(() -> {
                        if (aktuell(nummer)) {
                            uebernehmen.accept(ergebnis);
                        }
                    });
                } catch (RuntimeException fehler) {
                    oberflaeche.execute(() -> ladefehler(nummer, fehler));
                }
            });
        } catch (RuntimeException fehler) {
            ladefehler(nummer, fehler);
        }
    }

    private boolean aktuell(long nummer) {
        return !geschlossen && nummer == anfrage;
    }

    private void ladefehler(long nummer, RuntimeException fehler) {
        if (aktuell(nummer)) {
            String vorgang = zustand.album() == null ? "Die Alben" : "Die Fotoeinträge";
            anzeigen(new Zustand(zustand.alben(), zustand.auswahl(), zustand.album(), List.of(), false,
                    vorgang + " konnten nicht geladen werden. " + grund(fehler)));
        }
    }

    private static String grund(RuntimeException fehler) {
        if (fehler instanceof SpeicherFehler speicherFehler) {
            if (speicherFehler instanceof SpeicherFehler.OrdnerpfadBelegt) {
                // Nur dieser feste Nutzertext wird übernommen, keine beliebigen Ausnahmetexte.
                return speicherFehler.getMessage();
            }
            return switch (speicherFehler.art()) {
                case NICHT_LESBAR -> "Die gespeicherten Daten sind nicht lesbar. Bitte prüfe den Zugriff auf den Datenordner.";
                case BESCHAEDIGT -> "Die gespeicherten Daten sind beschädigt. Bitte FrameVault schließen. "
                        + "Vorhandene Dateien im Datenordner nicht löschen oder ersetzen.";
                case UNBEKANNTE_VERSION -> "Die gespeicherten Daten benötigen eine andere FrameVault-Version.";
                case UNKLARER_ZUSTAND -> "Eine Speicherung wurde möglicherweise unterbrochen. Bitte FrameVault schließen. "
                        + "Vorhandene Dateien im Datenordner nicht löschen oder ersetzen.";
                default -> "Beim Zugriff auf die gespeicherten Daten ist ein Fehler aufgetreten. Bitte versuche es erneut.";
            };
        }
        if (fehler instanceof RegelVerletzung regel
                && regel.art() == RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN) {
            return "Das Album ist nicht mehr vorhanden. Bitte kehre zur Übersicht zurück.";
        }
        return "Ein unerwarteter Fehler ist aufgetreten. Bitte wähle „Erneut versuchen“. "
                + "Falls der Fehler bestehen bleibt, FrameVault schließen und neu starten.";
    }

    private void anzeigen(Zustand neu) {
        zustand = neu;
        beiAenderung.accept(neu);
    }

    record Zustand(List<Album> alben, AlbumId auswahl, Album album, List<Photo> fotos,
                   boolean laedt, String fehler) {
        Zustand {
            alben = List.copyOf(alben);
            fotos = List.copyOf(fotos);
        }
    }
}
