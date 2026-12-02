package de.dhbw.framevault.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Tagfilter einer Albumansicht (CR-1.4, A-10). Reiner Anzeigezustand: Filtern und Aufheben
 * ändern weder Fotos noch Tags (AK-CR-1.4, AK-CR-1.4b).
 *
 * <p>Ein Foto passt, wenn es den Tag ohne Unterscheidung von Groß- und Kleinschreibung trägt;
 * „paris“ findet also auch „Paris“. Die Reihenfolge der Fotos bleibt erhalten. Die Trefferzahl
 * ist die Größe der gelieferten Liste.
 */
public final class TagFilter {

    private static final TagFilter KEINER = new TagFilter(Optional.empty());

    private final Optional<Tag> aktiv;

    private TagFilter(Optional<Tag> aktiv) {
        this.aktiv = aktiv;
    }

    /** Kein Filter: alle Fotos werden angezeigt. */
    public static TagFilter keiner() {
        return KEINER;
    }

    public static TagFilter nach(Tag tag) {
        return new TagFilter(Optional.of(Objects.requireNonNull(tag, "Der Tag darf nicht fehlen.")));
    }

    /** Das „ד am aktiven Filter: hebt nur die Filterung auf (A-10). */
    public TagFilter aufheben() {
        return KEINER;
    }

    public Optional<Tag> aktiverTag() {
        return aktiv;
    }

    public boolean istAktiv() {
        return aktiv.isPresent();
    }

    public boolean passt(FotoTags tags) {
        Objects.requireNonNull(tags, "Die Tags dürfen nicht fehlen.");
        return aktiv.map(tags::enthaelt).orElse(true);
    }

    /**
     * Liefert die passenden Fotos in unveränderter Reihenfolge als unveränderliche Liste.
     *
     * @param tagsVon liefert die Tags eines Fotos, zum Beispiel {@code Photo::tags}
     */
    public <T> List<T> anwenden(List<T> fotos, Function<? super T, FotoTags> tagsVon) {
        Objects.requireNonNull(fotos, "Die Fotoliste darf nicht fehlen.");
        Objects.requireNonNull(tagsVon, "Der Tagzugriff darf nicht fehlen.");
        if (!istAktiv()) {
            return List.copyOf(fotos);
        }
        return fotos.stream().filter(foto -> passt(tagsVon.apply(foto))).toList();
    }

    @Override
    public boolean equals(Object anderes) {
        return anderes instanceof TagFilter anderer && aktiv.equals(anderer.aktiv);
    }

    @Override
    public int hashCode() {
        return aktiv.hashCode();
    }

    @Override
    public String toString() {
        return aktiv.map(tag -> "TagFilter[" + tag + "]").orElse("TagFilter[keiner]");
    }
}
