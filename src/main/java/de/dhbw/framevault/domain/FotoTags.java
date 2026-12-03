package de.dhbw.framevault.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Die Tags eines Fotos (CR-1.3, GR-14): höchstens fünf, ohne Unterscheidung von Groß- und
 * Kleinschreibung eindeutig, in Zuweisungsreihenfolge. Unveränderlich; jede Änderung liefert
 * einen neuen Wert, eine Ablehnung lässt den bisherigen unverändert (AK-CR-1.3b).
 */
public final class FotoTags {

    public static final int MAX_ANZAHL = 5;

    private static final FotoTags LEER = new FotoTags(List.of());

    private final List<Tag> tags;

    private FotoTags(List<Tag> tags) {
        this.tags = List.copyOf(tags);
    }

    public static FotoTags leer() {
        return LEER;
    }

    /**
     * Baut einen Tagbestand, etwa beim Laden. Verletzt die Liste GR-14, wird sie abgelehnt
     * statt stillschweigend gekürzt.
     */
    public static FotoTags von(List<Tag> tags) {
        Objects.requireNonNull(tags, "Die Tagliste darf nicht fehlen.");
        FotoTags ergebnis = LEER;
        for (Tag tag : tags) {
            ergebnis = ergebnis.mit(tag);
        }
        return ergebnis;
    }

    /** Weist einen weiteren Tag zu. */
    public FotoTags mit(Tag neu) {
        Objects.requireNonNull(neu, "Der Tag darf nicht fehlen.");
        if (enthaelt(neu)) {
            throw new RegelVerletzung(RegelVerletzung.Art.TAG_VERGEBEN,
                    "Das Foto hat den Tag „" + neu.wert() + "“ bereits.");
        }
        if (tags.size() >= MAX_ANZAHL) {
            throw new RegelVerletzung(RegelVerletzung.Art.ZU_VIELE_TAGS,
                    "Ein Foto kann höchstens " + MAX_ANZAHL + " Tags haben.");
        }
        List<Tag> neueListe = new ArrayList<>(tags);
        neueListe.add(neu);
        return new FotoTags(neueListe);
    }

    /** Entfernt den Tag unabhängig von seiner Schreibweise. */
    public FotoTags ohne(Tag weg) {
        Objects.requireNonNull(weg, "Der Tag darf nicht fehlen.");
        List<Tag> neueListe = new ArrayList<>(tags);
        if (!neueListe.removeIf(tag -> tag.gleichBedeutend(weg))) {
            throw new RegelVerletzung(RegelVerletzung.Art.TAG_NICHT_GEFUNDEN,
                    "Das Foto hat den Tag „" + weg.wert() + "“ nicht.");
        }
        return new FotoTags(neueListe);
    }

    public boolean enthaelt(Tag gesucht) {
        return tags.stream().anyMatch(tag -> tag.gleichBedeutend(gesucht));
    }

    /** Unveränderliche Liste in Zuweisungsreihenfolge. */
    public List<Tag> alle() {
        return tags;
    }

    public int anzahl() {
        return tags.size();
    }

    public boolean istLeer() {
        return tags.isEmpty();
    }

    @Override
    public boolean equals(Object anderes) {
        return anderes instanceof FotoTags andere && tags.equals(andere.tags);
    }

    @Override
    public int hashCode() {
        return tags.hashCode();
    }

    @Override
    public String toString() {
        return tags.toString();
    }
}
