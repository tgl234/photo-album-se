# FrameVault – Testprotokoll PL-05: Album-Navigation

**Stand:** 06.11.2026  
**Branch:** `feature/pl-05-navigation`  
**Manuelle Prüfung:** Niklas

**Ergebnis:** Der Maven-Build war erfolgreich. Alle zehn vorhandenen Domänentests und alle vier manuell geprüften Navigationsfälle wurden bestanden. Die Oberfläche verwendete drei Beispielalben mit Testdaten im Arbeitsspeicher.

## Testumgebung

| Komponente | Verwendeter Stand |
| --- | --- |
| Betriebssystem | Windows |
| Java | Oracle JDK 25 (`25+37-LTS-3491`) |
| Compilerziel | Java 21 (`release 21`) |
| Build und Oberfläche | Maven 3.9.11 über den Maven Wrapper, JavaFX 21.0.6 |

## Build und automatisierte Tests

Der Befehl `.\mvnw.cmd verify` wurde mit `BUILD SUCCESS` abgeschlossen. Die Testklasse `AlbumNameTest` führte 10 Tests aus: 0 Fehler, 0 Fehlschläge, 0 übersprungen. Der JaCoCo-Bericht liegt unter `target/site/jacoco/index.html`.

Die zehn Tests prüfen die Domänenregeln für Albumnamen. Der Nachweis für die Bedienung der Navigation erfolgt durch die folgende manuelle Prüfung.

## Manuelle Prüfung der Navigation

Niklas hat die Anwendung mit `.\mvnw.cmd javafx:run` gestartet und die [Prüffolge im JavaFX-Fenster](docs/ENTWICKLUNG.md#pl-05-navigation-im-fenster-prüfen) durchgeführt.

| Nr. | Ausgeführte Aktion | Beobachtetes Ergebnis | Bewertung |
| --- | --- | --- | --- |
| 1 | „Urlaub“ auswählen und auf „Album öffnen“ klicken. | Die Albumansicht öffnete sich und zeigte zwei getrennte Fotoeinträge. | Bestanden |
| 2 | In der Albumansicht auf „Zurück zur Übersicht“ klicken. | Die Albumübersicht erschien wieder. „Urlaub“ war weiterhin ausgewählt. | Bestanden |
| 3 | „Leeres Album“ per Doppelklick öffnen. | Die Ansicht zeigte 0 Fotos und einen Hinweis auf das leere Album. | Bestanden |
| 4 | Zur Übersicht zurückkehren, „Alltag“ auswählen und Enter drücken. | Das Album öffnete sich per Tastatur. Ein Fotoeintrag wurde mit „Ohne Titel“ angezeigt. | Bestanden |

## Technische Beobachtungen

- Beim ersten Build-Versuch konnte Maven den Sandbox-Cache unter `C:\.m2\repository` nicht verwenden. Der erneute Aufruf mit dem vorhandenen Benutzer-Cache außerhalb der Sandbox war erfolgreich.
- Beim Build und beim Fensterstart erschienen Warnungen unter JDK 25. Beide Vorgänge wurden erfolgreich ausgeführt.
- Beim vorangegangenen Versuch per Fensterautomation war die Ansicht „Urlaub“ mit zwei Fotoeinträgen, Beschreibungen, Zurück-Schaltfläche und Testdatenhinweis sichtbar. Die Automation brach mit `foreground window did not report a process id` ab. Das Ergebnis „Bestanden“ in der Tabelle beruht auf der anschließenden manuellen Prüfung durch Niklas.

## Anforderungsbezug und offene Nachweise

**UC-02 / FA-06 – Album anzeigen:** Das Öffnen eines ausgewählten Albums und die Anzeige seiner Fotoeinträge wurden mit Testdaten geprüft. Damit ist der Anzeigeanteil von **AK-06.1** abgedeckt. Für die vollständige Abnahme muss derselbe Ablauf mit einem tatsächlich gespeicherten Album und zwei zugeordneten Fotos geprüft werden.

Für spätere Integrations- und Abnahmetests bleiben die Anzeige echter Bilddateien, das erneute Laden nach einem Neustart und die Performanceprüfung nach **NFA-05** offen. Der dokumentierte lokale Lauf erfolgte unter Windows mit JDK 25. Ein Start mit JDK 21, ein Start auf macOS sowie Review und CI-Ergebnis für diesen Änderungsstand sind separat nachzuweisen.