package de.dhbw.framevault.domain;

import java.util.Objects;

/**
 * Fachliche Ablehnung einer Eingabe oder Änderung (NFA-01).
 *
 * <p>Die Meldung ist für Nutzer:innen formuliert und hat höchstens 50 Wörter.
 * Die {@link Art} erlaubt der Oberfläche, eigene Texte zu wählen.
 */
public class RegelVerletzung extends IllegalArgumentException {

    /** Art der Regelverletzung. */
    public enum Art {
        NAME_LEER,
        NAME_ZU_LANG,
        NAME_VERGEBEN,
        ALBUM_NICHT_GEFUNDEN,
        FOTO_NICHT_GEFUNDEN,
        /** Endgültiges Löschen ist nur ohne Albumzuordnung erlaubt (CR-1.2, AK-CR-1.2d). */
        FOTO_NOCH_ZUGEORDNET,
        TITEL_ZU_LANG,
        BESCHREIBUNG_ZU_LANG,
        HINZUFUEGEN_ABGELEHNT,
        BESTAND_UNGUELTIG,
        TAG_LEER,
        TAG_ZU_LANG,
        TAG_VERGEBEN,
        ZU_VIELE_TAGS,
        TAG_NICHT_GEFUNDEN
    }

    private static final long serialVersionUID = 1L;

    private final Art art;

    public RegelVerletzung(Art art, String meldung) {
        super(meldung);
        this.art = Objects.requireNonNull(art);
    }

    public Art art() {
        return art;
    }
}
