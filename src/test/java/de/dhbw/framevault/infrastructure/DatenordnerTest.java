package de.dhbw.framevault.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;

/** D5: Datenordner je Betriebssystem und Überschreiben für Tests. */
class DatenordnerTest {

    private static Properties props(String os, String home) {
        Properties p = new Properties();
        p.setProperty("os.name", os);
        p.setProperty("user.home", home);
        return p;
    }

    @Test
    void windowsNutztLocalAppData() {
        Path ordner = Datenordner.ermitteln(props("Windows 11", "/u"), Map.of("LOCALAPPDATA", "/lokal"));
        assertEquals(Path.of("/lokal", "FrameVault"), ordner);
    }

    @Test
    void macNutztApplicationSupport() {
        assertEquals(Path.of("/Users/l", "Library", "Application Support", "FrameVault"),
                Datenordner.ermitteln(props("Mac OS X", "/Users/l"), Map.of()));
    }

    @Test
    void linuxNutztLocalShare() {
        assertEquals(Path.of("/home/ci", ".local", "share", "FrameVault"),
                Datenordner.ermitteln(props("Linux", "/home/ci"), Map.of()));
    }

    @Test
    void eigenschaftUeberschreibtAlles() {
        Properties p = props("Windows 11", "/u");
        p.setProperty(Datenordner.EIGENSCHAFT, "/test/ordner");
        assertEquals(Path.of("/test/ordner"), Datenordner.ermitteln(p, Map.of("LOCALAPPDATA", "/lokal")));
    }
}
