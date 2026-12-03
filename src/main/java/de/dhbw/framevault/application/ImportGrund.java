package de.dhbw.framevault.application;

/**
 * Gründe, aus denen eine Datei beim Import abgelehnt wird (Datenvertrag §4, Joseph L).
 *
 * <p>Die Oberfläche formuliert daraus die Meldungen (NFA-01); technische Ausnahmetexte
 * werden nicht angezeigt. Eine Datei kann mehrere Gründe zugleich haben, etwa
 * {@link #DUPLIKAT_IM_ALBUM} und {@link #ALBUM_VOLL} (AK-02.4).
 */
public enum ImportGrund {

    /** Datei fehlt, ist keine reguläre Datei oder kann nicht gelesen werden. */
    NICHT_LESBAR,

    /** Inhalt ist leer, beschädigt oder kein verarbeitbares Bild (GR-05). */
    KEIN_BILD,

    /** Inhalt ist ein Bild, aber weder JPEG noch PNG (GR-05, UD-04). */
    FORMAT_UNZULAESSIG,

    /** Datei ist größer als 20.971.520 Byte (GR-06, UD-05). */
    ZU_GROSS,

    /** Derselbe Inhalt liegt bereits im Zielalbum (GR-04). */
    DUPLIKAT_IM_ALBUM,

    /** Das Zielalbum enthält bereits 1.000 Fotos (GR-03). */
    ALBUM_VOLL,

    /** Kopie oder Metadaten konnten nicht gespeichert werden (NFA-02). */
    SPEICHERFEHLER,

    /**
     * Der Inhalt ist bereits verwaltet, aber dessen FrameVault-Kopie fehlt, ist nicht lesbar oder
     * enthält ein anderes Bild. Es wird keine Zuordnung angelegt (AK-CR-1.1, Review #72).
     */
    VERWALTETE_KOPIE_UNBRAUCHBAR
}
