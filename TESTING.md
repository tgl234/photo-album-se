# FrameVault – Testprotokoll

## 12.11.2026 – Reviewkorrektur des historischen D6-Protokolls (PR #27)

- Die damaligen Teamfragen unten um den heutigen Stand auf main `1ee5452` ergänzt: Dokumentation aus #12, Java-Vertrag/Fake aus #24 und Formulare aus #25 sind vorhanden; produktiver Dateikoordinator und Anbindung der Schreibaktionen an dessen Sperre bleiben Folgearbeit.
- Die genannten Vertragstypen, Startmethode und direkten Dienstaufrufe in den Formularen mit dem Quellcode abgeglichen. Historische Testergebnisse und die als nicht ausgeführt markierte D6-Prüfliste bleiben erhalten; Werkzeugdetails in diesem Protokoll gekürzt.
- Nur Dokumentation geändert. 14 relative Links einschließlich drei Abschnittsanker und `git diff --check` ohne Befund; keine neuen lokalen Maven-, JavaFX-, Crash- oder Wiederanlauftests. Die KI-Nachweisdatei wird nach dem noch ausstehenden Merge von #28 unter `docs/ai-usage/pl-05-d6-bestandspruefung.md` abgelegt; bis dahin bleibt der bestehende historische Eintrag erhalten.

## 10.11.2026 – PL-02 Albumformulare und Neustart (I-02, Tom, Bezug #15)

- Branch `feature/pl02-albumformulare` (PR #25). Windows 11, Maven 3.9.11 über den Wrapper, Compilerziel 21. `.\mvnw.cmd verify`: **BUILD SUCCESS, 131 Tests, 0 Failures, 0 Errors, 0 Skipped** (beendet 10.11.2026, 17:31:20 Uhr Europe/Berlin); dabei erstmals lokal Jackson 2.21.8 geladen.
- Manuelle Prüfung mit `.\mvnw.cmd javafx:run` nach der Anleitung in [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#pl-02-albumformulare-und-neustart-prüfen-i-02), durchgeführt von Tom: Start mit leerer Übersicht („Noch keine Alben vorhanden.“, „Neues Album …“ aktiv, „Album öffnen“/„Umbenennen …“ ohne Auswahl deaktiviert). Erstellen, Namensanpassung mit „1“-Hinweis, Ablehnung bei auch mit „1“ vergebenem bzw. leerem Namen, Umbenennen und erneuter Start mit wieder angezeigten Alben laut Tom **bestanden**. Damit ist I-02 (Album anlegen → schließen → neu starten → Album wieder angezeigt) manuell nachgewiesen.
- Nicht geprüft: macOS/Linux manuell, Verhalten bei provoziertem Speicherfehler im Fenster (nur im Modelltest), Bildschirmleser.

## 10.11.2026 – CI-Actions aktualisieren (Lennart, Teil von #14)

- Ausgangspunkt `d137446` auf `fix/pl-01-ci-actions`. Ausschließlich `actions/checkout@v7.0.1` und `actions/setup-java@v6.2.0` im Workflow aktualisiert. Java 21/Temurin, Maven-Wrapper, Maven-Cache, Auslöser, Windows/macOS/Ubuntu-Matrix und die drei verpflichtenden Checknamen sind unverändert; durch exakten Vergleich des übrigen Workflow-Inhalts geprüft.
- Kompatibilität anhand der versionierten offiziellen Dokumentation geprüft: [checkout](https://github.com/actions/checkout/blob/v7.0.1/README.md), [setup-java](https://github.com/actions/setup-java/blob/v6.2.0/README.md). Beide verwenden Node 24 (Runner mindestens 2.327.1); die unveränderten Einstellungen `distribution: temurin`, `java-version: '21'` und `cache: maven` werden unterstützt. Die neuen Checkout-Schutzregeln für `pull_request_target`/`workflow_run` betreffen unsere Auslöser nicht.
- Lokal: macOS 26.6.2/aarch64, JetBrains JDK 21.0.8, Maven 3.9.11. `JAVA_HOME` nur pro Prozess gesetzt. Erster `verify`-Versuch scheiterte an doppelten generierten Klassendateien wie `TestDaten 2.class` unter `target`; keine entsprechende Quelldatei vorhanden. `clean verify` benötigte zunächst Zugriff auf den Maven-Cache außerhalb der Sandbox; anschließend erfolgreich mit unveränderten Quellen.
- `./mvnw -B clean verify`, beendet am 10.11.2026 um 13:21:19 Uhr Europe/Berlin: **120 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen; BUILD SUCCESS**. JAR und JaCoCo-Bericht neu erzeugt. `git diff --check` ohne Befund. Keine zusätzlichen Tests, kein GUI-/Performance-Nachweis.
- Der lokale Build führt die Actions nicht aus. Maßgeblich für deren Ausführung sind die drei [GitHub-CI-Checks](https://github.com/tgl234/photo-album-se/actions/workflows/ci.yml) des PR-Heads; Lauf und Ergebnis werden in der PR-Beschreibung verlinkt. Der CI-Punkt in #14 bleibt bis zum Merge offen.

## 10.11.2026 – Zusammenführung PR #13 mit main, lokal vorbereitet

- Ausgangspunkt `2b54eeb` (PR #13), zusammengeführt mit `2f8fde9` (main) in einem separaten Worktree, ohne Commit. Dokumentationskonflikte in AGENTS/AI_USAGE unter Erhalt beider Seiten gelöst; Code und Builddateien stimmen mit diesem main-Stand überein.
- `.\mvnw.cmd -version`, anschließend `.\mvnw.cmd verify` mit prozesslokalem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1`: Oracle JDK **21.0.12.1** (`21.0.12.1+1-LTS-4`), Maven **3.9.11**, Windows 11/10.0 amd64, Compilerziel 21. **BUILD SUCCESS: 120 Tests, 0 Failures, 0 Errors, 0 Skipped**; Dauer 19,105 Sekunden, beendet am 10.11.2026 um 10:03:09 Uhr Europe/Berlin. Im frischen Worktree 37 Anwendungs- und 14 Testquelldateien kompiliert; JAR und JaCoCo-Bericht erzeugt.
- Bestehende Tests einschließlich BildAnzeigeService und echtem JSON-/Datei-Neuladetest ausgeführt. Keine neuen Tests, keine manuellen UI-/Recovery-Prüfungen und keine lokalen macOS-/Linux-Läufe. Die Tests liefen vor den anschließenden reinen Protokollergänzungen in AGENTS/AI_USAGE/TESTING.
- Veröffentlichung des vorbereiteten Merge-Stands und dessen GitHub-CI sind noch offen; dieser lokale Lauf ist kein CI- oder menschlicher Reviewnachweis.

## 09.11.2026 – BildAnzeigeService (Lennart, Bezug #14)

Anwendungsanteil von UC-02/06, FA-01/06 und AK-IMG-01. Ausgangspunkt `214a53e` (gemergter Bildstatus-PR #20). Vorhandene Tests unverändert weiterverwendet.

- **Umgebung:** macOS 26.6.2/aarch64, Maven 3.9.11, JetBrains JDK 21.0.8. `JAVA_HOME` nur für den jeweiligen Maven-Prozess ausgewählt; keine globale Änderung.
- **Ausgeführt:** `./mvnw -v`, anschließend `./mvnw -o verify`, abgeschlossen am 09.11.2026 um 14:42:31 Uhr Europe/Berlin. **BUILD SUCCESS: 120 Tests, 0 Fehler, 0 Fehlschläge, 0 übersprungen**, davon 20 neue Testausführungen. JAR und JaCoCo-Bericht erzeugt; Ergebnisse unter `target/surefire-reports/`, Coverage unter `target/site/jacoco/index.html`.

| Neue Testklasse | Ausführungen | Nachweis |
| --- | ---: | --- |
| `BildAnzeigeTest` | 9 | Alle vier gültigen und widersprüchlichen Status-/Pfadkombinationen sowie nicht erlaubte Nullwerte. |
| `BildAnzeigeServiceTest` | 10 | Alle vier Statuswerte mit unveränderten Metadaten, Pfad nur bei VORHANDEN; unbekannte Foto-/Album-ID, leeres Album, nur gewähltes Album in Importreihenfolge, einmaliges Bestandsladen für die Liste, Weitergabe von Bestandsfehlern. Fake-Ablage ohne Dateien und InMemory-Speicher: null Speicheraufrufe; Kopieren/Verwerfen/vereinfachte Existenzabfrage würden den Test fehlschlagen lassen. |
| `BildAnzeigeIntegrationTest` | 1 | Zwei künstlich erzeugte PNG-Originale und echte Anwendungskopien/JSON unter `@TempDir`; eine Kopie extern entfernt, neue Speicher-/Ablage-/Serviceinstanzen. FEHLT ohne Pfad, zweites Foto VORHANDEN; vollständiger Bestand einschließlich Titel/Beschreibung/Zuordnung unverändert. JSON, zweite Kopie und Originale bleiben bytegleich und behalten ihre Änderungszeit; kein zusätzlicher Speicherrest. |

**Grenzen:** Kein Fensterstart, keine JavaFX-Bilddekodierung, keine NFA-05-Messung und kein manueller Import-/Neustartnachweis. Der Dienst ist noch nicht in die Oberfläche eingebunden, weil deren Übergabepunkt fehlt. Damit ist AK-IMG-01 auf Anwendungsebene geprüft, die sichtbare Platzhalter-/Fehlermeldungsabnahme bleibt mit Niklas offen. [Konkrete Übergabe](docs/BILDANZEIGE.md).

## 09.11.2026 – D6-Bestandsprüfung vor der UI-Anbindung (historischer Prüfstand)

> Dieser Abschnitt einschließlich Teamfragen und geplanter Prüfungen dokumentiert `origin/main` bei `0c941a2`. Die D6-Präzisierungen sind inzwischen in [REQUIREMENTS.md](REQUIREMENTS.md) v2.3 und [docs/DATENVERTRAG.md](docs/DATENVERTRAG.md) auf `main` bei `d137446` enthalten. Bei der Dokumentationspflege am 10.11. wird nur der Diff geprüft; die unten genannten Tests werden dabei nicht erneut ausgeführt.

### Geprüfter Stand und Entscheidung

- Repository-Wurzel `photo-album-se`, Remote `https://github.com/tgl234/photo-album-se`, Arbeitsbranch `feature/pl-05-albumservice` bei `c335a17`; anfangs sauber. `git fetch origin` erfolgreich. Geprüfte Remote-Stände: `origin/main` = `0c941a2`, `origin/docs/d6-ergebniszustaende` = `45a435c`.
- AlbumService-Anbindung und Reviewfix `c335a17` sind im Code von `origin/main` enthalten. Quellcode, Tests und Builddateien sind zum Arbeitsbranch identisch; zwischen den beiden Ständen unterscheidet sich nur `AI_USAGE.md`. Das ist **kein Nachweis des formalen PR-Mergestatus**. Der Status konnte bei dieser Prüfung nicht bestätigt werden; eine Bestätigung wurde bei Niklas angefragt.
- Auf `origin/main`: `REQUIREMENTS.md` weiterhin v2.2; `docs/DATENVERTRAG.md` beschreibt drei Ergebnisse und führt D6 offen. Der dortige Satz „Aufräumen wird beim nächsten Start abgeschlossen“ widerspricht der neuen Teamentscheidung. NFA-02, AK-08.5 und AK-NFA-02.1 unterscheiden Commit und nachgelagerten Bereinigungsfehler noch nicht ausreichend.
- Der separate Remote-Dokumentationsbranch enthält bereits die vier Ergebnisse, Requirements v2.3, den Rollback des gesamten Albums, Journal/Sperre bei ausstehender Bereinigung und den erneuten Versuch beim Start einschließlich weiterbestehender Sperre bei erneutem Fehler. Das UI-Wording lautet dort korrekt „wird beim nächsten Start erneut versucht“. Geändert sind ausschließlich `REQUIREMENTS.md` und `docs/DATENVERTRAG.md`; keine D6-Codeänderungen. Diese Dokumentation ist noch nicht in dem geprüften `origin/main` enthalten. Die im IDE-Kontext offene Datei `../FrameVault_Datenvertrag_v1.0_Abstimmung.md` ist ein älterer Entwurf außerhalb des Repositorys.
- Tatsächlich vorhanden: `AlbumService.alle(): List<Album>`, `fotosVon(AlbumId): List<Photo>`, `erstellen(String)`/`umbenennen(AlbumId, String): NamensErgebnis`; `BestandSpeicher.laden(): Bestand`/`speichern(Bestand): void` mit `SpeicherFehler`; `BildAblage` für Kopieren, Verwerfen und Bildpfade. `NamensErgebnis` beschreibt die Namensanpassung, keine D6-Zustände. Koordinator, Journal, Vier-Ergebnis-Vertrag, abfragbarer Sperrstatus sowie Start-/Vorgangsstatusübergabe fehlen im Code.
- `Main.Start` verdrahtet nur Service, JSON-Speicher und Executor; die Navigation lädt unmittelbar Alben. Vorhandene UI-Aktionen sind Öffnen, Aktualisieren, Zurück und Laden wiederholen. Anlegen, Umbenennen, Import, Textspeichern und Löschen sind noch nicht als UI-Aktionen vorhanden. Ein Sperrstatus wird weder beim Start noch nach Änderungen geliefert.
- **Entscheidung:** Keine abhängige UI-Implementierung, keine eigenen Ergebnisverträge oder Recovery-Logik. `feature/pl-05-speicherstatus` existiert weder lokal noch unter `origin` und wurde wegen fehlender Voraussetzungen nicht angelegt. Branch und Quellcode bleiben unverändert; nur Prüf-/KI-Dokumentation und Projektgedächtnis werden ergänzt. Nach Bereitstellung der Schnittstellen und Bestätigung des PR-Merges den neuen Branch vom dann aktuellen `origin/main` aus beginnen und einen eventuell inzwischen vorhandenen Branch zuerst prüfen.

### Ladefehler und vorhandene Tests

`UNKLARER_ZUSTAND` entsteht aktuell beim Laden, wenn die Haupt-JSON-Datei fehlt, aber `.bak` oder `.tmp` vorhanden ist (`JsonBestandSpeicher.laden`). Er beurteilt keinen Daten-Commit und führt keine Wiederherstellung aus. Die Navigation nennt den Ladevorgang, empfiehlt Schließen und Dateierhalt und verspricht keine Bereinigung. Ein erfolgreicher Lese-Retry entfernt nur den Ladefehler; daraus darf künftig keine Schreibfreigabe abgeleitet werden. Ein vorhandener gültiger Hauptbestand wird gelesen, ohne einen D6-Sperrstatus auszuwerten.

Die bestehenden `AlbumNavigationModellTest`-Testdoubles prüfen vier **Ladefehlerarten**, einschließlich `UNKLARER_ZUSTAND`, mit kontrollierten Executors und Meldungen von höchstens 50 Wörtern. Diese vier Fehlerarten sind nicht die vier D6-Ergebnisse. Bestehende JSON-Tests mit neuen Service-/Navigationsinstanzen sind Neuladentests, keine Crash- oder Prozessneustarttests mit Recovery.

### Tatsächlich ausgeführt

- `.\mvnw.cmd -version` und `.\mvnw.cmd verify` mit ausschließlich prozesslokalem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1`. Oracle **21.0.12.1** (`21.0.12.1+1-LTS-4`), Maven **3.9.11**, Windows 11/10.0 amd64, Compilerziel 21.
- Ein erster Verify-Versuch scheiterte vor Testbeginn am Maven-Cache; der vollständige Wiederholungslauf ergab **BUILD SUCCESS**, **96 Tests, 0 Failures, 0 Errors, 0 Skipped**, **21,559 Sekunden**, beendet am **09.11.2026, 12:00 Uhr Europe/Berlin**. Vorhandene Klassen waren aktuell und wurden nicht neu kompiliert. Surefire-Ergebnisse unter `target/surefire-reports/`, JaCoCo unter `target/site/jacoco/index.html`.
- Keine neuen Tests oder Testdoubles hinzugefügt. Insbesondere keine D6-Sperrtests, Crash-, Wiederanlauf-, manuellen JavaFX-, macOS- oder CI-Tests durchgeführt. Vier-Ergebnis-Anzeige und erneuter Bereinigungsfehler beim Start bleiben bis zu den Anwendungsschnittstellen **nicht ausführbar**.

### Vorbereitete Prüffolge nach Bereitstellung der Schnittstellen – nicht ausgeführt

Die folgenden Fälle sind eine Arbeitsliste für kontrollierte UI-Testdoubles der tatsächlichen Anwendungsschnittstelle und anschließend für die manuelle Sicht-/Bedienprüfung. Sie definieren keine eigenen Java-Verträge. Die Anwendungsschicht entscheidet über die Schreibfreigabe; weder erfolgreicher Lese-Retry noch Ergebnisanzeige dürfen eine Sperre selbständig aufheben.

| Fall | Erwartete UI-Anzeige und Wirkung |
| --- | --- |
| Startstatus noch ausstehend | Alle dann vorhandenen schreibenden Aktionen bleiben gesperrt, bis die Anwendungsschicht ausdrücklich freigibt. Fensterschließen bleibt möglich. |
| Übernommen – abgeschlossen | Vorgangsbezogener Erfolg; eine Löschung erst jetzt als abgeschlossen anzeigen. Weitere Änderungen nur bei ausdrücklicher Schreibfreigabe. |
| Übernommen – Bereinigung ausstehend | Übernommenen Bestand anzeigen, ausstehende Bereinigung klar benennen; Text enthält „wird beim nächsten Start erneut versucht“. Keine abgeschlossene Löschung behaupten; alle Schreibaktionen gesperrt, Schließen möglich. |
| Nicht übernommen | Vorgang und Grund nennen; alter Bestand nach Aussage der Anwendungsschicht erhalten/wiederhergestellt. Keine Erfolgsmeldung und keine aus dem Ergebnis abgeleitete Entsperrung. |
| Wiederherstellung erforderlich | Unklaren Zustand bzw. unvollständigen Rollback anzeigen, sämtliche Schreibaktionen sperren; Schließen bleibt möglich. |
| Erneuter Start, Bereinigung scheitert wieder | Neue UI-/Anwendungs-Testdouble-Instanz liefert weiterhin gesperrten Startstatus. Kein Moment mit verfügbaren Schreibaktionen, kein Abschlussversprechen; Sperre bleibt auch nach erfolgreichem Lesen bestehen. |
| Ausdrückliche Freigabe nach abgeschlossener Bereinigung | Erst das entsprechende Anwendungssignal aktiviert die Schreibaktionen. Laden, Navigation und verspätete Antworten dürfen dies nicht vorwegnehmen. |

Für jeden Fall alle vorhandenen Schreibwege einschließlich Tastatur und bereits geöffneter Formulare prüfen (Anlegen, Umbenennen, Import, Fototexte, Löschung, soweit dann integriert). Im gesperrten Zustand darf kein Schreibaufruf beim Double ankommen. Bei Fehlermeldungen gesamten sichtbaren Meldungstext einschließlich Vorgang und Grund nach NFA-01 auf höchstens 50 durch Leerraum getrennte Wörter prüfen. Albumrollback und Journal-/Recovery-Dateien werden durch die Tests der zuständigen Anwendungsschicht nachgewiesen, nicht durch UI-Doubles.

**Schon mit dem jetzigen Code manuell prüfbar, hier nicht ausgeführt:** JDK 21 wählen und nach [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#leeren-bestand-und-ladefehler-getrennt-prüfen) einen eigenen Testordner unter `target` über `framevault.home` verwenden. Leer starten und schließen. In einem weiteren separaten Testordner nur `framevault-data.json.tmp`, keine Hauptdatei, anlegen und starten. Erwartet: Ladefehler mit Schließen-/Dateierhalt-Hinweis statt leerem Bestand; „Erneut versuchen“ zeigt bei unveränderten Dateien denselben Fehler. Fenster schließen und erneut starten: weiterhin Ladefehler. Dateien bleiben erhalten. Dies prüft ausschließlich den bestehenden Ladepfad, keine Bereinigung oder Recovery. Niemals den regulären Benutzerbestand für diese Fehlerpräparation verwenden.

### Damals vorbereitete Rückfragen für das Team – nicht versendet

- **Tom/Robin:** Welcher PR integriert `docs/d6-ergebniszustaende` (`45a435c`) in `main`? Dort sind die Präzisierungen bereits vorhanden; keine parallele Fassung anlegen.
- **Tom/Robin/Lennart:** Welche verbindlichen Java-Typen und Methoden liefern die vier Vorgangsergebnisse, den Fehlergrund und den abfragbaren Bearbeitungsstatus? Wie bleibt ein Ladefehler einschließlich `UNKLARER_ZUSTAND` davon unterscheidbar?
- **Lennart:** Wie erhält die UI vor Freigabe schreibender Aktionen den abgeschlossenen Startcheck und nach jedem Vorgang den aktuellen Sperrstatus? Welches ausdrückliche Signal erlaubt das Entsperren, und welche Schnittstelle können kontrollierte Testdoubles für die vier Ergebnisse und wiederholt scheiternde Startbereinigung implementieren?
- **Tom:** Sobald die Formulare eingebunden werden, welche vorhandenen Schreibaktionen und offenen Dialoge müssen an dieselbe Freigabe gebunden werden? Aktuell gibt es keine schreibenden UI-Aktionen.

#### Heutiger Stand zu diesen Fragen – 12.11.2026

Abgleich mit main `1ee5452`; die Fragen darüber bleiben als historische Momentaufnahme vom 09.11. erhalten.

- **Dokumentation geklärt:** [PR #12](https://github.com/tgl234/photo-album-se/pull/12) integriert die D6-Präzisierungen aus `docs/d6-ergebniszustaende`. Die vier Ergebnisse, Journal-/Sperrerhalt und erneuter Bereinigungsversuch stehen in [REQUIREMENTS.md](REQUIREMENTS.md) v2.3 und [docs/DATENVERTRAG.md](docs/DATENVERTRAG.md). Diese Integrationsfrage ist nicht mehr offen.
- **Java-Vertrag vorhanden:** [PR #24](https://github.com/tgl234/photo-album-se/pull/24) liefert [AenderungsErgebnis](src/main/java/de/dhbw/framevault/application/AenderungsErgebnis.java) mit `Abgeschlossen`, `BereinigungAusstehend`, `NichtUebernommen` und `WiederherstellungErforderlich` sowie [StartZustand](src/main/java/de/dhbw/framevault/application/StartZustand.java). [Aenderungskoordinator](src/main/java/de/dhbw/framevault/application/Aenderungskoordinator.java) bietet `beimStartPruefen()` und `ausfuehren(...)`; nur `StartZustand.BEREIT` erlaubt über `aenderungenErlaubt()` weitere Änderungen. `sperrtWeitereAenderungen()` beschreibt die Sperrwirkung eines Änderungsergebnisses. `SpeicherFehler` beim anfänglichen Bestandsladen bleibt davon fachlich getrennt.
- **Formulare vorhanden, Sperranbindung offen:** Seit [PR #25](https://github.com/tgl234/photo-album-se/pull/25) gibt es „Neues Album …“ und „Umbenennen …“. [AlbumFormularModell](src/main/java/de/dhbw/framevault/ui/AlbumFormularModell.java) ruft weiterhin direkt `AlbumService.erstellen` beziehungsweise `umbenennen` auf; [AlbumService](src/main/java/de/dhbw/framevault/application/AlbumService.java) speichert direkt und ist noch nicht an die D6-Sperre gebunden. Die frühere Aussage „keine schreibenden UI-Aktionen“ gilt deshalb nur für den 09.11.
- **Verbleibende Folgearbeit:** Der Vertrag und ein [InMemoryAenderungskoordinator](src/main/java/de/dhbw/framevault/infrastructure/InMemoryAenderungskoordinator.java) für kontrollierte Testdoubles sind vorhanden; das ist keine produktive Journal-/Recovery-Implementierung. Nach Robins Dateikoordinator werden der durchgängige Schreibweg sowie Start-/Vorgangsstatus und die Sperrwirkung auf Formulare einschließlich offener Dialoge angebunden. Die vorbereitete D6-Prüfliste wurde hier nicht ausgeführt; erfolgreicher Lese-Retry ist weiterhin keine Schreibfreigabe.

## 09.11.2026 – Toms Review: Ordnerprüfung und Fehlermeldungen

- Ausgangspunkt `9ef41df` auf `feature/pl-05-albumservice`; Repository-Wurzel und Branch geprüft, Arbeitsverzeichnis anfangs sauber. Kein Commit oder Push in diesem Schritt.
- `.\mvnw.cmd -version` und `.\mvnw.cmd verify` mit temporärem `JAVA_HOME=C:\Program Files\Java\jdk-21.0.12.1`: Maven 3.9.11, Oracle Java **21.0.12.1** (`21.0.12.1+1-LTS-4`), Windows 11/10.0 amd64, Compilerziel 21. **BUILD SUCCESS**, 09.11.2026, 08:50 Uhr Europe/Berlin; **96 Tests, 0 Failures, 0 Errors, 0 Skipped**, 21,507 Sekunden. JAR und JaCoCo-Bericht erzeugt; Einzelresultate in `target/surefire-reports/`.
- `JsonBestandSpeicherTest`: **15 Tests**. Bestehende Erststart- und gültige-Ladedaten-Tests weiterverwendet. Datei am Datenordner oder an einem Vorfahren: konkreter Hinweis und unverändertes `NICHT_LESBAR`; echte Leseablehnung (Verzeichnis an Stelle der JSON-Datei): weiterhin allgemeiner Lesefehler. Fehlerhafte JSON-Daten, JSON `null`, unbekannte Version und alleinige `.bak`/`.tmp` bleiben Fehler; zusätzliche Anlegeversuche über `AlbumService` überschreiben diese Bestände nicht. Sämtliche Dateisystemfälle verwenden `@TempDir`.
- `AlbumNavigationModellTest`: **21 Tests**. Konkreter Ordnerkonflikt über echten Speicher bis zur UI geprüft; beschädigte/unklare Daten jeweils in Übersicht und Fotoansicht mit Schließen-/Dateierhalt-Hinweis; unerwarteter Fehler mit „Erneut versuchen“ und bedingtem Neustart. Vollständige betroffene Meldungen auf höchstens 50 Wörter geprüft; technische Ausnahmeinhalte bleiben verborgen. Insgesamt fünf zusätzliche Testausführungen gegenüber dem vorherigen Stand, außerdem bestehende Assertions erweitert.
- `git diff --check` ohne Fehler. Die alten Team-Verweise sind im Produktionscode entfernt. Keine neue Reparatur-/Recovery-Funktion; bestehende Fehlercodes behalten ihre Bedeutung. `SpeicherFehler.OrdnerpfadBelegt` konkretisiert `NICHT_LESBAR` mit festem Nutzertext, ohne neue Fehlerart.
- **Manuell offen:** Sichtprüfung der geänderten Hinweise im JavaFX-Fenster (Datei statt Ordner, beschädigtes JSON, alleinige Sicherungs-/Temporärdatei, Wiederholen). In diesem Schritt kein Fensterstart, keine ACL-/Berechtigungsänderung und kein macOS-/CI-Lauf. Der Starttest vom 07.11. ist kein Nachweis dieser neuen Texte.

## 07.11.2026 – Anbindung an AlbumService und JSON-Bestand

**Branch:** `feature/pl-05-albumservice`, Ausgangspunkt nach `git fetch origin`: `52d8b65` = `origin/main`. Keine vorhandenen Codeänderungen; die unversionierte Datei `icht und Navigation mit Testqq` (723 Byte, ausschließlich Git-Diffstat mit ANSI-Farbcodes) wurde wie beauftragt gelöscht. Nach seiner manuellen Prüfung hat Niklas Commit und Push ausdrücklich beauftragt; den PR mit Lennart als Reviewer erstellt Niklas selbst.

### Tatsächliche Umgebung und Build

- Windows 11, OS-Version 10.0, amd64.
- Vor der Nachinstallation: `.\mvnw.cmd -version` meldete Maven 3.9.11, Oracle JDK 25, Runtime `C:\Program Files\Java\jdk-25`; `java -version`: `25+37-LTS-3491`. `JAVA_HOME` war nicht gesetzt. Compilerziel Java 21 (`release 21`) allein belegt keinen Lauf mit JDK 21.
- JDK 21 war zunächst nicht auffindbar. Niklas bestätigte anschließend, dass nur JDK 25 installiert gewesen war, und installierte JDK 21 selbst nach. Für den erneuten Build wurde `JAVA_HOME` nur im ausführenden Prozess auf `C:\Program Files\Java\jdk-21.0.12.1` gesetzt; keine dauerhafte Umgebungskonfiguration durch den Agenten verändert.
- Erster `.\mvnw.cmd verify`-Versuch scheiterte vor dem Build am nicht zugänglichen Sandbox-Cache `C:\.m2\repository`. Mit vorhandenem Benutzer-Cache folgte ein Test-Compilefehler: ein neuer UI-Test griff auf eine paketinterne Infrastrukturkonstante zu. Der Test verwendet nun den dokumentierten Dateinamen; die Produktions-API blieb unverändert.
- Erster erfolgreicher `.\mvnw.cmd verify` am 07.11.2026, 09:44 Uhr (Europe/Berlin), unter JDK 25: **BUILD SUCCESS**, **91 Tests, 0 Failures, 0 Errors, 0 Skipped**. Laufzeit laut Maven 13,059 Sekunden.
- **JDK-21-Nachweis, 07.11.2026, 10:05 Uhr (Europe/Berlin):** `java -version` und `javac -version` aus dem ausgewählten JDK bestätigen Oracle **21.0.12.1**, Runtime-Build **21.0.12.1+1-LTS-4**. `.\mvnw.cmd -version` bestätigt Maven 3.9.11 mit genau diesem JDK-Pfad. Nach Prüfung des Buildordners und des leeren UI-Testordners lief `.\mvnw.cmd clean`, anschließend `.\mvnw.cmd verify`: **BUILD SUCCESS**, **91 Tests, 0 Failures, 0 Errors, 0 Skipped**, 12,179 Sekunden für `verify`. Alle 34 Anwendungs- und 11 Testquelldateien wurden mit `javac release 21` neu kompiliert; JAR und JaCoCo-Bericht neu erzeugt. Bericht: `target/site/jacoco/index.html`, Einzelresultate: `target/surefire-reports/`. Keine Anwendungsquelltexte für diesen Nachweis geändert.
- Warnungen aus Maven/JavaFX zu `sun.misc.Unsafe` und beim Fensterstart zu Native Access unter JDK 25; kein Buildfehler. Keine neue Abhängigkeit aufgenommen.

### Automatisierte Nachweise

| Bereich | Ausführungen | Geprüft |
| --- | ---: | --- |
| Bestehende Domänen-, Anwendungs- und Infrastrukturtests | 70 | Vorhandene Regressionen einschließlich AlbumService und echtem JSON-Neuladen weiterverwendet. |
| `AlbumNavigationModellTest` (neu) | 17 | Übersicht über echten Service; Fotoeinträge nur zur gewählten ID und in Importreihenfolge; Rückkehr nach Umbenennung/Listenverschiebung; entfallene Auswahl; leeres Album ohne alte Fotos. |
| Darin: Fehler und Nebenläufigkeit | in obigen 17 enthalten | Vier Speicherfehlerarten und unerwarteter Fehler mit verständlichen Texten ohne technische Ausnahmeinhalte, jeweils höchstens 50 Wörter; Foto-/Übersichts-Retry; verspätete Antwort nach Zurück/Schließen verworfen; blockierender Speicher lässt separaten UI-Executor weiterarbeiten, Ergebnis wird auf diesem übernommen. |
| Darin: echte JSON-Integration | in obigen 17 enthalten | Album über `AlbumService.erstellen` in temporärem Ordner gespeichert, neue Service-/Speicher-/Navigationsinstanzen zeigen Album-ID und gespeicherte Fotometadaten; beschädigtes JSON wird als Fehler gemeldet und bleibt unverändert. Kein JavaFX-Neustart und kein Bildimportnachweis. |
| `JsonBestandSpeicherTest` (ergänzt) | 4 neu, 14 insgesamt | Fehlender Datenordner bleibt leer und wird nicht angelegt; Datei statt Ordner ergibt Lesefehler; JSON `null` ergibt beschädigten Bestand; alleinige `.tmp` ergibt unklaren Zustand. Testdateien bleiben erhalten, wo das geprüft wird. |

Die Modelltests verwenden kontrollierte Executors sowie für den Blockierfall echte Threads mit Latches. Es wurde kein JavaFX-Toolkit-Test hinzugefügt. Der Nachweis betrifft die asynchrone Zustandsführung, nicht die Vorschauleistung nach NFA-05.

### Ausgeführter Fensterstart und Grenzen

Die App wurde mit `.\mvnw.cmd javafx:run` und `framevault.home` im getrennten, anfangs leeren Ordner `target/pl05-ui-smoke-20261107` gestartet (Weitergabe über `JAVA_TOOL_OPTIONS`). Der Accessibility-Baum meldete „Albumübersicht“, „Noch keine Alben vorhanden.“, deaktiviertes „Album öffnen“ und aktives „Aktualisieren“. Der Testordner blieb leer; keine Beispieldaten wurden erzeugt.

**Keine bestandene visuelle oder Klickprüfung:** Die Screenshot-Erfassung lieferte kein verlässlich dem FrameVault-Fenster zugeordnetes Bild. Aktivierung meldete `failed to activate captured window`; nach erneuter Fensterabfrage meldete der Wiederholungsversuch `user input was detected in this window; call get_window_state before continuing`. Danach nur Zustand gelesen, keine Klicks ausgeführt. Der eigene Startprozess wurde beendet; anschließend war kein Java-Prozess mehr vorhanden. Fehleranzeige im Fenster, Maus-/Tastaturnavigation und Fenstergrößenprüfung bleiben offen.

### Manuelle Prüffolge und offene Abnahme

**Rückmeldung von Niklas am 07.11.2026:** Nach der Anleitung mit explizitem JDK-21-`JAVA_HOME` und `.\mvnw.cmd javafx:run` meldet Niklas: „Der test hat funktioniert.“ Damit ist der manuelle Starttest unter JDK 21 durch Niklas bestätigt. Einzelne Klick-, Fehler- oder Neustartszenarien wurden in dieser Rückmeldung nicht gesondert benannt und werden deshalb nicht pauschal als bestanden markiert.

Die konkrete Schrittfolge mit erwarteten Ergebnissen und getrenntem Fehler-Testordner steht in [docs/ENTWICKLUNG.md](docs/ENTWICKLUNG.md#pl-05-navigation-im-fenster-prüfen). Über den bestätigten Starttest hinaus bleiben die dortigen Einzelszenarien **manuell offen**. Der historische 06.11.-Test unten ersetzt diese Prüfung nicht.

- **Tom / I-02:** Erstellen-/Umbenennen-Service vorhanden, aber noch kein Albumformular im aktuellen Branch. Der manuelle Ablauf „Album mit der Anwendungsfunktion anlegen → schließen → neu starten → wieder anzeigen“ ist deshalb **blockiert bis zur Formularintegration**. Automatischer Service-/JSON-Nachweis bestanden; kein manueller Neustarterfolg behauptet.
- **Robin/Joseph:** Fotometadaten sind verfügbar. Für spätere Bildvorschauen/Fotoöffnung fehlt der Anwendungszugriff auf die verwaltete Bildkopie über `PhotoId`; `BildAblage` arbeitet derzeit mit `BildPfad`. Import und Textänderungsdienste sind noch nicht eingebunden.
- D6/Löschen/Recovery, echte Bilddarstellung/fehlende-Kopie-Platzhalter, NFA-05, vollständige Bedienprüfung unter JDK 21, macOS, menschliches Review und CI dieses Änderungsstands bleiben offen. Der lokale Build-/Testnachweis und der von Niklas bestätigte Starttest unter JDK 21 sind erbracht.

## Historischer Nachweis – 06.11.2026, Navigation mit Beispieldaten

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

Niklas hat die Anwendung mit `.\mvnw.cmd javafx:run` gestartet und die damalige Prüffolge im JavaFX-Fenster durchgeführt (die aktuelle Entwicklungsdokumentation beschreibt inzwischen die Service-Anbindung).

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
