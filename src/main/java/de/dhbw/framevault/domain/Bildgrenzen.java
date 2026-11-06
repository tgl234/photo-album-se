package de.dhbw.framevault.domain;

/** Grenzwerte für Bilder, ohne Dateizugriff prüfbar (GR-03, GR-06, NFA-03). */
public final class Bildgrenzen {

    /** GR-06: höchstens 20 MiB = 20.971.520 Byte, einschließlich Grenzwert. */
    public static final long MAX_BYTES = 20L * 1024 * 1024;

    /** GR-03: höchstens 1.000 Fotos je Album. */
    public static final int MAX_FOTOS_JE_ALBUM = 1_000;

    private Bildgrenzen() {
    }

    public static boolean istGroesseZulaessig(long bytes) {
        return bytes > 0 && bytes <= MAX_BYTES;
    }
}
