# KI-Nachweis: PL-03 – Dateibasierter Änderungskoordinator

- **Person:** Robin
- **Werkzeug:** ChatGPT (OpenAI)
- **Aufgabe:** Erster Implementierungsentwurf des `DateiAenderungskoordinator` nach D6 / Datenvertrag §5, inklusive Journal, Recovery, Schreibsperre und Testfällen.
- **Übernommen (Entwurf zur Prüfung):** Neue Infrastrukturklasse, Hilfsmethoden für die bytegenaue JSON-Snapshot-Erstellung in `JsonBestandSpeicher`, erste Integrationstests.
- **Entscheidungen:** Der vorhandene Port `Aenderungskoordinator`, `Plan` und `AenderungsErgebnis` wird nicht verändert. Die aktive JSON-Datei entscheidet über den Commit; bei unklarem Zustand bleiben Journal und Dateien erhalten und Änderungen gesperrt. Wiederanlauf prüft zuerst das Journal.
- **Noch offen / Prüfung:** Der Entwurf konnte in der KI-Umgebung **nicht kompiliert oder ausgeführt** werden, weil der Maven-Wrapper seine Maven-Distribution nicht herunterladen konnte. Vor einer Übernahme sind `mvnw verify` unter Windows und die CI-Checks erforderlich. Zusätzlich fehlen noch systematische Absturz-/Fehlerinjektionstests für Commitgrenze, Recovery bei Neustart und Bereinigung; macOS-Review durch Lennart steht aus. `AlbumService` und `Main` nutzen weiterhin den bisherigen direkten Speicherweg und müssen vor der produktiven Freigabe auf die Koordination umgestellt werden.
- **Grenzen:** Keine Freigabe zur Nutzung mit wichtigen echten Fotodaten; ein erster PR muss als *Entwurf* gekennzeichnet werden. Der Code und diese Dokumentation sind durch Robin und den Reviewer vor dem Merge zu prüfen.
