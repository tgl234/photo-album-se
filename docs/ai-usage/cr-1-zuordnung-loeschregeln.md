# KI-Nachweis: CR-1 Schritt 2/3 – Zuordnungen, Löschregeln, Importsuche (Tom)

- **Aufgabe:** Schritt 2 und 3 der Impact Analysis (#68) auf Robins Format v2 (#71) umsetzen: Mehrfachzuordnung und „Zu anderem Album hinzufügen“, Entfernen und Album löschen nur als Zuordnungsänderung (GR-16), endgültiges Löschen nicht zugeordneter Fotos, Import bereits verwalteter Inhalte ohne zweite Kopie mit der in #68 festgelegten Auswahlregel.
- **Werkzeug:** Claude (Anthropic), Opus 5.5, über Claude Code.
- **Ergebnis:** Änderungen in `Bestand`, `Photo`, `ImportService`, `AlbumService`, minimale Textanpassungen in der Oberfläche, Test-Hook `vorCommit()` im Koordinator. Bestehende Tests mit v1.0-Erwartung bewusst umgestellt, neue Domänen-, Dienst- und Integrationstests ergänzt.
- **Bewertung:** Die Zuordnung der 23 Recovery-Fälle aus #59 folgt der Festlegung in #68 („kein Fall ersatzlos“). Ohne den neuen Hook wären die Fälle „Abbruch vor Commit“ für reine Zuordnungsvorgänge nicht mehr erreichbar gewesen; der Hook ist ein leerer Test-Hook wie `nachBildoperation()`.
- **Verworfen:** Eine eigene Ergebnisvariante „Zugeordnet“ im `ImportErgebnis`. Sie hätte alle Switches der Oberfläche gebrochen; stattdessen `Erfolg.neueKopie()` mit kompatiblem Konstruktor. Ebenfalls verworfen: die Warntexte bis zur neuen UI unverändert zu lassen, weil sie ab jetzt fachlich falsch wären („Kopie wird gelöscht“).
- **Eigene Prüfung:** Lokaler JUnit-Lauf ohne Maven (536/511/0/25), CI am PR. Den JavaFX-Opt-in-Lauf führt Tom auf Windows aus; Review durch Lennart.
