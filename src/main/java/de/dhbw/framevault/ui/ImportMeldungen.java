package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.ImportBericht;
import de.dhbw.framevault.application.ImportErgebnis;
import de.dhbw.framevault.application.ImportGrund;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.stream.Collectors;

/** Nutzertexte zum unveränderten Dienstvertrag; keine eigene Importvalidierung. */
final class ImportMeldungen {
    private ImportMeldungen() { }

    static String status(ImportErgebnis ergebnis) {
        return switch (ergebnis) {
            case ImportErgebnis.Erfolg e -> "Erfolg – übernommen";
            case ImportErgebnis.Abgelehnt a -> "Abgelehnt";
            case ImportErgebnis.NichtBearbeitet n -> "Nicht bearbeitet";
            case ImportErgebnis.Ungeklaert u -> "Ungeklärt";
        };
    }

    static String hinweis(ImportErgebnis ergebnis) {
        return switch (ergebnis) {
            case ImportErgebnis.Erfolg e -> e.neueKopie() ? "Als Foto übernommen."
                    : "Vorhandenes Foto diesem Album zugeordnet. Keine weitere Kopie erstellt.";
            case ImportErgebnis.Abgelehnt a -> a.gruende().stream().map(ImportMeldungen::grund)
                    .collect(Collectors.joining(" "));
            case ImportErgebnis.NichtBearbeitet n -> "Wegen des Batchabbruchs nicht geprüft oder verändert.";
            case ImportErgebnis.Ungeklaert u -> "Ob dieses Foto übernommen wurde, ist ungeklärt. Nicht erneut importieren; FrameVault neu starten.";
        };
    }

    private static String grund(ImportGrund grund) {
        return switch (grund) {
            case NICHT_LESBAR -> "Die Datei ist nicht lesbar.";
            case KEIN_BILD -> "Kein lesbares Bild oder beschädigter Bildinhalt.";
            case FORMAT_UNZULAESSIG -> "Nur JPEG und PNG sind erlaubt.";
            case ZU_GROSS -> "Die Datei ist größer als 20 MiB.";
            case DUPLIKAT_IM_ALBUM -> "Dieser Bildinhalt ist bereits im Zielalbum vorhanden.";
            case ALBUM_VOLL -> "Das Zielalbum enthält bereits 1.000 Fotos.";
            case SPEICHERFEHLER -> "Die Kopie oder die Fotodaten konnten nicht gespeichert werden; nichts übernommen.";
            case VERWALTETE_KOPIE_UNBRAUCHBAR -> "Die gespeicherte FrameVault-Kopie fehlt, ist nicht lesbar "
                    + "oder hat einen anderen Bildinhalt. Das Foto wurde diesem Album nicht hinzugefügt.";
        };
    }

    static String abbruch(ImportBericht.Abbruch grund) {
        return switch (grund) {
            case BEREINIGUNG_AUSSTEHEND -> AenderungsMeldungen.BEREINIGUNG_AUSSTEHEND;
            case WIEDERHERSTELLUNG_ERFORDERLICH -> AenderungsMeldungen.WIEDERHERSTELLUNG;
            case GESPERRT -> "Import abgebrochen: Der Schreibzugriff ist gerade gesperrt. Bitte später erneut versuchen. "
                    + "Bleibt die Sperre bestehen, FrameVault neu starten. Frühere Ergebnisse bleiben erhalten.";
            case BESTAND_NICHT_LESBAR -> "Import abgebrochen: Die gespeicherten Daten sind nicht lesbar. Frühere Ergebnisse bleiben gültig. Bitte den Zugriff auf den Datenordner prüfen.";
            case ALBUM_NICHT_GEFUNDEN -> "Import abgebrochen: Das Zielalbum ist nicht mehr vorhanden. Frühere Ergebnisse bleiben gültig. Bitte zur Albumübersicht zurückkehren.";
        };
    }

    static String zusammenfassung(ImportBericht bericht) {
        long erfolge = bericht.ergebnisse().stream().filter(ImportErgebnis.Erfolg.class::isInstance).count();
        long abgelehnt = bericht.ergebnisse().stream().filter(ImportErgebnis.Abgelehnt.class::isInstance).count();
        long offen = bericht.ergebnisse().stream().filter(ImportErgebnis.Ungeklaert.class::isInstance).count();
        long nichtBearbeitet = bericht.ergebnisse().size() - erfolge - abgelehnt - offen;
        return erfolge + " übernommen, " + abgelehnt + " abgelehnt, " + nichtBearbeitet
                + " nicht bearbeitet, " + offen + " ungeklärt";
    }

    static String fehler(RuntimeException fehler) {
        if (fehler instanceof SpeicherFehler s && s.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
            return "Import nicht gestartet. " + AenderungsMeldungen.WIEDERHERSTELLUNG;
        }
        if (fehler instanceof SpeicherFehler) {
            return "Import nicht gestartet: Die gespeicherten Daten konnten nicht geladen werden. Bitte den Datenordner prüfen; vorhandene Dateien nicht löschen oder ersetzen.";
        }
        if (fehler instanceof RegelVerletzung regel
                && regel.art() == RegelVerletzung.Art.ALBUM_NICHT_GEFUNDEN) {
            return "Import nicht gestartet: Das Zielalbum ist nicht mehr vorhanden. Bitte zur Albumübersicht zurückkehren.";
        }
        return "Der Import konnte nicht sicher ausgewertet werden. Bitte FrameVault neu starten und das Zielalbum prüfen, bevor du erneut importierst.";
    }
}
