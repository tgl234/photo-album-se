package de.dhbw.framevault.infrastructure;

import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/**
 * Ermittelt den Datenordner von FrameVault (Datenvertrag §2, D5).
 *
 * <ul>
 *   <li>Windows: {@code %LOCALAPPDATA%\FrameVault}</li>
 *   <li>macOS: {@code ~/Library/Application Support/FrameVault}</li>
 *   <li>sonst: {@code $XDG_DATA_HOME/FrameVault} bzw. {@code ~/.local/share/FrameVault}</li>
 *   <li>überschreibbar mit der Systemeigenschaft {@code framevault.home} (z. B. für Tests)</li>
 * </ul>
 */
public final class Datenordner {

    public static final String EIGENSCHAFT = "framevault.home";
    static final String NAME = "FrameVault";

    private Datenordner() {
    }

    public static Path standard() {
        return ermitteln(System.getProperties(), System.getenv());
    }

    static Path ermitteln(Properties eigenschaften, Map<String, String> umgebung) {
        String ueberschrieben = eigenschaften.getProperty(EIGENSCHAFT);
        if (ueberschrieben != null && !ueberschrieben.isBlank()) {
            return Path.of(ueberschrieben);
        }
        String os = eigenschaften.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT);
        Path home = Path.of(eigenschaften.getProperty("user.home"));
        if (os.contains("win")) {
            String lokal = umgebung.get("LOCALAPPDATA");
            Path basis = lokal != null && !lokal.isBlank() ? Path.of(lokal) : home.resolve("AppData").resolve("Local");
            return basis.resolve(NAME);
        }
        if (os.contains("mac")) {
            return home.resolve("Library").resolve("Application Support").resolve(NAME);
        }
        String xdg = umgebung.get("XDG_DATA_HOME");
        Path basis = xdg != null && !xdg.isBlank() ? Path.of(xdg) : home.resolve(".local").resolve("share");
        return basis.resolve(NAME);
    }
}
