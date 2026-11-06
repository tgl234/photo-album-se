# FrameVault – implementierter Aufbau von PL-05

Stand: 06.11.2026. Dieser Abschnitt dokumentiert nur den ersten Navigationsschritt, keinen vollständigen Architekturentwurf des Projekts. Technische Grundlage: [ADR-001](docs/adr/ADR-001-build-und-oberflaeche.md).

- `Main` startet JavaFX; `FrameVaultApp` setzt Fenster, Navigation und Testdatenhinweis zusammen.
- `AlbumNavigation` wechselt innerhalb desselben Fensters zwischen Übersicht und Albumansicht. Die Übersicht bleibt erhalten, damit Auswahl und Listenposition beim Zurückkehren nicht verloren gehen. Die Albumansicht zeigt ausschließlich die übergebenen Fotoeinträge oder einen Leerhinweis.
- `AlbumEintrag` und `FotoEintrag` sind paketinterne Anzeige-Records in der UI. Die Fotoliste wird defensiv kopiert. Diese Typen sind weder gemeinsame Domänenklassen noch neue Anwendungsdienste.
- `NavigationTestdaten` liefert unveränderliche Beispiele ohne Datei- oder Netzwerkzugriffe. Dateinamen sind reine Anzeigetexte. Die Zusammensetzung erfolgt ausschließlich in `FrameVaultApp.start`; bei späterer Dienstanbindung wird die Testdatenklasse entfernt.

Im aktuellen Branch enthalten `application` und `infrastructure` nur Paketbeschreibungen. Deshalb nutzt dieser Schritt nach Nutzerauftrag Testdaten. Ein vorläufiger gemeinsamer Service-/Repository-Vertrag wurde bewusst nicht eingeführt: Er würde den noch abzustimmenden Arbeiten von Tom, Robin und Joseph vorgreifen.

Die bestehenden Schichtengrenzen bleiben maßgeblich: UI → Anwendung → Domäne, Infrastruktur implementiert Anwendungsports. Die Navigation implementiert keine Geschäftsregeln. Albumformulare, Import, Speicherung, Löschung, Tags, Bildladen und Performance-Abnahme bleiben spätere Schritte.
