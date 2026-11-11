package de.dhbw.framevault.ui;

import static de.dhbw.framevault.TestDaten.album;
import static de.dhbw.framevault.TestDaten.foto;
import static de.dhbw.framevault.TestDaten.hash;
import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.application.BildAnzeige;
import de.dhbw.framevault.application.BildStatus;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class BildVorschauModellTest {

    private final List<Auftrag> auftraege = new ArrayList<>();
    private final BildVorschauModell<String> modell = new BildVorschauModell<>((datei, ok, fehler) -> {
        Auftrag auftrag = new Auftrag(datei, ok, fehler);
        auftraege.add(auftrag);
        return () -> auftrag.abgebrochen = true;
    }, zustand -> { });

    @ParameterizedTest
    @EnumSource(BildStatus.class)
    void verwendetNurDenDienststatusUndLaedtGenauDenGeliefertenPfad(BildStatus status) {
        BildAnzeige bild = anzeige(status);
        modell.anzeigen(bild);

        if (status == BildStatus.VORHANDEN) {
            assertEquals(1, auftraege.size());
            assertEquals(bild.datei().orElseThrow(), auftraege.getFirst().datei);
            assertEquals("Bild wird geladen …", modell.zustand().hinweis());
            auftraege.getFirst().ok.accept("dekodiertes Bild");
            assertEquals("dekodiertes Bild", modell.zustand().bild());
            assertEquals("", modell.zustand().hinweis());
        } else {
            assertTrue(auftraege.isEmpty(), "Bei Fehlerstatus darf die UI die Datei nicht selbst prüfen/laden");
            assertNull(modell.zustand().bild());
            assertEquals(status == BildStatus.FEHLT ? BildVorschauModell.FEHLT
                    : BildVorschauModell.NICHT_LESBAR, modell.zustand().hinweis());
        }
    }

    @Test
    void spaeterDekodierfehlerErsetztAuchEinBereitsGeladenesBildDurchPlatzhalter() {
        modell.anzeigen(anzeige(BildStatus.VORHANDEN));
        auftraege.getFirst().ok.accept("Bild");
        auftraege.getFirst().fehler.run();

        assertNull(modell.zustand().bild());
        assertEquals(BildVorschauModell.LADEFEHLER, modell.zustand().hinweis());
    }

    @Test
    void spaeterErfolgUndFehlerVomVorherigenFotoUeberschreibenKeineNeueAuswahl() {
        modell.anzeigen(anzeige(BildStatus.VORHANDEN));
        Auftrag alt = auftraege.getFirst();
        modell.anzeigen(anzeige(BildStatus.VORHANDEN));
        Auftrag neu = auftraege.getLast();
        neu.ok.accept("neues Foto");

        alt.ok.accept("altes Foto");
        alt.fehler.run();

        assertTrue(alt.abgebrochen);
        assertEquals("neues Foto", modell.zustand().bild());
        assertEquals("", modell.zustand().hinweis());
    }

    @Test
    void fehlendeKopieNachAlbumwechselBleibtTrotzAltemBildUndFehlerFehlend() {
        modell.anzeigen(anzeige(BildStatus.VORHANDEN));
        Auftrag alt = auftraege.getFirst();
        modell.anzeigen(anzeige(BildStatus.FEHLT));
        alt.ok.accept("Bild aus anderem Album");
        alt.fehler.run();

        assertTrue(alt.abgebrochen);
        assertNull(modell.zustand().bild());
        assertEquals(BildVorschauModell.FEHLT, modell.zustand().hinweis());
    }

    @Test
    void schliessenBrichtAbUndIgnoriertSaemtlicheRueckmeldungen() {
        modell.anzeigen(anzeige(BildStatus.VORHANDEN));
        var vorher = modell.zustand();
        modell.schliessen();
        auftraege.getFirst().ok.accept("zu spät");
        auftraege.getFirst().fehler.run();
        modell.anzeigen(anzeige(BildStatus.FEHLT));

        assertTrue(auftraege.getFirst().abgebrochen);
        assertEquals(vorher, modell.zustand());
    }

    @Test
    void unmittelbarerLadefehlerZeigtNurDenFestenNutzertext() {
        BildVorschauModell<String> kaputt = new BildVorschauModell<>((datei, ok, fehler) -> {
            throw new IllegalArgumentException("INTERNE_DETAILS");
        }, zustand -> { });
        kaputt.anzeigen(anzeige(BildStatus.VORHANDEN));

        assertNull(kaputt.zustand().bild());
        assertEquals(BildVorschauModell.LADEFEHLER, kaputt.zustand().hinweis());
    }

    @Test
    void nfa01_alleBildfehlerNennenGrundUndErhaltInnerhalbDerWortgrenze() {
        for (String text : List.of(BildVorschauModell.FEHLT, BildVorschauModell.NICHT_LESBAR,
                BildVorschauModell.LADEFEHLER)) {
            assertTrue(text.split("\\s+").length <= 50);
            assertTrue(text.contains("Bilddatei"));
            assertTrue(text.contains("Der Eintrag bleibt erhalten."));
        }
    }

    private static BildAnzeige anzeige(BildStatus status) {
        var foto = foto(album("A").id(), 1, hash(1));
        return new BildAnzeige(foto, status, status == BildStatus.VORHANDEN
                ? Optional.of(Path.of("isolierter-testbestand", "nur-vom-dienst.png").toAbsolutePath())
                : Optional.empty());
    }

    private static final class Auftrag {
        private final Path datei;
        private final Consumer<String> ok;
        private final Runnable fehler;
        private boolean abgebrochen;

        private Auftrag(Path datei, Consumer<String> ok, Runnable fehler) {
            this.datei = datei;
            this.ok = ok;
            this.fehler = fehler;
        }
    }
}
