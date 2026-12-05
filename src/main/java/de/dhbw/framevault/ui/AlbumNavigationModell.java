package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AlbumService;
import de.dhbw.framevault.application.BildAnzeige;
import de.dhbw.framevault.application.BildAnzeigeService;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Album;
import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * UI-Zustand für UC-02/06, ohne JavaFX-Abhängigkeit oder eigene Fachregeln.
 * Aufrufe und Zustandsänderungen erfolgen auf dem UI-Thread, Service-Aufrufe im Hintergrund.
 */
final class AlbumNavigationModell {

    private final AlbumService service;
    private final Optional<BildAnzeigeService> bildService;
    private final Executor hintergrund;
    private final Executor oberflaeche;
    private final Consumer<Zustand> beiAenderung;
    private Zustand zustand = new Zustand(List.of(), null, null, List.of(), List.of(), null, false, "");
    private long anfrage;
    private long fotoAnfrage;
    private boolean geschlossen;
    private boolean galerieVeraltet;
    private boolean nichtZugeordnetAktiv;

    AlbumNavigationModell(AlbumService service, Executor hintergrund, Executor oberflaeche,
                          Consumer<Zustand> beiAenderung) {
        this(service, Optional.empty(), hintergrund, oberflaeche, beiAenderung);
    }

    AlbumNavigationModell(AlbumService service, BildAnzeigeService bilder, Executor hintergrund,
                          Executor oberflaeche, Consumer<Zustand> beiAenderung) {
        this(service, Optional.of(bilder), hintergrund, oberflaeche, beiAenderung);
    }

    private AlbumNavigationModell(AlbumService service, Optional<BildAnzeigeService> bilder,
                                 Executor hintergrund, Executor oberflaeche, Consumer<Zustand> beiAenderung) {
        this.service = Objects.requireNonNull(service);
        this.bildService = bilder;
        this.hintergrund = Objects.requireNonNull(hintergrund);
        this.oberflaeche = Objects.requireNonNull(oberflaeche);
        this.beiAenderung = Objects.requireNonNull(beiAenderung);
    }

    Zustand zustand() {
        return zustand;
    }

    boolean nichtZugeordnetAktiv() {
        return nichtZugeordnetAktiv;
    }

    void nichtZugeordneteOeffnen() {
        if (geschlossen || bildService.isEmpty()) {
            return;
        }
        nichtZugeordnetAktiv = true;
        ladezustand(null);
        lade(() -> bildService.orElseThrow().nichtZugeordneteBilder(), bilder -> anzeigen(
                new Zustand(zustand.alben(), zustand.auswahl(), null,
                        bilder.stream().map(BildAnzeige::foto).toList(), bilder, null, false, "")));
    }

    void auswaehlen(AlbumId id) {
        if (geschlossen || zustand.laedt() || !zustand.fehler().isEmpty()) {
            return;
        }
        AlbumId auswahl = zustand.alben().stream().anyMatch(album -> album.id().equals(id)) ? id : null;
        zustand = new Zustand(zustand.alben(), auswahl, zustand.album(), zustand.fotos(),
                zustand.bilder(), zustand.foto(), false, "");
    }

    void uebersichtLaden() {
        if (geschlossen) {
            return;
        }
        nichtZugeordnetAktiv = false;
        ladezustand(null);
        lade(service::alle, alben -> {
            AlbumId auswahl = alben.stream().anyMatch(album -> album.id().equals(zustand.auswahl()))
                    ? zustand.auswahl() : null;
            anzeigen(new Zustand(alben, auswahl, null, List.of(), List.of(), null, false, ""));
        });
    }

    /**
     * Lädt die Übersicht nach einer Änderung (z. B. Album erstellt oder umbenannt) neu und wählt
     * das angegebene Album aus, falls es vorhanden ist. Ohne ID bleibt die bisherige Auswahl.
     * Foto-/Bildlisten und Einzelfotozustand gehören zur verlassenen Ansicht und werden geleert.
     */
    void nachAenderungLaden(AlbumId auswahl) {
        if (geschlossen) {
            return;
        }
        AlbumId neueAuswahl = auswahl != null ? auswahl : zustand.auswahl();
        zustand = new Zustand(zustand.alben(), neueAuswahl, null,
                List.of(), List.of(), null, false, "");
        // Entwertet auch ausstehende Album-/Fotoantworten über die vorhandenen Anfragenummern.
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
        if (zustand.foto() != null) {
            fotoOeffnen(zustand.foto().foto().id());
        } else if (nichtZugeordnetAktiv) {
            nichtZugeordneteOeffnen();
        } else if (zustand.album() == null) {
            uebersichtLaden();
        } else {
            fotosLaden(zustand.album());
        }
    }

    void schliessen() {
        geschlossen = true;
        anfrage++;
        fotoAnfrage++;
    }

    void fotoOeffnen(PhotoId id) {
        if (geschlossen || zustand.laedt() || !zustand.fehler().isEmpty() || bildService.isEmpty()) {
            return;
        }
        zustand.fotos().stream().filter(foto -> foto.id().equals(id)).findFirst().ifPresent(foto -> {
            long albumNummer = anfrage;
            long nummer = ++fotoAnfrage;
            anzeigen(zustand.mitFoto(new FotoZustand(foto, null, true, "")));
            lade(() -> bildService.orElseThrow().bildFuer(id),
                    bild -> anzeigen(zustand.mitFoto(new FotoZustand(bild.foto(), bild, false, ""))),
                    fehler -> anzeigen(zustand.mitFoto(new FotoZustand(foto, null, false,
                            "Das Foto konnte nicht geladen werden. " + grund(fehler)))),
                    () -> aktuell(albumNummer) && nummer == fotoAnfrage);
        });
    }

    void zurGalerie() {
        if (!geschlossen) {
            fotoAnfrage++;
            if (galerieVeraltet && zustand.album() != null) {
                fotosLaden(zustand.album());
            } else {
                anzeigen(zustand.mitFoto(null));
            }
        }
    }

    /** Aktualisiert die gespeicherten Metadaten in Einzelansicht und Galerie. */
    void fotoAktualisieren(Photo foto) {
        boolean inAktuellerGalerie = nichtZugeordnetAktiv ? foto.albumIds().isEmpty()
                : zustand.album() != null && foto.albumIds().contains(zustand.album().id());
        if (geschlossen || !inAktuellerGalerie
                || zustand.fotos().stream().noneMatch(alt -> alt.id().equals(foto.id()))) {
            return;
        }
        var fotos = zustand.fotos().stream().map(alt -> alt.id().equals(foto.id()) ? foto : alt).toList();
        var bilder = zustand.bilder().stream().map(alt -> mitFototext(alt, foto)).toList();
        FotoZustand detail = zustand.foto();
        if (detail != null && detail.foto().id().equals(foto.id())) {
            BildAnzeige bild = detail.bild() == null ? null : mitFototext(detail.bild(), foto);
            detail = new FotoZustand(foto, bild, detail.laedt(), detail.fehler());
        }
        anzeigen(new Zustand(zustand.alben(), zustand.auswahl(), zustand.album(),
                fotos, bilder, detail, zustand.laedt(), zustand.fehler()));
    }

    private static BildAnzeige mitFototext(BildAnzeige bild, Photo foto) {
        return bild.foto().id().equals(foto.id()) ? new BildAnzeige(foto, bild.status(), bild.datei()) : bild;
    }

    void fotoEntfernt(AlbumId album, PhotoId foto) {
        if (geschlossen || zustand.album() == null || !zustand.album().id().equals(album)) {
            return;
        }
        if (zustand.laedt()) {
            fotosLaden(zustand.album());
            return;
        }
        ausGalerieEntfernen(Set.of(foto));
    }

    void nichtZugeordneteNachladen() {
        if (nichtZugeordnetAktiv) {
            nichtZugeordneteOeffnen();
        }
    }

    void nichtZugeordnetesFotoEntfernt(PhotoId foto) {
        nichtZugeordneteFotosEntfernt(Set.of(foto));
    }

    /** Entfernt übernommene Zuordnungen oder Löschungen aus der offenen Ansicht. */
    void nichtZugeordneteFotosEntfernt(Set<PhotoId> fotos) {
        if (geschlossen || !nichtZugeordnetAktiv || fotos.isEmpty()) {
            return;
        }
        if (zustand.laedt()) {
            // Der ausstehende Bestandsabruf könnte noch von vor der Änderung stammen.
            nichtZugeordneteOeffnen();
        } else {
            ausGalerieEntfernen(fotos);
        }
    }

    private void ausGalerieEntfernen(Set<PhotoId> entfernt) {
        var fotos = zustand.fotos().stream().filter(eintrag -> !entfernt.contains(eintrag.id())).toList();
        if (fotos.size() == zustand.fotos().size()) {
            return;
        }
        var bilder = zustand.bilder().stream().filter(eintrag -> !entfernt.contains(eintrag.foto().id())).toList();
        FotoZustand detail = zustand.foto();
        if (detail != null && entfernt.contains(detail.foto().id())) {
            fotoAnfrage++;
            detail = null;
        }
        anzeigen(new Zustand(zustand.alben(), zustand.auswahl(), zustand.album(),
                fotos, bilder, detail, false, zustand.fehler()));
    }

    /** Eine Importantwort gehört immer ihrem ursprünglichen Album, auch nach einem Wechsel. */
    void nachImportLaden(AlbumId ziel) {
        if (geschlossen || zustand.album() == null || !zustand.album().id().equals(ziel)) {
            return;
        }
        if (zustand.foto() != null) {
            galerieVeraltet = true;
        } else {
            fotosLaden(zustand.album());
        }
    }

    private void fotosLaden(Album album) {
        nichtZugeordnetAktiv = false;
        ladezustand(album);
        if (bildService.isPresent()) {
            lade(() -> bildService.orElseThrow().bilderVon(album.id()), bilder -> anzeigen(
                    new Zustand(zustand.alben(), album.id(), album,
                            bilder.stream().map(BildAnzeige::foto).toList(), bilder, null, false, "")));
        } else {
            // Bestehender Start ohne Bilddienst: ausschließlich die bisherige Metadatenansicht.
            lade(() -> service.fotosVon(album.id()), fotos -> anzeigen(
                    new Zustand(zustand.alben(), album.id(), album, fotos, List.of(), null, false, "")));
        }
    }

    private void ladezustand(Album album) {
        galerieVeraltet = false;
        fotoAnfrage++;
        anzeigen(new Zustand(zustand.alben(), album == null ? zustand.auswahl() : album.id(),
                album, List.of(), List.of(), null, true, ""));
    }

    private <T> void lade(Supplier<T> laden, Consumer<T> uebernehmen) {
        long nummer = ++anfrage;
        lade(laden, uebernehmen, fehler -> ladefehler(nummer, fehler), () -> aktuell(nummer));
    }

    private <T> void lade(Supplier<T> laden, Consumer<T> uebernehmen,
                          Consumer<RuntimeException> beiFehler, BooleanSupplier istAktuell) {
        try {
            hintergrund.execute(() -> {
                try {
                    T ergebnis = laden.get();
                    oberflaeche.execute(() -> {
                        if (istAktuell.getAsBoolean()) {
                            uebernehmen.accept(ergebnis);
                        }
                    });
                } catch (RuntimeException fehler) {
                    oberflaeche.execute(() -> {
                        if (istAktuell.getAsBoolean()) {
                            beiFehler.accept(fehler);
                        }
                    });
                }
            });
        } catch (RuntimeException fehler) {
            if (istAktuell.getAsBoolean()) {
                beiFehler.accept(fehler);
            }
        }
    }

    private boolean aktuell(long nummer) {
        return !geschlossen && nummer == anfrage;
    }

    private void ladefehler(long nummer, RuntimeException fehler) {
        if (aktuell(nummer)) {
            String vorgang = zustand.album() == null && !nichtZugeordnetAktiv ? "Die Alben" : "Die Fotoeinträge";
            anzeigen(new Zustand(zustand.alben(), zustand.auswahl(), zustand.album(),
                    List.of(), List.of(), null, false,
                    vorgang + " konnten nicht geladen werden. " + grund(fehler)));
        }
    }

    static String grund(RuntimeException fehler) {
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
        if (fehler instanceof RegelVerletzung regel
                && regel.art() == RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN) {
            return "Das Foto ist nicht mehr vorhanden. Bitte lade das Album erneut.";
        }
        return "Ein unerwarteter Fehler ist aufgetreten. Bitte wähle „Erneut versuchen“. "
                + "Falls der Fehler bestehen bleibt, FrameVault schließen und neu starten.";
    }

    private void anzeigen(Zustand neu) {
        zustand = neu;
        beiAenderung.accept(neu);
    }

    record FotoZustand(Photo foto, BildAnzeige bild, boolean laedt, String fehler) {
    }

    record Zustand(List<Album> alben, AlbumId auswahl, Album album, List<Photo> fotos,
                   List<BildAnzeige> bilder, FotoZustand foto, boolean laedt, String fehler) {
        Zustand {
            alben = List.copyOf(alben);
            fotos = List.copyOf(fotos);
            bilder = List.copyOf(bilder);
        }

        Zustand mitFoto(FotoZustand neu) {
            return new Zustand(alben, auswahl, album, fotos, bilder, neu, laedt, fehler);
        }
    }
}
