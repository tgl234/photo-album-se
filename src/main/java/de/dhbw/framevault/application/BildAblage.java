package de.dhbw.framevault.application;

import de.dhbw.framevault.domain.BildPfad;
import de.dhbw.framevault.domain.Bildformat;
import de.dhbw.framevault.domain.PhotoId;
import de.dhbw.framevault.domain.Sha256;

import java.nio.file.Path;

/**
 * Port für die verwalteten Bildkopien (Datenvertrag §4).
 *
 * <p>Originaldateien werden nur gelesen, nie verändert oder gelöscht (GR-11). Das endgültige
 * Löschen von Kopien gehört zum Änderungskoordinator mit Recovery (D6) und fehlt hier bewusst.
 */
public interface BildAblage {

    /**
     * Kopiert das Original als {@code images/<id>.<endung>} in die Ablage und prüft, dass die
     * Kopie den erwarteten Inhalt hat. Die Kopie gilt erst als übernommen, wenn der neue
     * Bestand gespeichert ist; scheitert das, muss der Aufrufer {@link #verwerfen(BildPfad)} rufen.
     *
     * @throws SpeicherFehler wenn nicht kopiert werden konnte oder der Inhalt abweicht
     */
    BildPfad uebernehmen(Path original, PhotoId id, Bildformat format, Sha256 erwarteterInhalt);

    /** Entfernt eine noch nicht übernommene Kopie wieder (Rücknahme eines gescheiterten Imports). */
    void verwerfen(BildPfad pfad);

/**
 * Prüft, ob eine verwaltete Bildkopie vorhanden und lesbar ist.
 * Unterscheidet fehlende Dateien, ungültige Dateitypen und Lesefehler.
 */
BildStatus pruefen(BildPfad pfad);
    
boolean existiert(BildPfad pfad);

    /** Absoluter Pfad der Kopie für die Anzeige; liegt garantiert im Bildordner der Ablage. */
    Path aufloesen(BildPfad pfad);
}
