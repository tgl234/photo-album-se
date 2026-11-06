package de.dhbw.framevault.ui;

import de.dhbw.framevault.ui.AlbumNavigation.AlbumEintrag;
import de.dhbw.framevault.ui.AlbumNavigation.FotoEintrag;
import java.util.List;

/**
 * Ausschließlich flüchtige Beispieldaten für den ersten PL-05-Schritt.
 * Dateinamen sind reine Anzeigetexte; es werden keine Dateien gelesen oder geschrieben.
 * Bei Anbindung abgestimmter Anwendungsdienste wird diese Klasse entfernt.
 */
final class NavigationTestdaten {

    private NavigationTestdaten() {
    }

    static List<AlbumEintrag> alben() {
        return List.of(
                new AlbumEintrag("Urlaub", List.of(
                        new FotoEintrag("strand.jpg", "Am Strand", "Spaziergang am Meer."),
                        new FotoEintrag("berge.png", "In den Bergen", "Blick über das Tal."))),
                new AlbumEintrag("Alltag", List.of(
                        new FotoEintrag("park.jpg", "", ""))),
                new AlbumEintrag("Leeres Album", List.of()));
    }
}
