package de.dhbw.framevault.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Unveränderliche Momentaufnahme des gesamten Bestands.
 *
 * <p>Alle Änderungen liefern einen neuen Bestand; der alte bleibt unverändert. Der Konstruktor
 * prüft die strukturelle Integrität, damit auch beim Laden keine ungültigen Daten entstehen.
 * Kapazität und Duplikate prüft genau eine Methode, {@link #pruefeHinzufuegen(AlbumId, Sha256)}
 * (Datenvertrag, Joseph G/H).
 */
public record Bestand(List<Album> alben, List<Photo> fotos, long naechsteImportPosition) {

    private static final Comparator<Album> ALBUM_REIHENFOLGE =
            Comparator.comparing(Album::erstelltAm).thenComparing(a -> a.id().toString());

    public Bestand {
        alben = List.copyOf(alben);
        fotos = List.copyOf(fotos);
        pruefeIntegritaet(alben, fotos, naechsteImportPosition);
    }

    public static Bestand leer() {
        return new Bestand(List.of(), List.of(), 1);
    }

    // ---------------------------------------------------------------- Abfragen

    /** Alben nach Erstellzeitpunkt, bei Gleichstand nach ID (D4). */
    public List<Album> albenSortiert() {
        return alben.stream().sorted(ALBUM_REIHENFOLGE).toList();
    }

    public Optional<Album> album(AlbumId id) {
        return alben.stream().filter(a -> a.id().equals(id)).findFirst();
    }

    public Optional<Photo> foto(PhotoId id) {
        return fotos.stream().filter(f -> f.id().equals(id)).findFirst();
    }

    /** Fotos eines Albums nach Importposition (D4). */
    public List<Photo> fotosVon(AlbumId albumId) {
        return fotos.stream()
                .filter(f -> f.albumIds().contains(albumId))
                .sorted(Comparator.comparingLong(Photo::importPosition))
                .toList();
    }

    public int anzahlFotos(AlbumId albumId) {
        return (int) fotos.stream().filter(f -> f.albumIds().contains(albumId)).count();
    }

    /**
     * Sucht ein Album, dessen Name mit {@code name} kollidiert (GR-02).
     *
     * @param ausser dieses Album wird ignoriert (eigener Name beim Umbenennen); darf {@code null} sein
     */
    public Optional<Album> namensKollision(AlbumName name, AlbumId ausser) {
        return alben.stream()
                .filter(a -> !a.id().equals(ausser))
                .filter(a -> a.name().kollidiertMit(name))
                .findFirst();
    }

    /**
     * Liefert alle Gründe, aus denen ein Bild mit diesem Inhalt dem Album nicht hinzugefügt
     * werden darf; leer, wenn es erlaubt ist. Nennt bei vollem Album und Duplikat beide
     * Gründe (AK-02.4).
     */
    public Set<HinzufuegenFehler> pruefeHinzufuegen(AlbumId albumId, Sha256 inhalt) {
        verlangeAlbum(albumId);
        Set<HinzufuegenFehler> fehler = EnumSet.noneOf(HinzufuegenFehler.class);
        List<Photo> imAlbum = fotos.stream().filter(f -> f.albumIds().contains(albumId)).toList();
        if (imAlbum.size() >= Bildgrenzen.MAX_FOTOS_JE_ALBUM) {
            fehler.add(HinzufuegenFehler.ALBUM_VOLL);
        }
        if (imAlbum.stream().anyMatch(f -> f.sha256().equals(inhalt))) {
            fehler.add(HinzufuegenFehler.DUPLIKAT_IM_ALBUM);
        }
        return fehler;
    }

    // ---------------------------------------------------------------- Änderungen

    public Bestand mitAlbum(Album neu) {
        if (album(neu.id()).isPresent()) {
            throw new IllegalArgumentException("Album existiert bereits: " + neu.id());
        }
        verlangeFreienNamen(neu.name(), null);
        List<Album> neueAlben = new ArrayList<>(alben);
        neueAlben.add(neu);
        return new Bestand(neueAlben, fotos, naechsteImportPosition);
    }

    public Bestand mitUmbenanntemAlbum(AlbumId id, AlbumName neuerName) {
        Album alt = verlangeAlbum(id);
        verlangeFreienNamen(neuerName, id);
        List<Album> neueAlben = alben.stream()
                .map(a -> a.id().equals(id) ? alt.mitName(neuerName) : a)
                .toList();
        return new Bestand(neueAlben, fotos, naechsteImportPosition);
    }

    /**
     * Entfernt ein Album mit allen seinen Fotos (UC-04, v1.0: jedes Foto gehört genau einem Album).
     * Die Bildkopien entfernt der Änderungskoordinator; der Bestand kennt nur die Einträge.
     */
    public Bestand ohneAlbum(AlbumId id) {
        verlangeAlbum(id);
        List<Album> neueAlben = alben.stream().filter(a -> !a.id().equals(id)).toList();
        List<Photo> neueFotos = fotos.stream().filter(f -> !f.albumId().equals(id)).toList();
        return new Bestand(neueAlben, neueFotos, naechsteImportPosition);
    }

    /**
     * Entfernt ein Foto aus seinem Album (UC-07, v1.0: GR-15, jedes Foto gehört genau einem Album).
     * Die Bildkopie entfernt der Änderungskoordinator; die Importposition wird nicht wiederverwendet.
     *
     * @throws RegelVerletzung mit {@code FOTO_NICHT_GEFUNDEN}, wenn das Foto nicht existiert
     */
    public Bestand ohneFoto(PhotoId id) {
        if (foto(id).isEmpty()) {
            throw new RegelVerletzung(RegelVerletzung.Art.FOTO_NICHT_GEFUNDEN, "Das Foto wurde nicht gefunden.");
        }
        List<Photo> neueFotos = fotos.stream().filter(f -> !f.id().equals(id)).toList();
        return new Bestand(alben, neueFotos, naechsteImportPosition);
    }

    /**
     * Fügt ein Foto hinzu. Prüft Kapazität und Duplikat mit derselben Regel wie
     * {@link #pruefeHinzufuegen(AlbumId, Sha256)}. Die Importposition muss mindestens
     * {@link #naechsteImportPosition()} sein; danach wird sie fortgeschrieben.
     *
     * @throws HinzufuegenAbgelehnt mit allen Gründen, wenn das Hinzufügen verboten ist
     */
    public Bestand mitFoto(Photo foto) {
        Set<HinzufuegenFehler> fehler = pruefeHinzufuegen(foto.albumId(), foto.sha256());
        if (!fehler.isEmpty()) {
            throw new HinzufuegenAbgelehnt(fehler);
        }
        if (foto(foto.id()).isPresent()) {
            throw new IllegalArgumentException("Foto existiert bereits: " + foto.id());
        }
        if (foto.importPosition() < naechsteImportPosition) {
            throw new IllegalArgumentException("Importposition bereits vergeben: " + foto.importPosition());
        }
        List<Photo> neueFotos = new ArrayList<>(fotos);
        neueFotos.add(foto);
        return new Bestand(alben, neueFotos, foto.importPosition() + 1);
    }

    /** Ersetzt globale Metadaten (Titel, Beschreibung, Tags). Bild und Zuordnungen bleiben. */
    public Bestand mitGeaendertemFoto(Photo geaendert) {
        Photo alt = foto(geaendert.id())
                .orElseThrow(() -> new IllegalArgumentException("Unbekanntes Foto: " + geaendert.id()));
        if (!alt.mitTitel(geaendert.titel()).mitBeschreibung(geaendert.beschreibung())
                .mitTags(geaendert.tags()).equals(geaendert)) {
            throw new IllegalArgumentException("Nur Titel, Beschreibung und Tags dürfen geändert werden.");
        }
        List<Photo> neueFotos = fotos.stream().map(f -> f.id().equals(geaendert.id()) ? geaendert : f).toList();
        return new Bestand(alben, neueFotos, naechsteImportPosition);
    }

    // ---------------------------------------------------------------- intern

    private Album verlangeAlbum(AlbumId id) {
        return album(id).orElseThrow(() -> new RegelVerletzung(RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN,
                "Das Album wurde nicht gefunden."));
    }

    private void verlangeFreienNamen(AlbumName name, AlbumId ausser) {
        if (namensKollision(name, ausser).isPresent()) {
            throw new RegelVerletzung(RegelVerletzung.Art.NAME_VERGEBEN,
                    "Der Albumname „" + name.wert() + "“ ist bereits vergeben.");
        }
    }

    private static void pruefeIntegritaet(List<Album> alben, List<Photo> fotos, long naechste) {
        Set<AlbumId> albumIds = pruefeAlbumIntegritaet(alben);
        long hoechste = pruefeFotoIntegritaet(fotos, albumIds);
        if (naechste <= hoechste || naechste < 1) {
            throw ungueltig("Nächste Importposition " + naechste + " ist nicht größer als " + hoechste);
        }
    }

    private static Set<AlbumId> pruefeAlbumIntegritaet(List<Album> alben) {
        Set<AlbumId> albumIds = new HashSet<>();
        Set<String> namen = new HashSet<>();
        for (Album a : alben) {
            if (!albumIds.add(a.id())) {
                throw ungueltig("Album-ID doppelt: " + a.id());
            }
            if (!namen.add(a.name().vergleichsSchluessel())) {
                throw ungueltig("Albumname doppelt: " + a.name().wert());
            }
        }
        return albumIds;
    }

    private static long pruefeFotoIntegritaet(List<Photo> fotos, Set<AlbumId> albumIds) {
        Set<PhotoId> fotoIds = new HashSet<>();
        Set<Long> positionen = new HashSet<>();
        Map<AlbumId, Set<Sha256>> inhalteJeAlbum = new HashMap<>();
        long hoechste = 0;
        for (Photo f : fotos) {
            if (!fotoIds.add(f.id())) {
                throw ungueltig("Foto-ID doppelt: " + f.id());
            }
            for (AlbumId zuordnung : f.albumIds()) {
                if (!albumIds.contains(zuordnung)) {
                    throw ungueltig("Foto " + f.id() + " verweist auf unbekanntes Album " + zuordnung);
                }
            }
            if (!positionen.add(f.importPosition())) {
                throw ungueltig("Importposition doppelt: " + f.importPosition());
            }
            for (AlbumId zuordnung : f.albumIds()) {
                Set<Sha256> inhalte = inhalteJeAlbum.computeIfAbsent(zuordnung, k -> new HashSet<>());
                if (!inhalte.add(f.sha256())) {
                    throw ungueltig("Inhaltsduplikat im Album " + zuordnung);
                }
                if (inhalte.size() > Bildgrenzen.MAX_FOTOS_JE_ALBUM) {
                    throw ungueltig("Album " + zuordnung + " hat mehr als " + Bildgrenzen.MAX_FOTOS_JE_ALBUM + " Fotos");
                }
            }
            hoechste = Math.max(hoechste, f.importPosition());
        }
        return hoechste;
    }

    private static RegelVerletzung ungueltig(String grund) {
        return new RegelVerletzung(RegelVerletzung.Art.BESTAND_UNGUELTIG, "Ungültiger Bestand: " + grund);
    }
}
