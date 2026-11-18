package de.dhbw.framevault.performance;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.Main;
import de.dhbw.framevault.infrastructure.Datenordner;
import de.dhbw.framevault.infrastructure.Hashing;
import java.io.IOException;
import java.nio.file.*;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Werkzeug-/Startintegration ohne Fenster und ohne Performance- oder Recovery-Abnahme. */
class Nfa05LaufbestandTest {
    @TempDir Path temp;

    @Test
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    void echteMainStartpruefungVeraendertNurDieJeweiligeLaufkopie() throws Exception {
        Path quelle = temp.resolve("gemeinsam");
        var manifest = Nfa05Datensatz.erzeugen(quelle, 2, 64, 32);
        var manifestHash = Hashing.sha256(quelle.resolve("manifest.json"));
        String vorher = System.getProperty(Datenordner.EIGENSCHAFT);
        try {
            for (int nr = 1; nr <= 2; nr++) {
                Path lauf = Nfa05Datensatz.laufkopie(quelle, temp.resolve("lauf-" + nr), false);
                for (var datei : manifest.dateien()) {
                    assertFalse(Files.isSameFile(quelle.resolve(datei.pfad()), lauf.resolve(datei.pfad())),
                            "Keine Hardlinks: Änderungen der Laufkopie dürfen die Quelle nicht treffen.");
                }
                assertEquals(manifest, Nfa05Datensatz.pruefen(lauf, false));
                System.setProperty(Datenordner.EIGENSCHAFT, lauf.resolve("daten").toString());
                Main.Start main = new Main.Start();
                try { main.init(); }
                finally { main.stop(); }
                assertTrue(Files.isRegularFile(lauf.resolve("daten/framevault.lock")));
                assertEquals(0, Files.size(lauf.resolve("daten/framevault.lock")));
                assertThrows(IOException.class, () -> Nfa05Datensatz.pruefen(lauf, false),
                        "Die strenge Ausgangsprüfung erlaubt weiterhin keine Betriebsdatei.");
                assertEquals(manifest, Nfa05Datensatz.pruefenNachLauf(lauf, false, manifestHash.hex()));
            }
        } finally {
            if (vorher == null) { System.clearProperty(Datenordner.EIGENSCHAFT); }
            else { System.setProperty(Datenordner.EIGENSCHAFT, vorher); }
        }
        assertFalse(Files.exists(quelle.resolve("daten/framevault.lock")));
        assertEquals(manifestHash, Hashing.sha256(quelle.resolve("manifest.json")));
        assertEquals(manifest, Nfa05Datensatz.pruefen(quelle, false));
    }

    @ParameterizedTest
    @ValueSource(strings = {"original", "kopie", "json", "fehlendeKopie", "zusatz", "journal",
            "falscheSperre", "sperreMitInhalt", "sperreAlsOrdner", "manifest"})
    void laufnachkontrolleLehntBeschaedigungUndAndereBetriebsdateienAb(String fall) throws Exception {
        Path quelle = temp.resolve("gemeinsam");
        var manifest = Nfa05Datensatz.erzeugen(quelle, 2, 64, 32);
        String manifestHash = Hashing.sha256(quelle.resolve("manifest.json")).hex();
        Path lauf = Nfa05Datensatz.laufkopie(quelle, temp.resolve("lauf"), false);
        Path sperre = lauf.resolve("daten/framevault.lock");
        Files.createFile(sperre);
        switch (fall) {
            case "original" -> Files.writeString(lauf.resolve(manifest.dateien().get(0).pfad()), "verändert");
            case "kopie" -> Files.writeString(lauf.resolve(manifest.dateien().get(1).pfad()), "verändert");
            case "json" -> Files.writeString(lauf.resolve("daten/framevault-data.json"), "{}");
            case "fehlendeKopie" -> Files.delete(lauf.resolve(manifest.dateien().get(1).pfad()));
            case "zusatz" -> Files.createFile(lauf.resolve("unerwartet"));
            case "journal" -> Files.writeString(lauf.resolve("daten/framevault-aenderung.json"), "{}");
            case "falscheSperre" -> Files.createFile(lauf.resolve("framevault.lock"));
            case "sperreMitInhalt" -> Files.writeString(sperre, "darf nicht ignoriert werden");
            case "sperreAlsOrdner" -> { Files.delete(sperre); Files.createDirectory(sperre); }
            case "manifest" -> Files.writeString(lauf.resolve("manifest.json"), "\n", StandardOpenOption.APPEND);
            default -> throw new AssertionError(fall);
        }
        assertThrows(IOException.class, () -> Nfa05Datensatz.pruefenNachLauf(lauf, false, manifestHash));
        assertEquals(manifest, Nfa05Datensatz.pruefen(quelle, false));
    }

    @Test
    void symlinkAlsLeereSperrdateiBleibtVerboten() throws Exception {
        Path lauf = temp.resolve("lauf");
        Nfa05Datensatz.erzeugen(lauf, 2, 64, 32);
        String manifestHash = Hashing.sha256(lauf.resolve("manifest.json")).hex();
        Path fremd = Files.createFile(temp.resolve("fremd"));
        try { Files.createSymbolicLink(lauf.resolve("daten/framevault.lock"), fremd); }
        catch (UnsupportedOperationException | FileSystemException fehler) {
            Assumptions.abort("Symlinks in dieser Umgebung nicht verfügbar: " + fehler);
        }
        assertThrows(IOException.class, () -> Nfa05Datensatz.pruefenNachLauf(lauf, false, manifestHash));
        assertEquals(0, Files.size(fremd));
    }

    @Test
    void vorhandeneOderUeberlappendeZieleUndVerschmutzteQuellenWerdenNichtUebernommen() throws Exception {
        Path quelle = temp.resolve("gemeinsam");
        Nfa05Datensatz.erzeugen(quelle, 2, 64, 32);
        Path belegt = Files.createDirectory(temp.resolve("belegt"));
        Path kontrolle = Files.writeString(belegt.resolve("kontrolle"), "erhalten");
        assertThrows(FileAlreadyExistsException.class, () -> Nfa05Datensatz.laufkopie(quelle, belegt, false));
        assertEquals("erhalten", Files.readString(kontrolle));
        assertThrows(IOException.class, () -> Nfa05Datensatz.laufkopie(quelle, quelle.resolve("lauf"), false));
        assertThrows(IOException.class, () -> Nfa05Datensatz.laufkopie(quelle, temp.resolve("kleineAbnahme"), true));
        Files.createFile(quelle.resolve("daten/framevault.lock"));
        Path ziel = temp.resolve("nichtAngelegt");
        assertThrows(IOException.class, () -> Nfa05Datensatz.laufkopie(quelle, ziel, false));
        assertFalse(Files.exists(ziel));
    }
}
