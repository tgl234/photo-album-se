package de.dhbw.framevault.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.StartZustand;
import java.util.List;
import org.junit.jupiter.api.Test;

/** NFA-01: Meldungen nennen Vorgang und Grund mit höchstens 50 Wörtern, ohne Technik. */
class AenderungsMeldungenTest {

    private static int woerter(String text) {
        return text.isBlank() ? 0 : text.trim().split("\\s+").length;
    }

    @Test
    void alleMeldungenHabenHoechstens50Woerter() {
        List<String> texte = List.of(
                AenderungsMeldungen.loeschFrage("x".repeat(50), 1000) + " " + AenderungsMeldungen.ALBUM_ORIGINALE,
                AenderungsMeldungen.sperrHinweis(StartZustand.BEREINIGUNG_AUSSTEHEND),
                AenderungsMeldungen.sperrHinweis(StartZustand.WIEDERHERSTELLUNG_ERFORDERLICH),
                AenderungsMeldungen.fehler(new AenderungsErgebnis.NichtUebernommen<>(AenderungsErgebnis.Grund.GESPERRT), "x"),
                AenderungsMeldungen.fehler(new AenderungsErgebnis.NichtUebernommen<>(
                        AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN), "Das Album konnte nicht gelöscht werden."),
                AenderungsMeldungen.fehler(new AenderungsErgebnis.WiederherstellungErforderlich<>(), "x"));
        for (String text : texte) {
            assertTrue(woerter(text) <= 50, text);
        }
    }

    @Test
    void ak04_loeschFrageNenntAlbumUndAnzahlUndOriginale() {
        String frage = AenderungsMeldungen.loeschFrage("Urlaub", 3);
        assertTrue(frage.contains("„Urlaub“"));
        assertTrue(frage.contains("3 Fotos"));
        assertTrue(AenderungsMeldungen.ALBUM_ORIGINALE.contains("Originaldateien bleiben erhalten"));
        assertTrue(AenderungsMeldungen.loeschFrage("Urlaub", 1).contains("1 Foto "));
    }

    @Test
    void uebernommeneErgebnisseLiefernKeineFehlermeldung() {
        assertEquals("", AenderungsMeldungen.fehler(new AenderungsErgebnis.Abgeschlossen<>("a"), "x"));
        assertEquals("", AenderungsMeldungen.fehler(new AenderungsErgebnis.BereinigungAusstehend<>("a"), "x"));
        assertEquals("", AenderungsMeldungen.sperrHinweis(StartZustand.BEREIT));
    }

    @Test
    void bereinigungAusstehendSagtErneutVersuchtNichtAbgeschlossen() {
        String text = AenderungsMeldungen.sperrHinweis(StartZustand.BEREINIGUNG_AUSSTEHEND);
        assertTrue(text.contains("wird beim nächsten Start erneut versucht"));
    }

    @Test
    void nichtUebernommenNenntVorgangUndUnveraendertenZustand() {
        String text = AenderungsMeldungen.fehler(new AenderungsErgebnis.NichtUebernommen<>(
                AenderungsErgebnis.Grund.SPEICHERN_FEHLGESCHLAGEN), "Das Album konnte nicht gelöscht werden.");
        assertTrue(text.startsWith("Das Album konnte nicht gelöscht werden."));
        assertTrue(text.contains("Grund: Die Albumdaten konnten nicht gespeichert werden."));
        assertTrue(text.contains("nichts geändert"));
        String kopie = AenderungsMeldungen.fehler(new AenderungsErgebnis.NichtUebernommen<>(
                AenderungsErgebnis.Grund.KOPIE_FEHLGESCHLAGEN), "Das Album wurde nicht gelöscht.");
        assertTrue(kopie.contains("Grund: Die Bildkopien konnten nicht bearbeitet werden."));
    }
}
