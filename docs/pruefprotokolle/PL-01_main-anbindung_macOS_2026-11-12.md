# PL-01 – Main-Anbindung, macOS, 12.11.2026

Teil von #14 · Branch `feature/pl-01-main-bildanzeige` · Basis `331e83855fecc2531d71f14b2ced9eba4adfdd31` plus lokaler Main-Diff und neue Regression. Keine Veröffentlichung durch diesen Arbeitschat.

## Umgebung und Testbestand

macOS **26.6.2** (Build 25G83), arm64; JetBrains JBR/JDK **21.0.8**, Maven **3.9.11**, JavaFX **21.0.6**. JAVA_HOME ausschließlich prozesslokal: `/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home`.

Isolierter Datenordner im Worktree: `target/main-anbindung/synthetisch/daten`; künstliche externe Originale daneben unter `synthetisch/externe-originale`. Zwei selbst erzeugte PNG-Schachbrettbilder (600 × 320), getrennte verwaltete Kopien unter `daten/images/`, Titel „Testfoto 1/2“, Beschreibung „Unveraenderte Beschreibung 1/2“. Album „AK-IMG-01 Main-Test“, Album-ID `45d1fb53-d8e6-49d9-9c66-93ed4f4f445f` (siehe lokale Bestandsdatei für maßgebliche IDs). Kein Importablauf und keine automatischen Beispieldaten im Produktionscode.

Vorbereitung und Fehlerauslösung erfolgen ausschließlich im lokalen Helfer `target/main-anbindung/pruefung.py`: `vorbereiten`, `fehlt`, `defekt`, `pruefen`, `start`. Er erzeugt PNG/JSON mit Python-Standardbibliothek; JSON wird anschließend vom tatsächlichen Anwendungsspeicher eingelesen. Testbestand, Helfer, Hash-/Zeitbaseline und Rohlogs bleiben lokale, nicht versionierte Prüfarbeitsdateien unter `target/main-anbindung/`; `clean` entfernt sie.

## Automatisiert ausgeführt

```sh
JAVA_HOME='/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home' \
  ./mvnw -B verify -Dframevault.javafxTests=true -DreuseForks=false
```

- Erster Sandbox-Lauf: **BUILD FAILURE**. JavaFX konnte `.openjfx/cache/.../.lock` nicht öffnen; zusätzlich native Test-JVM-Abbrüche (Exit 134) bei Bildanalyse/Importintegration. Dies ist kein bestandener Lauf. Rohlog `verify.log`.
- Vollständiger Desktoplauf außerhalb dieser Sandbox-Beschränkung: **285 Tests, 0 Fehler/Fehlschläge/übersprungen**, **16,371 s**, Ende **11:26:43 Europe/Berlin**. Rohlog `verify-desktop.log`.
- Abschließender vollständiger Lauf nach Ergänzung von `MainJavaFxTest`: **286 Tests, 0 Fehler/Fehlschläge/übersprungen**, **18,862 s**, Ende **11:30:58 Europe/Berlin**. Rohlog `verify-final.log`; Surefire unter `target/surefire-reports/`, JaCoCo unter `target/site/jacoco/`.

Enthalten sind sieben vorhandene Formular-/Galeriefensterprüfungen und eine neue Main-Fensterprüfung. Die neue Regression ruft `Main.Start.init/start/stop` mit isoliertem JSON-/Kopienbestand auf, öffnet Album und Foto, prüft das dekodierte Bild (Maße/Pixelzugriff), Titel/Beschreibung, unveränderte JSON-/Bildbytes und das Ende des `framevault-laden`-Threads. Sie startet keine zweite JVM der Anwendung und ersetzt den folgenden echten Prozessneustart nicht. Die vorhandenen Modellfälle decken alle vier Bildstatuswerte und verspätete Antworten ab. Bekannte JavaFX-Klassenpfadwarnung; getrennte Test-Forks beibehalten. Keine Tests deaktiviert und keine Produktionskorrektur aufgrund des Sandbox-Fehllaufs.

## Drei echte Main-Starts und Nutzer-Sichtbestätigungen

Jeweils `./mvnw -B javafx:run` mit obigem JAVA_HOME und prozesslokalem `JAVA_TOOL_OPTIONS=-Dframevault.home="<isolierter Datenordner>"`. Damit läuft der tatsächliche `Main.main` → `Application.launch(Main.Start.class)`-Startpfad. Nach jedem Fall hat Lennart das Fenster geschlossen; alle drei Maven-Prozesse endeten mit **BUILD SUCCESS / Exit 0**.

| Fall | Aktion und Ergebnis laut Lennart | Prozessende |
| --- | --- | --- |
| Beide Kopien vorhanden | Beide farbigen Bilder mit Titeln und Beschreibungen in Galerie und Einzelansicht sichtbar; App geschlossen. | 11:28:25 Europe/Berlin |
| Fehlende Kopie nach Neustart | Bei geschlossener App nur die erste Anwendungskopie entfernt; Start mit demselben JSON. In Galerie und Einzelansicht Platzhalter „Die Bilddatei fehlt. Der Eintrag bleibt erhalten.“; beide Texte erhalten, zweites Bild sichtbar; App geschlossen. | 11:29:12 Europe/Berlin |
| Dekodierfehler nach erneutem Neustart | Erste Kopie als reguläre Datei mit künstlichem Nichtbildinhalt angelegt. Beide Ansichten zeigen „Die Bilddatei kann nicht geladen werden. Der Eintrag bleibt erhalten.“; Texte und zweites Bild erhalten; App geschlossen. | 11:29:43 Europe/Berlin |

Rohlogs: `main-vorhanden.log`, `main-fehlt.log`, `main-defekt.log`. Die CUA-Fensterautomation konnte das Java-Fenster nicht als App erfassen. **Keine selbst beobachtete Screenshot-/Klickprüfung durch den Agenten.** Die sichtbaren Ergebnisse beruhen auf drei ausdrücklichen Nutzerbestätigungen in diesem Chat, getrennt von den automatisierten JavaFX-Assertions.

## Daten- und Originalerhalt

Vor den Starts, nach den Fehlerpräparationen und nach dem letzten Schließen prüft der lokale Helfer SHA-256 und Änderungszeit gegen `baseline.json`. **JSON, zweite Anwendungskopie und beide externen Originale unverändert.** Damit sind auch Foto-IDs, Albumzuordnung, Titel und Beschreibung im gespeicherten JSON unverändert; die erste Kopie wurde ausschließlich durch die Testvorbereitung entfernt/ersetzt.

- JSON-SHA-256: `136a56e3dc186178c0161bbfebe9dfb4e67200ae6689976631ed23ec54fa6c86`.
- Original 1: `ce6d0746ffa6cb878dea2db99a1194ac7f4df387b6b972483f64a29d566a0e25`.
- Original 2 und Kontrollkopie: `1ad5a32565d2739b8a76143d582603cdcc891fe358356a3f260224a56ea3749c`.

Kontrollen: `kontrolle-fehlt.log`, `kontrolle-defekt.log`, `kontrolle-abschluss.log`. Der lokale Bestand bleibt im letzten Dekodierfehlerzustand erhalten; reguläre Benutzerdaten wurden nicht verwendet.

## Grenzen

AK-IMG-01 auf diesem Mac mit künstlichen Daten einschließlich echtem Neustart und Nutzer-Sichtbestätigung geprüft. Kein frischer Windows-/Linux-Main-Nachweis, kein manuelles Formular-Anlegen/Umbenennen mit Neustart in diesem Paket (bestehende Formular-/Galerietests liefen), keine manuelle Stressprüfung schneller Wechsel, keine Performance-/NFA-05-, Recovery- oder vollständige Importabnahme. Fremdes Review und CI des späteren PR-Heads folgen im Koordinationschat. Issue #14 bleibt offen.
