package de.dhbw.framevault.application;

/**
 * Zustand einer verwalteten Bildkopie.
 */
public enum BildStatus {
    VORHANDEN,
    FEHLT,
    KEINE_REGULAERE_DATEI,
    NICHT_LESBAR
}