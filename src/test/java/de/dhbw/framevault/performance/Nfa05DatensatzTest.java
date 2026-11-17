package de.dhbw.framevault.performance;

import static org.junit.jupiter.api.Assertions.*;

import de.dhbw.framevault.infrastructure.Hashing;
import java.io.IOException;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class Nfa05DatensatzTest {
    @TempDir Path temp;

    @Test
    void gleicheParameterErgebenBytegleichenBestandUndDateiaenderungenWerdenErkannt() throws Exception {
        Path a = temp.resolve("a"), b = temp.resolve("b");
        var manifest = Nfa05Datensatz.erzeugen(a, 4, 64, 32);
        Nfa05Datensatz.erzeugen(b, 4, 64, 32);
        assertEquals(Nfa05Datensatz.pruefen(a, false), Nfa05Datensatz.pruefen(b, false));
        assertEquals(Hashing.sha256(a.resolve("manifest.json")), Hashing.sha256(b.resolve("manifest.json")));
        assertThrows(IOException.class, () -> Nfa05Datensatz.pruefen(a, true), "Miniaturbestand ist keine NFA-Abnahme");
        Files.writeString(a.resolve(manifest.dateien().getFirst().pfad()), "absichtliche Testaenderung");
        assertThrows(IOException.class, () -> Nfa05Datensatz.pruefen(a, false));
    }

    @Test
    void vorhandenerOrdnerWirdNichtUeberschriebenUndZusatzdateienWerdenAbgelehnt() throws Exception {
        Path a = temp.resolve("a");
        Nfa05Datensatz.erzeugen(a, 2, 64, 32);
        byte[] vorher = Files.readAllBytes(a.resolve("manifest.json"));
        assertThrows(FileAlreadyExistsException.class, () -> Nfa05Datensatz.erzeugen(a, 2, 64, 32));
        assertArrayEquals(vorher, Files.readAllBytes(a.resolve("manifest.json")));
        Files.writeString(a.resolve("unerwartet"), "keine heimliche Zusatzdatei");
        assertThrows(IOException.class, () -> Nfa05Datensatz.pruefen(a, false));
    }

    @Test
    void manifestDarfKeineDateiAusserhalbDesBestandsReferenzieren() throws Exception {
        Path a = temp.resolve("a");
        Nfa05Datensatz.erzeugen(a, 2, 64, 32);
        Path fremd = temp.resolve("fremd");
        Files.writeString(fremd, "Kontrollinhalt");
        var json = Nfa05Datensatz.JSON.readTree(a.resolve("manifest.json").toFile());
        ((com.fasterxml.jackson.databind.node.ObjectNode) json.get("dateien").get(0)).put("pfad", "../fremd");
        Nfa05Datensatz.JSON.writeValue(a.resolve("manifest.json").toFile(), json);
        assertThrows(IOException.class, () -> Nfa05Datensatz.pruefen(a, false));
        assertEquals("Kontrollinhalt", Files.readString(fremd));
    }
}
