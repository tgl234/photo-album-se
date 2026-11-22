# NFA-05 – gemeinsamer Bildbestand und Messwerkzeug

Stand: 17.11.2026 · Teil von #14 · Grundlage: REQUIREMENTS.md v2.3, UD-16/23, NFA-05 und AK-NFA-05.1.

## Abstimmung und aktueller Umfang

Laut der am 16.11. von Lennart weitergegebenen Antwort übernimmt **Niklas Kachelgalerie und Windows-Abgleich**, Lennart **gemeinsamen Bildbestand, Messwerkzeug und Mac-Messung**. „30 sichtbar“ heißt: **die ersten 30 Bilder nach Importposition vollständig, gleichzeitig und ohne Scrollen im sichtbaren Galeriebereich**. Platzhalter und nur vorgeladene Bilder zählen nicht.

**Seit der Teamabstimmung vom 16.11.2026 sind 1280 × 800 logische JavaFX-Szenenpixel die bestätigte gemeinsame Messreferenz**, einschließlich Bedienung und Innenabständen, ohne OS-Fensterrahmen. Die ersten 30 Bilder müssen gleichzeitig vollständig ohne Scrollen sichtbar sein. Niklas hat diese Referenz im Review von #32 bestätigt; #33 setzt sechs Spalten und fünf Reihen dafür um. Referenzrechner, native Auflösung/Skalierung, Energiebedingungen und gemeinsamer Funktionscommit sind gesondert festzulegen. Der Grenzwert aus REQUIREMENTS bleibt unverändert: mindestens 9 von 10 Läufen innerhalb von 2.000 ms.

Die Kachelgalerie aus **#33 ist seit dem Merge `ddad2838adaa10fc02272d8da3a7905b24926197` vom 16.11.2026 in main enthalten** und beim Nachzug in den bestehenden #32-Branch übernommen. Der damalige Werkzeugstand `45f0895` und seine Diagnose der alten vertikalen Liste (maximal fünf sichtbare Bilder) bleiben historische Nachweise; daraus folgt kein aktueller Kachel-Messwert. Das Werkzeugpaket selbst ändert keinen Produktionscode gegenüber diesem main. Messcode liegt ausschließlich unter `src/test/java/de/dhbw/framevault/performance/`; keine zusätzlichen Bibliotheken, Maven-Plugins oder Beispieldaten im Produktionsstart. Der damalige Dokumentationsnachzug umfasste keine produktive Koordinatoranbindung und keine neue Messung. Seit #35 ist der Koordinator im Main-Start angebunden; die folgende Werkzeugkorrektur berücksichtigt dessen Betriebsdatei, ohne Produktionscode oder Messgrenze zu ändern.

## Gemeinsamer Bestand v2

- Ein Album mit **1.000 eindeutigen Fotos**, abwechselnd **500 JPEG / 500 PNG**; auch die ersten 30 sind gleichmäßig gemischt.
- **1920 × 1080 bzw. 1080 × 1920 Pixel**, deterministische farbige Muster mit vier großen Messmarken pro Bild. Keine persönlichen Bilder; keine winzigen Vorschaudateien als Originalersatz.
- Stabile Album-/Foto-IDs, Importpositionen und Zeitwerte; Titel und Beschreibung pro Foto. Externe künstliche Originale unter `originale/`, verwaltete Anwendungskopien und echte JSON-Datei unter `daten/`.
- `manifest.json` enthält Version, Anzahl, Album-ID und Größe/SHA-256 jeder Original-, Kopien- und JSON-Datei. Prüfung erkennt geänderte/fehlende/zusätzliche Dateien, widersprüchliche Metadaten, unsichere Pfade und Symlinks innerhalb des Bestands. Vorhandene Ausgabeordner werden nicht überschrieben.
- Für beide Plattformen **dasselbe ZIP übertragen**, nicht unabhängig neu erzeugen: ImageIO-Encoder können sich zwischen JDKs unterscheiden. ZIP und Manifest jeweils anhand ihrer SHA-256-Werte abgleichen. Der Testbestand ist eine dokumentierte synthetische Last, kein Beweis für jede denkbare Bildsammlung.

Erzeugtes gemeinsames Artefakt vom 16.11.2026:

| Artefakt | SHA-256 |
| --- | --- |
| `target/nfa05-bestand-v2.zip` (109,19 MiB) | `553b200fffda20737d89b6857e7b8f0b5eb546024e0a2b88824567366c5502bf` |
| `manifest.json` aus diesem Archiv | `e756cda90c04331709f384bcf8509f7b262e259d4fb5e01ac4ef9d8aa71e1eaf` |

Die Binärdaten werden nicht in Git eingecheckt und wurden nicht extern hochgeladen/versandt. `clean` entfernt Dateien unter `target/`; das gemeinsame Archiv vorher separat sichern. Die Prüfsumme liegt zusätzlich in `target/nfa05-bestand-v2.zip.sha256`.

## Isolierte Laufbestände und Betriebsdatei seit #35

`Main.Start.init()` prüft seit #35 den produktiven Dateikoordinator und erzeugt dabei `daten/framevault.lock`. Diese Betriebsdatei gehört nicht zum gemeinsamen v2-Archiv. Die **strenge Prüfung des Ausgangsbestands** (`pruefen`, Erzeugung, Archivierung) bleibt unverändert: auch eine zusätzliche leere Sperrdatei wird dort abgelehnt. Einen bereits früher direkt gestarteten, dadurch veränderten entpackten Bestand separat erhalten und das gemeinsame ZIP in einen neuen Ausgangsordner entpacken; keine automatische Bereinigung vorhandener Daten.

Vor **jeder** Mess-JVM legt der Elternprozess unter dem neuen Serienordner `bestand-1/` bis `bestand-10/` an (`probe`: nur `bestand-1/`). Es sind getrennte Dateien mit demselben Manifest und denselben Inhalten, keine Hardlinks. Quelle und Ziel dürfen sich nicht überlappen; vorhandene Ziele werden nicht überschrieben. Nur diese frisch streng geprüfte Laufkopie wird an den unveränderten Main-Launcher übergeben. Kopieren und Hashprüfung liegen vor der Öffnungsaktion und außerhalb der Zeitmessung; der Kindprozess lädt weiterhin keine Bilder vor.

Nach beendeter JVM wird jede Laufkopie vollständig nachkontrolliert. **Einzige zusätzliche zulässige Datei ist exakt `daten/framevault.lock`, regulär, ohne Symlink und mit Länge null.** Eine fehlende Sperrdatei allein belegt weder Erfolg noch Fehler des Main-Starts; Zeit-/Sicht-/Prozessstatus bleiben gesondert erforderlich. Nichtleere Sperrdateien, Sperrverzeichnisse, Journale, temporäre Recovery-Dateien und andere Zusatzdateien sind keine zulässigen Ausnahmen. Alle Original-, Bildkopien- und JSON-Hashes sowie der zu Serienbeginn festgehaltene Manifest-Hash müssen unverändert sein. Der gemeinsame Ausgangsbestand wird abschließend erneut streng geprüft. Kein bestehender Laufbestand wird gelöscht oder bereinigt, um eine fehlgeschlagene Nachkontrolle nachträglich erfolgreich zu machen.

`serie.json` ergänzt pro Lauf `laufbestand`, `laufbestandUnveraendert` und gegebenenfalls `bestandsfehler`. Auf Serienebene stehen `ausgangsbestandUnveraendert`, `laufbestaendeUnveraendert` und das bestehende `bestandUnveraendert` als gemeinsame Bedingung. Bereits eine ungültige Laufkopie macht die gesamte Serie ungültig; ein solcher Lauf zählt auch bei rechtzeitig gemeldetem Bildschirminhalt nicht als bestanden. `nfa05Erfuellt` benötigt weiterhin zehn Läufe und mindestens neun rechtzeitige Sichtbestätigungen sowie sämtliche Integritätsbedingungen.

Die Laufkopien bleiben mit Logs/JSON/PNGs erhalten und benötigen für zehn Läufe zusätzlich etwa **3,03 GiB** (v2-Dateiinhalte: 325.563.469 Byte je Lauf). Kopieren und Hashprüfung können den OS-Dateicache erwärmen. Kein OS-Cache-Reset wird behauptet: „Cold Cache“ bezeichnet weiterhin ausschließlich fehlende Vorschauen im Anwendungsspeicher. Alte Vorabwerte bleiben historische Werte mit ihrem damaligen Werkzeugstand; neue Plattformserien müssen denselben korrigierten Werkzeug-/Funktionscommit verwenden. Dieses Paket führt weder eine neue Bildschirmkalibrierung noch Phasendiagnose oder formale Messserie aus.

## Aufrufe für beide Plattformen

JDK 21 prozess-/sitzungsbezogen auswählen. macOS: `JAVA_HOME='/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home'` vor den jeweiligen Befehl setzen. Unter PowerShell den bestehenden JDK-21-Pfad für die Sitzung wählen und `./mvnw` durch `.\mvnw.cmd` ersetzen. Eigenschaften mit Leerzeichen unter PowerShell als gesamten einzelnen String übergeben.

Gemeinsames ZIP entpacken, sodass beispielsweise `target/nfa05-bestand-v2/manifest.json` direkt existiert. Ohne Python, zusätzliche JavaFX-Installation oder Bildwerkzeuge:

```sh
# Übertragenen Bestand prüfen; root kann per -Dframevault.nfa05.bestand=<Ordner> abweichen.
./mvnw -B -Dtest=Nfa05WerkzeugTest -Dframevault.nfa05=true -Dframevault.nfa05.modus=pruefen test

# Einmalige Diagnose, ausdrücklich keine Abnahme und ohne Anspruch auf zehn Messläufe.
./mvnw -B -Dtest=Nfa05WerkzeugTest -Dframevault.nfa05=true -Dframevault.nfa05.modus=probe test

# Werkzeugtests einschließlich echter Bildschirmaufnahme an einer künstlichen Testansicht.
./mvnw -B -Dtest=Nfa05SichtpruefungJavaFxTest -Dframevault.javafxTests=true \
  -Dframevault.nfa05.bildschirmtest=true -DreuseForks=false test
```

Nur Lennart erzeugt den gemeinsamen Bestand, in einem **noch nicht vorhandenen** Zielordner:

```sh
./mvnw -B -Dtest=Nfa05WerkzeugTest -Dframevault.nfa05=true \
  -Dframevault.nfa05.modus=erzeugen '-DargLine=-Xmx512m -Djava.awt.headless=true' test
```

**Nächster gesonderter Messauftrag nach dem Integrationsnachzug:** zunächst Dienst-/Dekodier-/Layout- und Erfassungsphasen diagnostizieren, danach zehn formale Abnahmeläufe auf einem für Mac und Windows identischen unveränderten Funktionscommit. Vollständigen Commit-Hash und Rechnerbeschreibung (CPU-Modell, RAM, Netz-/Akkubetrieb und Energiesparzustand) eintragen:

```sh
./mvnw -B -Dtest=Nfa05WerkzeugTest -Dframevault.nfa05=true \
  -Dframevault.nfa05.modus=messen \
  '-Dframevault.nfa05.rechner=<CPU; RAM; Netz/Akku; Energiesparzustand>' \
  -Dframevault.nfa05.commit=<40-stelliger-Commit> test
```

Befehle nicht parallel im selben Worktree ausführen. Das Testfenster muss vor der Öffnungsaktion Fokus haben und diesen halten; beim Start nötigenfalls gezielt anklicken, danach bis zum automatischen Schließen keine andere App fokussieren. Die separate Bildschirmkalibrierung bestand auf dem Mac, ein gemeinsamer Lauf mit weiteren Fenstertests verlor den Fokus und ist deshalb als Fehllauf dokumentiert. Rohlogs/JSON/Bildnachweise entstehen in einem neuen Unterordner von `target/nfa05-ergebnisse/` (`framevault.nfa05.ausgabe` kann den übergeordneten Ort ändern). Eine vorhandene Serie wird nicht überschrieben. Zu `messen` gehören fest zehn Läufe, keine wählbare Bestenauswahl; `probe` bleibt immer `diagnose_keine_abnahme`.

## Messverfahren und Grenzen

1. Der Elternprozess prüft den vollständigen Ausgangsbestand und erzeugt vor jedem Lauf eine eigene streng geprüfte Dateikopie (siehe oben). Jeder Lauf startet eine **neue JDK-21-JVM** mit `-Xms256m -Xmx1024m`, ohne JaCoCo-Agent und ohne geerbte `JAVA_TOOL_OPTIONS`/`JDK_JAVA_OPTIONS`/`_JAVA_OPTIONS`. Globale Einstellungen bleiben erhalten. Der Kindprozess liest vorher nur JSON/Manifest, keine Bildinhalte.
2. Der Mess-Launcher ruft die **unveränderten `Main.Start.init/start/stop`-Methoden** auf. Er ist ein Test-Launcher und kein eigener Aufruf von `Main.main`. Produktionsdienste, Datei-/JSON-Adapter, UI und Executor stammen vollständig aus Main.
3. Übersicht und Referenzfenster müssen bereit sein. Die Uhr startet mit `System.nanoTime()` **unmittelbar vor `Button.fire()` von `#album-oeffnen`**. Keine native Mauslatenz und keine App-Startzeit enthalten; gemessen wird die Anwendungsreaktion auf die Öffnungsaktion.
4. Pro JavaFX-Puls werden unter `#galerie` die ersten 30 erwarteten Dateipfade in echten `ImageView`s gesucht. Geladen, fehlerfrei, eindeutiger Pfad, positive Größe, vollständige ungeclippte Bildgeometrie innerhalb von Galerie/Scene und sichtbare Eltern sind notwendig. Kleinere Ausschnitte, doppelte Bilder, Platzhalter oder ein anderer Satz von 30 Bildern zählen nicht. Rechteckige Clips werden unterstützt; andere Clipformen werden vorsichtig ausgeschlossen.
5. Erst wenn diese 30 Bilder geometrisch vollständig sichtbar sind, liest JavaFX `Robot.getScreenCapture` den eigenen fokussierten Fensterinhalt. Vier Messmarken pro Foto müssen mit den dekodierten Bildern übereinstimmen: Jede Marke kodiert eine von sechs RGB-Reihenfolgen, zusammen vier Basis-6-Ziffern und damit eine eindeutige Position für alle 1.000 Bilder. Beide Kanalabstände müssen im Ausgangsbild mindestens 0,15 und im Bildschirmbild mindestens 0,08 betragen; die Reihenfolge muss erhalten bleiben. Exakte RGB-Werte werden wegen der im Prototyp beobachteten Bildschirmabweichungen nicht gleichgesetzt. **Ende ist der erfolgreiche Bildschirmabruf samt Auswertung**, nicht `Image.progress == 1`. Erfassungs-/Prüfaufwand bleibt in der Zeit; er wird nicht rechnerisch abgezogen. Das liefert eine konservative beobachtete Obergrenze mit Puls-/Erfassungsauflösung, keine Messung des physischen Display-Scanouts.
6. Fokusverlust, veränderte Referenzgröße, fehlender Bildschirmplatz, fehlende Bildschirmbestätigung oder ausbleibende Bilder verhindern einen erfolgreichen Lauf. Das Fenster muss frei von Überdeckungen bleiben. Vier kodierte Farbproben pro Foto und geometrische Prüfung ersetzen keine vollständige Prüfung beliebiger Bildschirmüberdeckungen; den gespeicherten Bildnachweis vor Abnahme sichten. Betriebssystem-Bildschirmberechtigung und Farbprofil müssen die Kalibrierung erlauben. Ohne Aufnahme kein sichtbarer Erfolg.
7. JSON-Protokoll je Lauf: Status, Dauer in Nanosekunden bei bestätigter Sicht, maximal geometrisch sichtbare Bilder, PID, Manifest-Hash, JDK/OS/Architektur, Heap, Referenzgröße, Bildschirmdaten/Skalierung und Commit. Erfolgreicher Bildnachweis als PNG. Vollständige Nachkontrolle jeder Laufkopie nach ihrem Prozessende (einzige Ausnahme: leere reguläre `daten/framevault.lock`) und strenge Nachkontrolle der Quelle nach der Serie; geänderter Bestand macht sie ungültig.
8. **Cold Cache bedeutet hier keine geladenen Vorschauen im Anwendungsspeicher.** Der OS-Dateicache wird nicht geleert und kann durch Bestandsprüfung, Kopieren der Laufdaten, Virenscanner oder vorherige Läufe warm sein. Das wird ausdrücklich protokolliert. Keine systemweiten Cache-/Energie-/Auflösungseinstellungen ändern.

Abnahme: mindestens **9 von 10** Läufen mit bestätigter Sicht innerhalb von **2.000 ms**, unveränderter gemeinsamer Bestand und vollständiges Rechner-/Commitprotokoll. Die automatische Ergebnisdatei ersetzt weder die Sichtung ihrer Bildnachweise noch das vollständige Rechner-/Skalierungs-/Energieprotokoll und den gemeinsamen Funktionscommit.

**Bisherige Vorabwerte, keine Freigabe:** Laut Niklas beträgt seine Windows-Akkuserie **3,90–4,26 s, 0/10 innerhalb von 2 s**. Diese über #33 dokumentierte Vorabserie wurde hier nicht selbst gemessen. Eine Mac-Einzelprobe ist ebenfalls kein formaler Zehnernachweis. Die Zeitüberschreitung ist offen; Erfassungskosten werden nicht vom formalen Ende-zu-Ende-Wert abgezogen. Kein Grenzwertwechsel ohne Auftraggeberfreigabe. [Einordnung der Vorabserie und vorgesehene Phasendiagnose](../TESTING.md#16112026--reviewkorrektur-der-kachelgalerie-in-pr-33).

Die [Mac-Diagnose vom 19.11.2026](pruefprotokolle/NFA-05_Mac_Diagnose_2026-11-19.md)
dokumentiert zwei unveränderte Einzelproben und eine separate Phasenprobe auf
`2fbf5f2` mit dem gemeinsamen v2-Archiv. Der entsprechende Windows-Probelauf
und die formalen Zehnerserien stehen aus.

### Formale Referenzmessungen auf `2fbf5f2`

Die [Mac-Zehnerserie vom 22.11.2026](pruefprotokolle/NFA-05_Mac_Zehnerserie_2026-11-22.md)
erreichte 10/10 Läufe innerhalb von 2.000 ms (457,454–540,136 ms) mit v2-Bestand,
1280 × 800 logischen Szenenpixeln und vollständiger Bildschirmprüfung. Niklas meldete
für Windows auf demselben Stand 0/10 (4,59–7,46 s). Der Rohdatenvergleich und die
Klärung der Windows-Zeitüberschreitung stehen aus.

## Übergabepunkte für Niklas

- UI-Kachelgalerie und Kontrastkorrektur stammen von Niklas und sind mit #33 integriert. Der Messcode setzt weiterhin `#alben`, `#album-oeffnen` und einen Parent mit `#galerie` voraus. Die Vorschauen verwenden wie bisher echte `Image`-Datei-URLs; es werden keine zusätzlichen IDs an Kacheln verlangt. Änderungen dieser vorhandenen Einstiegspunkte vor Integration abgleichen.
- Gemeinsame Scene 1280×800 einschließlich Bedienelementen/Innenabständen beibehalten; die ersten 30 Bilder müssen vollständig ohne Scrollen im Galeriebereich liegen. Logische Größe und native Pixel/Skalierung getrennt notieren. Geometrie- und Regressionstests aus #33 sind kein Zwei-Sekunden-Nachweis.
- Gemeinsames ZIP unverändert verwenden, Manifest-Hash vergleichen, dieselbe Kalibrierung/Diagnose auf Windows ausführen. CPU, RAM, Windows-/JDK-Version, Auflösung, Skalierung und Energiebedingungen ergänzen; exakten Funktionscommit zuordnen.
- Die frühere Nutzerweitergabe zu Niklas’ Windows-AK-IMG-01 bleibt historisch erhalten. Mit #33 liegen jetzt sein [Main-Neustartbericht](pruefprotokolle/AK-IMG-01_Windows_2026-11-16.md) und der getrennte [Kachel-/Kontrastnachweis](pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md) vor. Diese fremden Windows-Nachweise werden nicht als eigene Sicht-/Neustartprüfung dieses Chats ausgegeben.

Technische Primärquellen: [JavaFX 21 Image](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/image/Image.html), [Node-Geometrie/Clipping](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/Node.html), [Robot/Bildschirmaufnahme](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/robot/Robot.html). Tatsächliche lokale Ergebnisse und Grenzen stehen in [TESTING.md](../TESTING.md); [KI-Nachweis](ai-usage/pl-01-anzeigeperformance.md).
