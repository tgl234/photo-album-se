# KI-Nachweis: Fehlerdialog-Umbruch (#65, Tom)

- **Aufgabe:** Den bei der Windows-Abnahme (01.12.2026, 200 % Skalierung) abgeschnittenen Text des Fehlerdialogs „Foto aus Album entfernen“ beheben und einen Regressionstest anlegen.
- **Werkzeug:** Claude (Anthropic), Opus 5.5, über Claude Code.
- **Ergebnis:** In `FrameVaultStil.dialog` bekommen Alerts ohne eigenen Inhalt ein eigenes umbrechendes Label, das an `contentText` gebunden ist. Der Dialog darf außerdem nicht kleiner als sein Inhalt werden (`setMinHeight(USE_PREF_SIZE)`). Nach dem Anzeigen werden Kopf und Inhalt bei der tatsächlichen Breite nachgemessen und das Fenster vergrößert. Dazu kommt der JavaFX-Opt-in-Test `FehlerDialogJavaFxTest` mit dem Wortlaut aus der Abnahme.
- **Bewertung:** Die zentrale Stelle wirkt für alle Hinweis- und Fehlerdialoge. Dialoge mit eigenem Inhalt (Löschabfragen) bleiben unberührt, das prüft ein eigener Test. Der Fix für die Enter-Taste aus #65 ist bewusst nicht enthalten, er bleibt bei Niklas.
- **Korrigiert:** Der erste KI-Vorschlag (nur eigenes Label und Mindesthöhe) war bei der Gegenprobe auf Windows bei 200 % rot: 98,5 statt 118,5 px. Erst das Nachmessen nach dem Anzeigen hat den Test grün gemacht. Ohne den Lauf auf echter Hardware wäre der unvollständige Fix durchgegangen.
- **Verworfen:** Den Text zu kürzen. NFA-01 verlangt Vorgang und Grund, der Handlungshinweis gehört dazu, und kürzere Texte hätten das Layoutproblem nur verdeckt.
- **Eigene Prüfung:** Gegenprobe unter Windows bei 200 % selbst ausgeführt: Opt-in-Test rot, dann grün; vollständiger `verify`; Fehlerdialog von Hand provoziert und per Screenshot belegt ([Protokoll](../pruefprotokolle/PL-05_Fehlerdialog_Windows200_2026-12-02.md)).
