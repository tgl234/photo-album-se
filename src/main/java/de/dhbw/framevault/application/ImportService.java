package de.dhbw.framevault.application;

import de.dhbw.framevault.application.ImportBericht.Abbruch;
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
import de.dhbw.framevault.domain.Tag;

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
 * Use Cases für Fotos: hinzufügen (UC-05, FA-10, GR-12), Titel und Beschreibung
 * ändern (UC-08/UC-09, FA-09/FA-11, GR-07/GR-10), ab v1.1 (CR-1) einem weiteren Album zuordnen
 * (UC-13, GR-17), aus einem Album entfernen (UC-07, GR-16) und endgültig löschen (UC-12, CR-1.2).
 * Datenvertrag §4, Joseph L und M.
 *
 * <p>Jede Datei eines Mehrfachimports ist ein eigener Importversuch in Auswahlreihenfolge:
 * <ol>
 *   <li>{@link BildAnalyse} prüft Lesbarkeit, Format und Größe (GR-05, GR-06). Das liest nur
 *       das Original und läuft deshalb vor dem Koordinator.</li>
 *   <li>Je Datei genau ein {@link Aenderungskoordinator#ausfuehren}. Der Planer prüft unter der
 *       Sperre mit {@link Bestand#pruefeHinzufuegen} Kapazität und Duplikat gegen den aktuellen
 *       Bestand (Datenvertrag H). Ist der Inhalt bereits verwaltet, plant er nur eine weitere
 *       Zuordnung ohne Kopie (AK-CR-1.1, Auswahl nach {@link Bestand#fotoMitInhalt}); sonst eine
 *       {@link NeueKopie}. Das Original bleibt unverändert (GR-11).</li>
 *   <li>Der Koordinator übernimmt Kopie und Bestand ganz oder gar nicht (D6, AK-10.5);
 *       frühere Erfolge bleiben bestehen.</li>
 * </ol>
 *
 * <p>Zuordnung der Koordinator-Ergebnisse (Abstimmung Joseph/Lennart/Tom vom 10.11.2026):
 * <ul>
 *   <li>{@code Abgeschlossen} → {@link ImportErgebnis.Erfolg}, nächste Datei</li>
 *   <li>{@code NichtUebernommen} (Kopie oder Speichern) → {@code Abgelehnt(SPEICHERFEHLER)}, nächste Datei</li>
 *   <li>Ablehnung des Planers (Duplikat, Album voll) → {@code Abgelehnt} mit allen Gründen, nächste Datei</li>
 *   <li>{@code BereinigungAusstehend} → {@code Erfolg}, Abbruch {@code BEREINIGUNG_AUSSTEHEND}</li>
 *   <li>{@code WiederherstellungErforderlich} → {@link ImportErgebnis.Ungeklaert}, Abbruch
 *       {@code WIEDERHERSTELLUNG_ERFORDERLICH}</li>
 *   <li>{@code NichtUebernommen(GESPERRT)} → {@code NichtBearbeitet}, Abbruch {@code GESPERRT}</li>
 *   <li>{@link SpeicherFehler} beim Laden im Koordinator → {@code NichtBearbeitet}, Abbruch
 *       {@code BESTAND_NICHT_LESBAR}; das ist kein unklarer Commit, es wurde nichts verändert.
 *       Bei {@code UNKLARER_ZUSTAND} sperrt der Koordinator bis zum Neustart; dann Abbruch
 *       {@code WIEDERHERSTELLUNG_ERFORDERLICH}, damit die Oberfläche sperrt und den Neustart
 *       nennt (Review #60).</li>
 * </ul>
 * Nach einem Abbruch erhalten alle übrigen Dateien {@link ImportErgebnis.NichtBearbeitet};
 * bisherige Ergebnisse bleiben im {@link ImportBericht}.
 *
 * <p>Ein Fortschritts-Rückruf ist nicht vorgesehen; die Oberfläche ruft den Import im
 * Hintergrund auf (Datenvertrag, Antwort Niklas).
 */
public class ImportService {

    private final BestandSpeicher speicher;
    private final Aenderungskoordinator koordinator;
    private final BildAnalyse analyse;
    private final KopienPruefung kopien;
    private final Clock uhr;

    /**
     * @param speicher    nur zum Lesen; geschrieben wird ausschließlich über den Koordinator
     * @param koordinator einziger Schreibweg für den Bestand (D6)
     */
    /**
     * @param kopien prüft vor der Wiederverwendung bereits verwalteter Inhalte die vorhandene
     *               Kopie (AK-CR-1.1); im Produktivbetrieb die Dateiablage
     */
    public ImportService(BestandSpeicher speicher, Aenderungskoordinator koordinator, BildAnalyse analyse,
                         KopienPruefung kopien, Clock uhr) {
        this.speicher = Objects.requireNonNull(speicher);
        this.koordinator = Objects.requireNonNull(koordinator);
        this.analyse = Objects.requireNonNull(analyse);
        this.kopien = Objects.requireNonNull(kopien);
        this.uhr = Objects.requireNonNull(uhr);
    }

    public ImportService(BestandSpeicher speicher, Aenderungskoordinator koordinator, BildAnalyse analyse,
                         KopienPruefung kopien) {
        this(speicher, koordinator, analyse, kopien, Clock.systemUTC());
    }

    /** Ohne Dateisystem (Tests mit Fakes): verwaltete Kopien gelten als intakt. */
    public ImportService(BestandSpeicher speicher, Aenderungskoordinator koordinator, BildAnalyse analyse,
                         Clock uhr) {
        this(speicher, koordinator, analyse, KopienPruefung.OHNE_DATEISYSTEM, uhr);
    }

    /** Ohne Dateisystem (Tests mit Fakes): verwaltete Kopien gelten als intakt. */
    public ImportService(BestandSpeicher speicher, Aenderungskoordinator koordinator, BildAnalyse analyse) {
        this(speicher, koordinator, analyse, KopienPruefung.OHNE_DATEISYSTEM, Clock.systemUTC());
    }

    // ---------------------------------------------------------------- Import

    /**
     * Importiert die Dateien einzeln in das Album (UC-05, GR-12).
     *
     * @return je Datei genau ein Ergebnis in der Reihenfolge von {@code dateien}, dazu der Abbruchgrund
     * @throws RegelVerletzung mit {@code ALBUM_NICHT_GEFUNDEN}, wenn das Album fehlt; dann wird nichts geprüft
     * @throws SpeicherFehler  wenn der Bestand schon vor der ersten Datei nicht geladen werden kann;
     *                         danach gibt es keine Ausnahme mehr, sondern einen Abbruchgrund
     */
    public ImportBericht importiere(AlbumId albumId, List<Path> dateien) {
        Objects.requireNonNull(albumId, "Das Album darf nicht fehlen.");
        List<Path> auswahl = List.copyOf(dateien);
        Bestand bekannt;
        try {
            bekannt = speicher.laden();
        } catch (SpeicherFehler fehler) {
            if (fehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
                koordinator.unklarenZustandMelden();
            }
            throw fehler;
        }
        if (bekannt.album(albumId).isEmpty()) {
            throw albumNichtGefunden();
        }
        List<ImportErgebnis> ergebnisse = new ArrayList<>(auswahl.size());
        Optional<Abbruch> abbruch = Optional.empty();
        for (Path datei : auswahl) {
            if (abbruch.isPresent()) {
                ergebnisse.add(new ImportErgebnis.NichtBearbeitet(dateiname(datei)));
                continue;
            }
            Schritt schritt = importiereEine(bekannt, albumId, datei);
            ergebnisse.add(schritt.ergebnis());
            bekannt = schritt.bekannt();
            abbruch = schritt.abbruch();
        }
        return new ImportBericht(ergebnisse, abbruch);
    }

    /**
     * @param bekannt zuletzt bekannter Bestand; nur für den Zusatzgrund {@code ALBUM_VOLL} bei
     *                abgelehnter Analyse. Geprüft wird immer gegen den Bestand des Koordinators.
     */
    private Schritt importiereEine(Bestand bekannt, AlbumId albumId, Path datei) {
        BildAnalyse.Geprueft bild;
        switch (analyse.analysiere(datei)) {
            case BildAnalyse.Abgelehnt a -> {
                // Ein volles Album ist unabhängig vom Inhalt ein weiterer zutreffender Grund (AK-02.4).
                Set<ImportGrund> gruende = EnumSet.of(a.grund());
                if (bekannt.anzahlFotos(albumId) >= Bildgrenzen.MAX_FOTOS_JE_ALBUM) {
                    gruende.add(ImportGrund.ALBUM_VOLL);
                }
                return Schritt.weiter(abgelehnt(a.dateiname(), gruende), bekannt);
            }
            case BildAnalyse.Geprueft g -> bild = g;
        }
        String name = bild.dateiname();

        AenderungsErgebnis<Uebernahme> ergebnis;
        try {
            ergebnis = koordinator.ausfuehren(aktuell -> planeFoto(aktuell, albumId, datei, bild));
        } catch (Ablehnung a) {
            return Schritt.weiter(abgelehnt(name, a.gruende), a.aktuell);
        } catch (RegelVerletzung e) {
            if (e.art() != RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN) {
                throw e;
            }
            // Das Album wurde während des Imports entfernt; nichts wurde verändert.
            return Schritt.abbruch(new ImportErgebnis.NichtBearbeitet(name), bekannt, Abbruch.ALBUM_NICHT_GEFUNDEN);
        } catch (SpeicherFehler e) {
            // Laden vor dem Planen gescheitert; nichts verändert. Stoppen statt denselben Fehler je Datei.
            // Ein unklarer Zustand sperrt den Koordinator bis zum Neustart; das muss der Bericht melden.
            Abbruch grund = e.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND
                    ? Abbruch.WIEDERHERSTELLUNG_ERFORDERLICH : Abbruch.BESTAND_NICHT_LESBAR;
            return Schritt.abbruch(new ImportErgebnis.NichtBearbeitet(name), bekannt, grund);
        }

        return switch (ergebnis) {
            case AenderungsErgebnis.Abgeschlossen<Uebernahme> a ->
                    Schritt.weiter(a.wert().alsErfolg(name), a.wert().neu());
            case AenderungsErgebnis.BereinigungAusstehend<Uebernahme> b ->
                    Schritt.abbruch(b.wert().alsErfolg(name), b.wert().neu(), Abbruch.BEREINIGUNG_AUSSTEHEND);
            case AenderungsErgebnis.NichtUebernommen<Uebernahme> n -> n.grund() == AenderungsErgebnis.Grund.GESPERRT
                    ? Schritt.abbruch(new ImportErgebnis.NichtBearbeitet(name), bekannt, Abbruch.GESPERRT)
                    : Schritt.weiter(abgelehnt(name, EnumSet.of(ImportGrund.SPEICHERFEHLER)), bekannt);
            case AenderungsErgebnis.WiederherstellungErforderlich<Uebernahme> w ->
                    Schritt.abbruch(new ImportErgebnis.Ungeklaert(name), bekannt, Abbruch.WIEDERHERSTELLUNG_ERFORDERLICH);
        };
    }

    /** Läuft im Koordinator unter der Sperre; rechnet nur, fasst keine Dateien an. */
    private Plan<Uebernahme> planeFoto(Bestand aktuell, AlbumId albumId, Path datei, BildAnalyse.Geprueft bild) {
        if (aktuell.album(albumId).isEmpty()) {
            throw albumNichtGefunden();
        }
        // Zuerst das Zielalbum prüfen (Review #68): voll, oder irgendein Eintrag mit diesem Inhalt
        // ist dort schon zugeordnet. Erst danach wird zugeordnet oder kopiert.
        Set<HinzufuegenFehler> regelFehler = aktuell.pruefeHinzufuegen(albumId, bild.sha256());
        if (!regelFehler.isEmpty()) {
            throw new Ablehnung(alsImportGruende(regelFehler), aktuell);
        }
        Optional<Photo> verwaltet = aktuell.fotoMitInhalt(bild.sha256());
        if (verwaltet.isPresent()) {
            // Ab v1.1 nur eine weitere Zuordnung, keine zweite Kopie (CR-1.1, AK-CR-1.1) – aber nur,
            // wenn die vorhandene Kopie wirklich dieses Bild enthält (Review #72). Sonst ablehnen,
            // Zielalbum und Bestand bleiben unverändert.
            Photo gefunden = verwaltet.get();
            if (!kopien.intakt(gefunden.bildDatei(), gefunden.sha256())) {
                throw new Ablehnung(Set.of(ImportGrund.VERWALTETE_KOPIE_UNBRAUCHBAR), aktuell);
            }
            PhotoId vorhanden = gefunden.id();
            Bestand neu = aktuell.mitZuordnung(vorhanden, albumId);
            return Plan.nurBestand(neu, new Uebernahme(vorhanden, neu, false));
        }
        PhotoId id = PhotoId.neu();
        Photo foto = new Photo(id, albumId, BildPfad.fuer(id, bild.format()), bild.format(), bild.sha256(),
                bild.groesseBytes(), bild.dateiname(), Optional.empty(), Optional.empty(),
                aktuell.naechsteImportPosition(), uhr.instant());
        Bestand neu = aktuell.mitFoto(foto);
        return Plan.mitNeuerKopie(neu, new NeueKopie(datei, id, bild.format(), bild.sha256()),
                new Uebernahme(id, neu, true));
    }

    /** Wert eines übernommenen Imports: Foto-ID, Bestand danach und ob eine Kopie entstand. */
    private record Uebernahme(PhotoId id, Bestand neu, boolean neueKopie) {

        ImportErgebnis.Erfolg alsErfolg(String dateiname) {
            return new ImportErgebnis.Erfolg(dateiname, id, neueKopie);
        }
    }

    /**
     * Fachliche Ablehnung durch den Planer mit allen zutreffenden Gründen (AK-02.4). Verlässt
     * diese Klasse nie; der Koordinator gibt sie unverändert weiter und ändert nichts.
     */
    private static final class Ablehnung extends RegelVerletzung {

        private static final long serialVersionUID = 1L;

        private final transient Set<ImportGrund> gruende;
        private final transient Bestand aktuell;

        Ablehnung(Set<ImportGrund> gruende, Bestand aktuell) {
            super(Art.HINZUFUEGEN_ABGELEHNT, "Das Foto kann nicht hinzugefügt werden.");
            this.gruende = gruende;
            this.aktuell = aktuell;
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

    private static String dateiname(Path pfad) {
        Path name = pfad.getFileName();
        return name == null ? "" : name.toString();
    }

    /** Zwischenstand nach einer Datei: ihr Ergebnis, der zuletzt bekannte Bestand und ein etwaiger Abbruch. */
    private record Schritt(ImportErgebnis ergebnis, Bestand bekannt, Optional<Abbruch> abbruch) {

        static Schritt weiter(ImportErgebnis ergebnis, Bestand bekannt) {
            return new Schritt(ergebnis, bekannt, Optional.empty());
        }

        static Schritt abbruch(ImportErgebnis ergebnis, Bestand bekannt, Abbruch grund) {
            return new Schritt(ergebnis, bekannt, Optional.of(grund));
        }
    }

    // ---------------------------------------------------------------- Texte

    /**
     * Setzt den Fototitel (GR-10). Leere Eingabe oder nur Leerraum entfernt den Titel.
     *
     * @return Ergebnis des Koordinators; bei Übernahme mit dem gespeicherten Foto
     * @throws RegelVerletzung mit {@code TITEL_ZU_LANG} oder {@code FOTO_NICHT_GEFUNDEN}; nichts wird gespeichert
     * @throws SpeicherFehler  wenn der Bestand nicht geladen werden kann; nichts wird gespeichert
     */
    public AenderungsErgebnis<Photo> aendereTitel(PhotoId fotoId, String eingabe) {
        Objects.requireNonNull(eingabe, "Die Eingabe darf nicht fehlen.");
        Optional<FotoTitel> titel = FotoTitel.aus(eingabe);
        return aendere(fotoId, foto -> foto.mitTitel(titel));
    }

    /**
     * Setzt die Fotobeschreibung (GR-07). Leere Eingabe oder nur Leerraum entfernt sie.
     *
     * @return Ergebnis des Koordinators; bei Übernahme mit dem gespeicherten Foto
     * @throws RegelVerletzung mit {@code BESCHREIBUNG_ZU_LANG} oder {@code FOTO_NICHT_GEFUNDEN}; nichts wird gespeichert
     * @throws SpeicherFehler  wenn der Bestand nicht geladen werden kann; nichts wird gespeichert
     */
    public AenderungsErgebnis<Photo> aendereBeschreibung(PhotoId fotoId, String eingabe) {
        Objects.requireNonNull(eingabe, "Die Eingabe darf nicht fehlen.");
        Optional<FotoBeschreibung> beschreibung = FotoBeschreibung.aus(eingabe);
        return aendere(fotoId, foto -> foto.mitBeschreibung(beschreibung));
    }

    /**
     * Weist dem Foto einen Tag zu (UC-10, CR-1.3, GR-14). Tags gehören zum Foto und gelten in
     * allen zugeordneten Alben (AK-CR-1.3a).
     *
     * @return Ergebnis des Koordinators; bei Übernahme mit dem gespeicherten Foto
     * @throws RegelVerletzung mit {@code TAG_LEER}, {@code TAG_ZU_LANG}, {@code TAG_VERGEBEN},
     *                         {@code ZU_VIELE_TAGS} oder {@code FOTO_NICHT_GEFUNDEN}; nichts wird gespeichert
     * @throws SpeicherFehler  wenn der Bestand nicht geladen werden kann; nichts wird gespeichert
     */
    public AenderungsErgebnis<Photo> tagHinzufuegen(PhotoId fotoId, String eingabe) {
        Objects.requireNonNull(eingabe, "Die Eingabe darf nicht fehlen.");
        Tag tag = new Tag(eingabe);
        return aendere(fotoId, foto -> foto.mitFotoTags(foto.fotoTags().mit(tag)));
    }

    /**
     * Entfernt einen Tag vom Foto, unabhängig von der Schreibweise (UC-10, CR-1.3).
     *
     * @return Ergebnis des Koordinators; bei Übernahme mit dem gespeicherten Foto
     * @throws RegelVerletzung mit {@code TAG_NICHT_GEFUNDEN}, {@code TAG_LEER}, {@code TAG_ZU_LANG}
     *                         oder {@code FOTO_NICHT_GEFUNDEN}; nichts wird gespeichert
     * @throws SpeicherFehler  wenn der Bestand nicht geladen werden kann; nichts wird gespeichert
     */
    public AenderungsErgebnis<Photo> tagEntfernen(PhotoId fotoId, String eingabe) {
        Objects.requireNonNull(eingabe, "Die Eingabe darf nicht fehlen.");
        Tag tag = new Tag(eingabe);
        return aendere(fotoId, foto -> foto.mitFotoTags(foto.fotoTags().ohne(tag)));
    }

    /**
     * Textänderungen laufen wie jede Bestandsänderung über den Koordinator
     * ({@link Plan#nurBestand}), damit keine Sperre umgangen wird (D6, §5). Auch ein
     * unveränderter Text wird erst im Planer unter der Sperre erkannt; bei offenem Journal
     * meldet der Koordinator deshalb auch dann {@code GESPERRT} (Review Lennart, PR #30).
     * Der Plan enthält dann den unveränderten Bestand; ob er geschrieben wird, entscheidet
     * der Koordinator.
     */
    private AenderungsErgebnis<Photo> aendere(PhotoId fotoId, UnaryOperator<Photo> aenderung) {
        Objects.requireNonNull(fotoId, "Das Foto darf nicht fehlen.");
        return koordinator.ausfuehren(aktuell -> {
            Photo alt = aktuell.foto(fotoId).orElseThrow(ImportService::fotoNichtGefunden);
            Photo neu = aenderung.apply(alt);
            if (neu.equals(alt)) {
                return Plan.nurBestand(aktuell, alt);
            }
            return Plan.nurBestand(aktuell.mitGeaendertemFoto(neu), neu);
        });
    }

    // ---------------------------------------------------------------- Zuordnen, Entfernen, Löschen

    /**
     * Ordnet ein bereits verwaltetes Foto einem weiteren Album zu (UC-13, CR-1.1, GR-17,
     * AK-CR-1.5). Arbeitet nur mit der Foto-ID; Originaldatei und Dateidialog werden nicht
     * gebraucht, es entsteht keine Kopie ({@link Plan#nurBestand}).
     *
     * @return Ergebnis des Koordinators; der Wert ist das Foto mit der neuen Zuordnung
     * @throws HinzufuegenAbgelehnt Zielalbum voll oder Inhalt dort schon zugeordnet (AK-CR-1.6);
     *                              nichts wird verändert
     * @throws RegelVerletzung      {@code ALBUM_NICHT_GEFUNDEN} oder {@code FOTO_NICHT_GEFUNDEN}
     * @throws SpeicherFehler       wenn der Bestand nicht geladen werden kann
     */
    public AenderungsErgebnis<Photo> zuAlbumHinzufuegen(PhotoId fotoId, AlbumId albumId) {
        Objects.requireNonNull(fotoId, "Das Foto darf nicht fehlen.");
        Objects.requireNonNull(albumId, "Das Album darf nicht fehlen.");
        return koordinator.ausfuehren(aktuell -> {
            Bestand neu = aktuell.mitZuordnung(fotoId, albumId);
            return Plan.nurBestand(neu, neu.foto(fotoId).orElseThrow());
        });
    }

    /**
     * Entfernt ein Foto aus einem Album (UC-07, FA-08, ab v1.1: GR-16, AK-08.1). Nur die Zuordnung
     * wird gelöscht; Bildkopie, Texte, Tags und übrige Zuordnungen bleiben. Ohne weitere Zuordnung
     * erscheint das Foto unter „Nicht zugeordnete Fotos“. Reiner Bestandsvorgang ohne
     * Dateioperation ({@link Plan#nurBestand}).
     *
     * <p>Album und Zuordnung werden unter der Sperre gegen den aktuellen Bestand geprüft, damit
     * eine veraltete Anzeige keine fremde Zuordnung entfernt. Bei
     * {@link AenderungsErgebnis#sperrtWeitereAenderungen()} setzt die Oberfläche die Schreibsperre.
     *
     * @return Ergebnis des Koordinators; der Wert ist das Foto nach dem Entfernen
     * @throws RegelVerletzung mit {@code ALBUM_NICHT_GEFUNDEN} oder {@code FOTO_NICHT_GEFUNDEN}
     *                         (auch für ein Foto, das diesem Album nicht zugeordnet ist)
     * @throws SpeicherFehler  wenn der Bestand nicht geladen werden kann; nichts wird verändert
     */
    public AenderungsErgebnis<Photo> entferne(AlbumId albumId, PhotoId fotoId) {
        Objects.requireNonNull(albumId, "Das Album darf nicht fehlen.");
        Objects.requireNonNull(fotoId, "Das Foto darf nicht fehlen.");
        return koordinator.ausfuehren(aktuell -> {
            Bestand neu = aktuell.ohneZuordnung(fotoId, albumId);
            return Plan.nurBestand(neu, neu.foto(fotoId).orElseThrow());
        });
    }

    /**
     * Löscht ein nicht zugeordnetes Foto endgültig (UC-12, CR-1.2, AK-CR-1.2a–d): Eintrag,
     * Metadaten und FrameVault-Kopie als ein Vorgang über den Koordinator ({@link Plan#mitEntfernen});
     * das Original bleibt (GR-11). Die Bestätigung holt die Oberfläche vorher ein.
     *
     * <p>Ergebnisse wie bisher beim Entfernen in v1.0: {@code Abgeschlossen}; {@code NichtUebernommen}
     * bei Fehler vor dem Commitpunkt (Foto und Kopie bleiben, AK-CR-1.2c); {@code BereinigungAusstehend};
     * {@code WiederherstellungErforderlich}.
     *
     * @return Ergebnis des Koordinators; der Wert ist das gelöschte Foto
     * @throws RegelVerletzung {@code FOTO_NOCH_ZUGEORDNET} (AK-CR-1.2d) oder {@code FOTO_NICHT_GEFUNDEN};
     *                         nichts wird verändert
     * @throws SpeicherFehler  wenn der Bestand nicht geladen werden kann; nichts wird verändert
     */
    public AenderungsErgebnis<Photo> loescheEndgueltig(PhotoId fotoId) {
        Objects.requireNonNull(fotoId, "Das Foto darf nicht fehlen.");
        return koordinator.ausfuehren(aktuell -> {
            Photo foto = aktuell.foto(fotoId).orElseThrow(ImportService::fotoNichtGefunden);
            return Plan.mitEntfernen(aktuell.ohneFoto(fotoId), List.of(foto.bildDatei()), foto);
        });
    }

    private static RegelVerletzung albumNichtGefunden() {
        return new RegelVerletzung(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN, "Das Album wurde nicht gefunden.");
    }

    private static RegelVerletzung fotoNichtGefunden() {
        return new RegelVerletzung(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, "Das Foto wurde nicht gefunden.");
    }
}
