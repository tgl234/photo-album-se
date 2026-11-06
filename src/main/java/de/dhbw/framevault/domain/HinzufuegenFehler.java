package de.dhbw.framevault.domain;

/** Gründe, aus denen ein Foto einem Album nicht hinzugefügt werden darf (GR-03, GR-04). */
public enum HinzufuegenFehler {
    ALBUM_VOLL,
    DUPLIKAT_IM_ALBUM
}
