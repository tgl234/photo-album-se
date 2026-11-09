package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Bestand;
import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildgrenzen;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.HinzufuegenFehler;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.RegelVerletzung;

import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

/**
 * Use Cases für Fotos: hinzufügen (UC-05, FA-10, GR-12) sowie Titel und Beschreibung
 * ändern (UC-08/UC-09, FA-09/FA-11, GR-07/GR-10). Datenvertrag §4, Joseph L und M.
 *
 * <p>Jede Datei eines Mehrfachimports ist ein eigener Importversuch in Auswahlreihenfolge:
 * <ol>
 *   <li>{@link BildAnalyse} prüft Lesbarkeit, Format und Größe (GR-05, GR-06).</li>
 *   <li>{@link Bestand#pruefeHinzufuegen} prüft Kapazität und Duplikat gegen den Bestand
 *       einschließlich der in diesem Durchlauf schon übernommenen Dateien (Datenvertrag H).</li>
 *   <li>{@link BildAblage#uebernehmen} legt die Kopie an; das Original bleibt unverändert (GR-11).</li>
 *   <li>Die Übernahme legt die Kopie an und speichert den Bestand. Sie ist ganz oder gar nicht:
 *       Scheitert sie, bleibt kein Teilzustand; frühere Erfolge bleiben bestehen (AK-10.5).</li>
 * </ol>
 *
 * <p>Mit der nächsten Datei geht es nur weiter, wenn die Übernahme abgeschlossen oder
 * nachweislich vollständig zurückgesetzt ist. Ist der Zustand danach unklar, wird der
 * Mehrfachimport gestoppt; alle übrigen Dateien erhalten {@link ImportErgebnis.NichtBearbeitet}.
 *
 * <p><b>Übergangslösung:</b> {@link #uebernehme} arbeitet direkt mit {@link BildAblage} und
 * {@link BestandSpeicher}. Sie wird durch den gemeinsamen Änderungskoordinator mit Journal,
 * Sperre und Recovery ersetzt (D6, Abstimmung Tom/Robin/Lennart vom 09.11.2026). Erst damit
 * sind Prozessabbrüche und konkurrierende Schreibzugriffe abgesichert. Die übrige Logik
 * dieses Dienstes bleibt davon unberührt.
 *
 * <p>Ein Fortschritts-Rückruf ist nicht vorgesehen; die Oberfläche ruft den Import im
 * Hintergrund auf (Datenvertrag, Antwort Niklas).
 */
public class ImportService {

    private final BestandSpeicher speicher;
    private final BildAblage ablage;
    private final BildAnalyse analyse;
    private final Clock uhr;

    public ImportService(BestandSpeicher speicher, BildAblage ablage, BildAnalyse analyse, Clock uhr) {
        this.speicher = Objects.requireNonNull(speicher);
        this.ablage = Objects.requireNonNull(ablage);
        this.analyse = Objects.requireNonNull(analyse);
        this.uhr = Objects.requireNonNull(uhr);
    }

    public ImportService(BestandSpeicher speicher, BildAblage ablage, BildAnalyse analyse) {
        this(speicher, ablage, analyse, Clock.systemUTC());
    }

    // ---------------------------------------------------------------- Import

    /**
     * Importiert die Dateien einzeln in das Album (UC-05, GR-12).
     *
     * @return je Datei genau ein Ergebnis, in der Reihenfolge von {@code dateien}
     * @throws RegelVerletzung mit {@code ALBUM_NICHT_GEFUNDEN}, wenn das Album fehlt; dann wird nichts geprüft
     * @throws SpeicherFehler  wenn der Bestand schon vor der ersten Datei nicht geladen werden kann
     */
    public List<ImportErgebnis> importiere(AlbumId albumId, List<Path> dateien) {
        Objects.requireNonNull(albumId, "Das Album darf nicht fehlen.");
        List<Path> auswahl = List.copyOf(dateien);
        Bestand bestand = speicher.laden();
        if (bestand.album(albumId).isEmpty()) {
            throw albumNichtGefunden();
        }
        List<ImportErgebnis> ergebnisse = new ArrayList<>(auswahl.size());
        boolean gestoppt = false;
        for (Path datei : auswahl) {
            if (gestoppt) {
                ergebnisse.add(new ImportErgebnis.NichtBearbeitet(dateiname(datei)));
                continue;
            }
            Schritt schritt = importiereEine(bestand, albumId, datei);
            ergebnisse.add(schritt.ergebnis());
            bestand = schritt.bestand();
            gestoppt = schritt.stoppen();
        }
        return List.copyOf(ergebnisse);
    }

    private Schritt importiereEine(Bestand bestand, AlbumId albumId, Path datei) {
        BildAnalyse.Geprueft bild;
        switch (analyse.analysiere(datei)) {
            case BildAnalyse.Abgelehnt a -> {
                // Ein volles Album ist unabhängig vom Inhalt ein weiterer zutreffender Grund (AK-02.4).
                Set<ImportGrund> gruende = EnumSet.of(a.grund());
                if (bestand.anzahlFotos(albumId) >= Bildgrenzen.MAX_FOTOS_JE_ALBUM) {
                    gruende.add(ImportGrund.ALBUM_VOLL);
                }
                return Schritt.unveraendert(bestand, abgelehnt(a.dateiname(), gruende));
            }
            case BildAnalyse.Geprueft g -> bild = g;
        }

        Set<HinzufuegenFehler> regelFehler = bestand.pruefeHinzufuegen(albumId, bild.sha256());
        if (!regelFehler.isEmpty()) {
            return Schritt.unveraendert(bestand, abgelehnt(bild.dateiname(), alsImportGruende(regelFehler)));
        }

        PhotoId id = PhotoId.neu();
        Photo foto = new Photo(id, albumId, BildPfad.fuer(id, bild.format()), bild.format(), bild.sha256(),
                bild.groesseBytes(), bild.dateiname(), Optional.empty(), Optional.empty(),
                bestand.naechsteImportPosition(), uhr.instant());
        Bestand neu = bestand.mitFoto(foto);
        return switch (uebernehme(datei, foto, neu)) {
            case UEBERNOMMEN -> new Schritt(new ImportErgebnis.Erfolg(bild.dateiname(), id), neu, false);
            case ZURUECKGESETZT -> new Schritt(speicherfehler(bild.dateiname()), bestand, false);
            case UNKLAR -> new Schritt(speicherfehler(bild.dateiname()), bestand, true);
        };
    }

    /** Ausgang einer Übernahme; entscheidet, ob der Mehrfachimport weiterlaufen darf. */
    private enum Ausgang {
        /** Kopie und Bestand sind gespeichert. */
        UEBERNOMMEN,
        /** Nichts wurde übernommen und nachweislich nichts zurückgelassen. */
        ZURUECKGESETZT,
        /** Unklar, ob übernommen, oder eine Kopie konnte nicht entfernt werden. */
        UNKLAR
    }

    /**
     * Übernimmt genau ein Foto: Kopie anlegen, dann den neuen Bestand speichern.
     * <b>Übergangslösung</b> bis zum Änderungskoordinator (siehe Klassenbeschreibung).
     */
    private Ausgang uebernehme(Path original, Photo foto, Bestand neu) {
        try {
            ablage.uebernehmen(original, foto.id(), foto.format(), foto.sha256());
        } catch (SpeicherFehler e) {
            // Die Ablage räumt eine gescheiterte Kopie selbst auf.
            return Ausgang.ZURUECKGESETZT;
        }
        try {
            speicher.speichern(neu);
            return Ausgang.UEBERNOMMEN;
        } catch (SpeicherFehler e) {
            if (e.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
                // Der gespeicherte Bestand könnte die Kopie schon verwenden: nicht anfassen.
                return Ausgang.UNKLAR;
            }
        }
        try {
            ablage.verwerfen(foto.bildDatei());
            return Ausgang.ZURUECKGESETZT;
        } catch (SpeicherFehler e) {
            // Eine nicht übernommene Kopie bleibt liegen; das ist kein sauberer Ausgangszustand.
            return Ausgang.UNKLAR;
        }
    }

    private static Set<ImportGrund> alsImportGruende(Set<HinzufuegenFehler> fehler) {
        Set<ImportGrund> gruende = EnumSet.noneOf(ImportGrund.class);
        for (HinzufuegenFehler f : fehler) {
            gruende.add(switch (f) {
                case ALBUM_VOLL -> ImportGrund.ALBUM_VOLL;
                case DUPLIKAT_IM_ALBUM -> ImportGrund.DUPLIKAT_IM_ALBUM;
            });
        }
        return gruende;
    }

    private static ImportErgebnis abgelehnt(String dateiname, Set<ImportGrund> gruende) {
        return new ImportErgebnis.Abgelehnt(dateiname, gruende);
    }

    private static ImportErgebnis speicherfehler(String dateiname) {
        return abgelehnt(dateiname, EnumSet.of(ImportGrund.SPEICHERFEHLER));
    }

    private static String dateiname(Path pfad) {
        Path name = pfad.getFileName();
        return name == null ? "" : name.toString();
    }

    /** Zwischenstand nach einer Datei: ihr Ergebnis, der aktuelle Bestand und ob gestoppt wird. */
    private record Schritt(ImportErgebnis ergebnis, Bestand bestand, boolean stoppen) {

        static Schritt unveraendert(Bestand bestand, ImportErgebnis ergebnis) {
            return new Schritt(ergebnis, bestand, false);
        }
    }

    // ---------------------------------------------------------------- Texte

    /**
     * Setzt den Fototitel (GR-10). Leere Eingabe oder nur Leerraum entfernt den Titel.
     *
     * @return das gespeicherte Foto
     * @throws RegelVerletzung mit {@code TITEL_ZU_LANG} oder {@code FOTO_NICHT_GEFUNDEN}; nichts wird gespeichert
     * @throws SpeicherFehler  wenn nicht gespeichert werden konnte; der alte Stand bleibt gültig
     */
    public Photo aendereTitel(PhotoId fotoId, String eingabe) {
        Objects.requireNonNull(eingabe, "Die Eingabe darf nicht fehlen.");
        Optional<FotoTitel> titel = FotoTitel.aus(eingabe);
        return aendere(fotoId, foto -> foto.mitTitel(titel));
    }

    /**
     * Setzt die Fotobeschreibung (GR-07). Leere Eingabe oder nur Leerraum entfernt sie.
     *
     * @return das gespeicherte Foto
     * @throws RegelVerletzung mit {@code BESCHREIBUNG_ZU_LANG} oder {@code FOTO_NICHT_GEFUNDEN}; nichts wird gespeichert
     * @throws SpeicherFehler  wenn nicht gespeichert werden konnte; der alte Stand bleibt gültig
     */
    public Photo aendereBeschreibung(PhotoId fotoId, String eingabe) {
        Objects.requireNonNull(eingabe, "Die Eingabe darf nicht fehlen.");
        Optional<FotoBeschreibung> beschreibung = FotoBeschreibung.aus(eingabe);
        return aendere(fotoId, foto -> foto.mitBeschreibung(beschreibung));
    }

    private Photo aendere(PhotoId fotoId, UnaryOperator<Photo> aenderung) {
        Objects.requireNonNull(fotoId, "Das Foto darf nicht fehlen.");
        Bestand bestand = speicher.laden();
        Photo alt = bestand.foto(fotoId).orElseThrow(ImportService::fotoNichtGefunden);
        Photo neu = aenderung.apply(alt);
        if (neu.equals(alt)) {
            return alt;
        }
        speicher.speichern(bestand.mitGeaendertemFoto(neu));
        return neu;
    }

    private static RegelVerletzung albumNichtGefunden() {
        return new RegelVerletzung(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, "Das Album wurde nicht gefunden.");
    }

    private static RegelVerletzung fotoNichtGefunden() {
        return new RegelVerletzung(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, "Das Foto wurde nicht gefunden.");
    }
}
