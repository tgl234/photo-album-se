package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.StartZustand;

/**
 * Verständliche Texte (NFA-01, höchstens 50 Wörter) zu den Ergebnissen des
 * Änderungskoordinators und zum Bearbeitungszustand. Ohne JavaFX, damit testbar.
 */
final class AenderungsMeldungen {

    static final String BEREINIGUNG_AUSSTEHEND =
            "Änderung übernommen, Bereinigung ausstehend – wird beim nächsten Start erneut versucht. "
                    + "Bis dahin sind weitere Änderungen gesperrt; Alben und Fotos lassen sich weiter ansehen.";
    static final String WIEDERHERSTELLUNG =
            "Die letzte Speicherung konnte nicht eindeutig abgeschlossen werden. Weitere Änderungen sind gesperrt. "
                    + "Bitte FrameVault schließen und neu starten; Dateien im Datenordner nicht löschen oder ersetzen.";
    static final String VORUEBERGEHEND_GESPERRT = "Die Daten sind gerade gesperrt. Bitte versuche es erneut. "
            + "Falls die Sperre bleibt, starte FrameVault neu.";
    static final String GESPERRT =
            "Änderungen sind gerade gesperrt, weil eine frühere Speicherung nicht vollständig abgeschlossen wurde. "
                    + "Bitte FrameVault neu starten.";

    static final String ALBUM_ORIGINALE = "Deine Originaldateien bleiben erhalten.";

    private AenderungsMeldungen() {
    }

    /** Bestätigungsfrage vor dem Löschen (GR-08: nennt Album und Anzahl der Fotos). */
    static String loeschFrage(String albumName, int anzahlFotos) {
        String fotos = anzahlFotos == 1 ? "1 Foto" : anzahlFotos + " Fotos";
        return "Album „" + albumName + "“ mit " + fotos + " löschen? Die Fotos bleiben in FrameVault gespeichert. "
                + "Fotos, die in keinem anderen Album liegen, findest du danach unter „Nicht zugeordnete Fotos“.";
    }

    /** Hinweis für die Übersicht, solange Änderungen gesperrt sind; leer, wenn erlaubt. */
    static String sperrHinweis(StartZustand zustand) {
        return switch (zustand) {
            case BEREIT -> "";
            case BEREINIGUNG_AUSSTEHEND -> BEREINIGUNG_AUSSTEHEND;
            case WIEDERHERSTELLUNG_ERFORDERLICH -> WIEDERHERSTELLUNG;
        };
    }

    /**
     * Fehlermeldung, wenn eine Änderung nicht übernommen wurde; leer bei {@code Abgeschlossen}
     * und {@code BereinigungAusstehend} (beide gelten als übernommen).
     *
     * @param vorgang z. B. „Das Album wurde nicht gespeichert.“; danach folgen Grund und Zustand
     */
    static String fehler(AenderungsErgebnis<?> ergebnis, String vorgang) {
        if (ergebnis.uebernommen()) {
            return "";
        }
        if (ergebnis instanceof AenderungsErgebnis.WiederherstellungErforderlich<?>) {
            return WIEDERHERSTELLUNG;
        }
        AenderungsErgebnis.NichtUebernommen<?> nein = (AenderungsErgebnis.NichtUebernommen<?>) ergebnis;
        String grund = switch (nein.grund()) {
            case GESPERRT -> null;
            case KOPIE_FEHLGESCHLAGEN -> "Grund: Die Bildkopien konnten nicht bearbeitet werden.";
            case SPEICHERN_FEHLGESCHLAGEN -> "Grund: Die Albumdaten konnten nicht gespeichert werden.";
        };
        if (grund == null) {
            return GESPERRT;
        }
        return vorgang + " " + grund + " Es wurde nichts geändert. Bitte versuche es erneut.";
    }
}
