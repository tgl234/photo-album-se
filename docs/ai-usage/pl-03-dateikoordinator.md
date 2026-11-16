# KI-Nachweis: PL-03 – Dateibasierter Änderungskoordinator

- **Person:** Robin
- **Werkzeug:** ChatGPT (OpenAI)
- **Aufgabe:** Erster Implementierungsentwurf des `DateiAenderungskoordinator` nach D6 / Datenvertrag §5, inklusive Journal, Recovery, Schreibsperre und Testfällen.
- **Übernommen (Entwurf zur Prüfung):** Neue Infrastrukturklasse, Hilfsmethoden für die bytegenaue JSON-Snapshot-Erstellung in `JsonBestandSpeicher`, erste Integrationstests.
- **Entscheidungen:** Der vorhandene Port `Aenderungskoordinator`, `Plan` und `AenderungsErgebnis` wird nicht verändert. Die aktive JSON-Datei entscheidet über den Commit; bei unklarem Zustand bleiben Journal und Dateien erhalten und Änderungen gesperrt. Wiederanlauf prüft zuerst das Journal.
- **Noch offen / Prüfung:** Der Entwurf konnte in der KI-Umgebung **nicht kompiliert oder ausgeführt** werden, weil der Maven-Wrapper seine Maven-Distribution nicht herunterladen konnte. Vor einer Übernahme sind `mvnw verify` unter Windows und die CI-Checks erforderlich. Zusätzlich fehlen noch systematische Absturz-/Fehlerinjektionstests für Commitgrenze, Recovery bei Neustart und Bereinigung; macOS-Review durch Lennart steht aus. `AlbumService` und `Main` nutzen weiterhin den bisherigen direkten Speicherweg und müssen vor der produktiven Freigabe auf die Koordination umgestellt werden.
- **Grenzen:** Keine Freigabe zur Nutzung mit wichtigen echten Fotodaten; ein erster PR muss als *Entwurf* gekennzeichnet werden. Der Code und diese Dokumentation sind durch Robin und den Reviewer vor dem Merge zu prüfen.

## 16.11.2026 – KI-gestützter Review-Fix: widersprüchliches Journalmanifest

- **Werkzeug / Person:** ChatGPT (OpenAI), Robin.
- **Aufgabe:** Nach Lennarts Nachreview in PR #34 einen möglichen Datenverlust bei widersprüchlichen Journaleinträgen beheben und Test-/Recovery-Dokumentation ergänzen.
- **Übernommen (Änderungsvorschlag zur eigenen Prüfung):** Vor jeder Rollback-/Bereinigungs-Dateioperation Journal und darin gespeicherte Alt-/Neu-Bestände gegeneinander validieren; denselben validierenden JSON-Parser wie beim normalen Laden verwenden; neue Regressionen für fälschlich als neu oder entfernt bezeichnete Kontrollkopien sowie falsche Prüfsummen; Nachtrag in `TESTING.md` und `docs/DATENVERTRAG.md`.
- **Verworfen / geändert:** Den bisherigen blind vertrauenden Rollback (`neu`-Manifest bedeutet automatisch „darf gelöscht werden“) verworfen. Kein pauschales Löschen vermeintlicher Bildreste und keine automatische „Reparatur“ inkonsistenter Journale. Stattdessen `WIEDERHERSTELLUNG_ERFORDERLICH`, Journal/Dateien erhalten und weitere Schreibvorgänge blockieren.
- **Eigene Prüfung und Grenzen:** Den aktuellen lokalen Projektstand aus `FrameVault_Aktuell_v2.zip` als Ausgangspunkt verwendet; Code- und Regressionstest-Entwürfe anhand des vorhandenen Datenvertrags §5 abgeglichen. Maven-Ausführung in dieser Bearbeitungsumgebung nicht verfügbar, daher **keinen** erfolgreichen Lauf für den neuen Fix behauptet. Letzter bestätigter Windows-Build **vor dem Fix**: 297 Tests inkl. vier Skips, keine Fehler; Ausführung des aktuellen `clean verify`, GitHub-CI und unabhängiges Review durch Lennart stehen noch aus. AlbumService-Anbindung und echte plattformübergreifende Crash-Tests bleiben offen.
