# Entwicklung: Bauen, Testen, Starten

Voraussetzung laut Projektvorgabe: JDK 21 (z. B. Temurin 21). Maven muss nicht installiert sein, der Wrapper lädt es beim ersten Aufruf.

| Aufgabe | Windows (PowerShell) | macOS / Linux |
| --- | --- | --- |
| Tatsächliches Maven-JDK prüfen | `.\mvnw.cmd -version` | `./mvnw -version` |
| Bauen und alle Tests | `.\mvnw.cmd verify` | `./mvnw verify` |
| Anwendung starten | `.\mvnw.cmd javafx:run` | `./mvnw javafx:run` |
| Coverage-Bericht | nach `verify`: `target/site/jacoco/index.html` | ebenso |

Beim ersten Aufruf lädt Maven die Abhängigkeiten herunter. Lokal am 07.11.2026 zunächst Maven 3.9.11 mit Oracle JDK 25 ermittelt. Nach Niklas' Nachinstallation wurde mit **Oracle JDK 21.0.12.1** (`21.0.12.1+1-LTS-4`) aus `C:\Program Files\Java\jdk-21.0.12.1` unter Windows 11/amd64 vollständig neu kompiliert und erfolgreich geprüft: `clean`, danach `verify`, 91 Tests bestanden. Compilerziel bleibt `release 21`; die tatsächlich verwendete Laufzeit bestätigt `-version`. Ausgeführte Prüfungen und offene manuelle Nachweise stehen in [TESTING.md](../TESTING.md).

Für die aktuelle PowerShell-Sitzung im Repository das installierte JDK ausdrücklich auswählen:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21.0.12.1'
.\mvnw.cmd -version
.\mvnw.cmd verify
```

Dies ändert keine dauerhafte Windows-Einstellung. Der Wrapper nutzt `JAVA_HOME`; `where.exe java` zeigt dagegen nur den über `PATH` gefundenen Startpfad (z. B. Oracles `javapath`), nicht die Java-Version. Für den manuellen Fensterstart in derselben Sitzung `.\mvnw.cmd javafx:run` verwenden. Niklas hat den erfolgreichen Starttest unter JDK 21 bestätigt; die vollständige Bedienprüfung bleibt offen (siehe TESTING.md).

## Datenquelle und Umfang

**Nachtrag 18.11.2026:** Die echte Windows-Importprüfung mit nativem Mehrfachdialog, Dialogabbruch
und vollständigem Prozessneustart ist auf `c96955f` bestanden.
[Datierter Nachweis](pruefprotokolle/PL-05_Import_Windows_2026-11-18.md).
Frühere offene Aussagen in den historischen Prüfanleitungen unten beschreiben deren damaligen Stand.
Keine zusätzliche Mac-/Usability-/Performance-Abnahme daraus ableiten.

Stand 18.11.2026: Die Oberfläche liest echte Alben über `AlbumService`, Galerie-/Einzelbilder über `BildAnzeigeService` und importiert über `ImportService`. Unter Windows liegt der reguläre Bestand in `%LOCALAPPDATA%\FrameVault`, unter macOS in `~/Library/Application Support/FrameVault`. Es werden keine Beispielalben erzeugt.

`Main.Start` bestimmt den Datenordner einmal. AlbumService und ImportService erhalten exakt dieselben Speicher-/Koordinatorinstanzen; auch der Bilddienst liest denselben Speicher. `HintergrundAufgaben` erzeugt getrennte Einzelthread-Executors für Lesen (`framevault-laden`) und Import (`framevault-import`). Main übergibt beide an `FrameVaultApp(alben, bilder, importe, lesen, importieren)` und beendet sie beim Schließen. Die UI übernimmt keine Koordinator-/Recovery-Aufgaben. Details stehen in [ARCHITECTURE.md](../ARCHITECTURE.md).

Die Übersicht zeigt Albumnamen; die Fotoanzahl erscheint nach dem Öffnen. Fotoeinträge zeigen Vorschaubild bzw. Platzhalter, Dateiname, optionalen Titel und Beschreibung; „Foto öffnen“ führt zur Einzelansicht. Albumformulare, Albumlöschung und Import sind angebunden. Fototextbearbeitung bleibt ein eigener UI-Schritt; die native Windows-Import-/Neustartabnahme ist auf `c96955f` [bestanden und protokolliert](pruefprotokolle/PL-05_Import_Windows_2026-11-18.md).

## PL-02: Albumformulare und Neustart prüfen (I-02)

Prüfanleitung, kein Nachweis. Ergebnisse in [TESTING.md](../TESTING.md) eintragen.

1. Starten, „Neues Album …“ wählen, „Urlaub“ eingeben, „Erstellen“. Erwartet: Dialog schließt, „Urlaub“ steht ausgewählt in der Übersicht.
2. Erneut „Neues Album …“, „urlaub“ eingeben. Erwartet: Hinweis „Der Name „urlaub“ ist bereits vergeben. Das Album heißt deshalb „urlaub1“.“; beide Alben in der Übersicht.
3. Erneut „Neues Album …“, „Urlaub“ eingeben. Erwartet: Dialog bleibt offen, Meldung „Dieser Name ist bereits vergeben, auch mit angehängter „1“ …“; Eingabe bleibt erhalten; nichts gespeichert.
4. Leere Eingabe bzw. 51 Zeichen: Meldung im Dialog, nichts gespeichert. „Abbrechen“ ändert nichts.
5. „Urlaub“ auswählen, „Umbenennen …“: Feld ist mit „Urlaub“ vorbelegt; „Sommer“ eingeben. Erwartet: Album heißt „Sommer“ und bleibt ausgewählt.
6. FrameVault schließen und neu starten. Erwartet: „Sommer“ und „urlaub1“ sind wieder da (I-02, Voraussetzung für `v0.1.0`).

## PL-02: Album löschen prüfen (UC-04)

Prüfanleitung, kein Nachweis. Ergebnisse in [TESTING.md](../TESTING.md) eintragen.

1. Starten. Zwei Alben anlegen, z. B. „Urlaub“ und „Alltag“; in „Urlaub“ ein Foto importieren, sobald die Import-Oberfläche vorhanden ist (sonst leeres Album).
2. „Urlaub“ auswählen, „Löschen …“. Erwartet: Frage nennt „Urlaub“ und die Fotoanzahl und sagt, dass Originaldateien erhalten bleiben. „Abbrechen“ ist vorausgewählt; Abbrechen ändert nichts.
3. Erneut „Löschen …“ und „Löschen“ bestätigen. Erwartet: „Urlaub“ verschwindet, „Alltag“ bleibt. Die Originaldatei des importierten Fotos ist unverändert.
4. FrameVault schließen und neu starten. Erwartet: „Urlaub“ bleibt gelöscht, „Alltag“ ist da; keine Sperrmeldung.
5. Im Datenordner (`%LOCALAPPDATA%\FrameVault`) liegt keine `framevault-aenderung.json` mehr.

## PL-05: Navigation im Fenster prüfen

### Import-Oberfläche: vorbereiteter Stand vom 17.11.2026

**Nachtrag 18.11.2026:** #39 ist als `d58c7e7` im UI-Branch gemergt. Der produktive Start verwendet
nun den Fünfer-Konstruktor mit getrennten Import-/Lese-Executors und gemeinsamem Koordinator.
Die früheren Konstruktoren bleiben kompatibel. Die echte Windows-Dialog-/Abbruch-/Prozessneustartprüfung
ist auf `c96955f` [bestanden](pruefprotokolle/PL-05_Import_Windows_2026-11-18.md); der Nachweis
belegt den dort beschriebenen Ablauf, keine zusätzliche Mac-/Usability-/Performance-Abnahme.

Die Albumwechselprobe verwendet dieselbe `HintergrundAufgaben`-Konfiguration wie Main. Sie hält
den Import in A an, lädt B einschließlich Galerie und Einzelansicht und gibt erst dann den Import
frei. B bleibt danach sichtbar; nur in A lässt sich der zugehörige Bericht öffnen. Der echte
Dateisperrtest belegt erneuten Import nach Freigabe ohne Runtime-Startprüfung; ein vorhandenes
Journal wird auch bei weiteren Versuchen weiterhin vom Koordinator abgewiesen. Bekannte
Bereinigungs-/Wiederherstellungssperren bleiben erhalten. `UNKLARER_ZUSTAND` nennt im Ergebnis
und im Sperrhinweis denselben notwendigen Neustart.

Gezielte Fensterprüfung mit JDK 21 und verfügbarem Fenstersystem:

```powershell
.\mvnw.cmd -B test '-Dtest=ImportAblaufTest,ImportJavaFxTest,GalerieJavaFxTest' '-Dframevault.javafxTests=true' '-DreuseForks=false'
```

Die neuen Tests verwenden den echten ImportService mit kontrollierten Analyse-/Koordinatorports,
getrennten Worker-/UI-Aufrufen und injizierter Dateiauswahl. Sie bedienen keinen nativen Dateidialog.
Die Galerie-Geometrieprüfung läuft zusätzlich über den Vierer-Konstruktor bei 30 und 1.000 Bildern.
Die Standard-CI aktiviert diese Fenstertests nicht. Tatsächliche Ergebnisse stehen in [TESTING](../TESTING.md).

**Ergänzende manuelle Prüfanleitung (kein zusätzlicher Testnachweis):**

Nativer Dreierimport, Dialogabbruch und Prozessneustart sind bereits im Windows-Protokoll belegt.
Das zweite Kontrollalbum und der langsame Import mit gleichzeitigem Albumwechsel waren nicht
Teil dieser nativen Abnahme; der kontrollierte Albumwechsel ist separat automatisiert geprüft.

1. Einen neuen isolierten Testdatenordner über `JAVA_TOOL_OPTIONS`/`framevault.home` verwenden
   (wie unten beschrieben), Anwendung starten, zwei Alben anlegen. Regulären Benutzerbestand erhalten.
2. In Album A „Fotos importieren …“ wählen und mehrere unterschiedliche PNG/JPEG-Dateien sowie
   eine Textdatei mit Bildendung auswählen. Erwartet: Hintergrundladen, kein zweiter Start,
   Ergebnisfenster mit Erfolg/Ablehnung und Gründen in der vom Dialog gelieferten Reihenfolge;
   Galerie und Anzahl nur für übernommene Fotos aktualisiert, Originaldateien unverändert.
3. Während eines langsameren Imports zur Übersicht und nach Album B wechseln. Erwartet:
   kein Rücksprung und kein fremder Galerieinhalt. Ergebnis für A bleibt über „Importergebnis …“
   in A erreichbar. Zurück nach A und App-Neustart: übernommene Fotos und Kopien vorhanden.
4. Den nativen Mehrfachauswahldialog einmal abbrechen: kein Import und keine Fehlermeldung.
   Sperrende Batchabbrüche gezielt mit den Testdiensten prüfen; keine Recovery-Dateien eines
   Nutzerbestands manipulieren. Deren ausgeführte Fensterprüfungen ersetzen den echten Main-Ablauf nicht.

Die gemeinsame Formular-/Galerieprüfung lässt sich mit JDK 21 und einem verfügbaren Fenstersystem über `.\mvnw.cmd verify '-Dframevault.javafxTests=true' '-DreuseForks=false'` beziehungsweise `./mvnw verify -Dframevault.javafxTests=true -DreuseForks=false` aktivieren. Die JavaFX-Tests übergeben echte Dienste an beide App-Konstruktoren und verwenden ausschließlich isolierte Testordner. Zusätzlich prüft `MainJavaFxTest` den echten `Main.Start`-Lebenszyklus mit isoliertem Bestand und Executor-Ende. Die JavaFX-Testklassen starten und beenden jeweils das Toolkit; deshalb getrennte Test-JVMs verwenden (`-DreuseForks=false`). Dies berücksichtigt zugleich die bekannte native macOS-JavaFX-Testgrenze. Das ist keine manuelle Abnahme; tatsächliche Ergebnisse stehen in [TESTING.md](../TESTING.md).

### Native Maus- und getrennte Tooltip-Logikprüfung

**Nachreview 19.11.2026:** Auf `87a147b` **0/5 native Mac-Läufe**, vollständiger Verify
363 Erfolge/ein nativer Fehlschlag/zwei Mess-Opt-ins ausgelassen. Fokus/Scrollbalkenposition korrekt,
aber keine Szenenbewegung bei laufender FX-Verarbeitung. Vor einem weiteren Testfix zuerst
[physische Maus und Robot im selben Testfenster vergleichen](pruefprotokolle/Tooltip_Mausvergleich_Anleitung_2026-11-19.md).
Die neue getrennte manuelle Diagnose ist kein Abnahmenachweis; native Assertions bleiben erhalten.

**Offener Mac-Befund vom 17.11.2026:** Lennarts Gegenprobe auf `42929d9` liegt vor und
ist fehlgeschlagen: im vollständigen Lauf Fokus/Hover und Zeigerposition korrekt, aber
`MOUSE_MOVED=0`; im frischen Einzelaufruf bleibt Hover beim Austritt bestehen. Die separate
Recycling-/Metadatenprobe ist grün. Ein weiterer grüner Windows-Lauf ersetzt diese fehlgeschlagene
Mac-Abnahme nicht. Die zusätzliche Positionsfolge aus `2584059` ist daher kein belegter Mac-Fix.

Für die nächste Mac-Diagnose zuerst im selben JDK-21-Testfenster abgrenzen, ob eine **physische**
Mausbewegung den erwarteten Hover/Tooltip und Ereignisse erzeugt, während die Robot-Bewegung dies
nicht tut. Einen solchen Lauf mit manueller Mithilfe ausdrücklich als Diagnose führen und nicht
zur nativen Fünferserie zählen. Zusätzlich auf Szene-Ebene Ereignisziel und `MOUSE_MOVED` beobachten:
kein Ereignis in der Szene oder Ereignis an einer anderen Kachel sind verschiedene Fehlerpfade.
JDK-Pfad der tatsächlichen Test-JVM, Startkontext, Anzeige/Skalierung, Fokus und vollständige
Surefire-Diagnose beilegen. Erst nach dieser Abgrenzung die Eingabe-/Fensterkonfiguration gezielt
korrigieren und denselben unveränderten nativen Test mehrfach ohne manuelle Mithilfe starten.

Quellenabgleich: Der [Mac-Robot von JavaFX 21.0.6+3](https://github.com/openjdk/jfx21u/blob/21.0.6%2B3/modules/javafx.graphics/src/main/native-glass/mac/GlassRobot.m)
postet ein natives Ereignis und versetzt den Zeiger zusätzlich über `CGWarpMouseCursorPosition`.
Laut [Apple erzeugt das reine Versetzen keine Mausereignisse](https://developer.apple.com/documentation/coregraphics/cgwarpmousecursorposition%28_%3A%29).
Erreichte Koordinaten belegen deshalb die Ereigniszustellung nicht. Ob beim konkreten Mac die
Ereignisfreigabe, das Ziel oder der Fenster-/Eingabekontext verantwortlich ist, ist noch ungeklärt;
keine dieser Ursachen wurde unter Windows als Mac-Ursache nachgewiesen. Kein Testausschluss,
synthetisches Ereignis oder längeres Timeout ersetzt diese Beobachtung.

Für `KachelTooltipJavaFxTest` einen entsperrten Desktop und aktive, nicht minimierte Testfenster bereitstellen. Während der nativen Probe keine Maus-/Tastatureingaben oder Fensterbewegungen. Die Anwendung braucht Platz für ihre 1280×800-Szene. Der Test verwendet `localToScreen` und Robot-Bildschirmkoordinaten direkt; keine zusätzliche Multiplikation mit der Anzeige-Skalierung. Angeforderte und gelesene Zeigerposition sowie die Ereigniskoordinaten werden geprüft. Ein fokussiertes Fenster und `isHover()==true` allein reichen nicht.

Gezielte native Probe, mit JDK 21 jeweils in einer neuen Maven-/Test-JVM wiederholen:

```powershell
.\mvnw.cmd -B '-Dtest=KachelTooltipJavaFxTest#nativeMausbewegungenZeigenDenTooltipMitDenErreichtenFotodaten' '-Dframevault.javafxTests=true' '-DreuseForks=false' test
```

```sh
./mvnw -B -Dtest=KachelTooltipJavaFxTest#nativeMausbewegungenZeigenDenTooltipMitDenErreichtenFotodaten -Dframevault.javafxTests=true -DreuseForks=false test
```

Die native Probe bewegt den echten Zeiger zunächst außerhalb der Kachel, wartet auf den Austritt und geschlossene alte Hinweise und kontrolliert dann die Position in der erwarteten sichtbaren Kachel. Eine weitere echte Bewegung innerhalb sichert die Hover-Zustellung ab. Erst nach bestätigtem Hover folgt die zusätzliche Tooltip-Bewegung. Sie muss ein ausgeliefertes `MOUSE_MOVED` liefern, bevor der Test auf den angezeigten Tooltip mit vollständigen richtigen Fotodaten wartet. Jede Zustandswartebedingung ist auf sechs Sekunden begrenzt und wird auf FX-Pulsen geprüft; keine festen Stabilisierungs-Sleeps oder synthetischen Mausereignisse. Bei Fehler erscheinen Fokus, Hover, Ziel-/Istposition, Ereigniszähler, Tooltipzustand und `outputScale` im Testbericht.

**Nachtrag 19.11.2026:** Der Austrittspunkt liegt jetzt im Inneren des sichtbaren vertikalen
Scrollbalkens, außerhalb der Zielkachel. Der bisherige Punkt nur einen logischen Pixel neben der
Szenenecke erreichte unter Windows die Position, ohne ein Ereignis in der Szene auszulösen.
Dies belegt noch nicht die Ursache auf Lennarts Mac. Die Position wird vor, unmittelbar nach
dem Robot-Aufruf und beim Abwarten protokolliert; `localToScreen` wird weiterhin nicht mit
`outputScale` multipliziert. Jede Bewegung braucht nun zusätzlich ein **neues `MOUSE_MOVED`
in der Szene an der Sollposition**, beim Eintritt und innerhalb außerdem die richtige Zielkachel
(einschließlich ihrer Kindknoten). Dadurch können Folgeschritte nicht schon aufgrund der
Robot-Position vor der tatsächlichen Zustellung starten. Keine Klicks, die eine Auswahl oder
den Scrollstand verändern, und keine künstlichen Mausereignisse.

Die Fehlerdiagnose trennt Szenen-/Kachelzähler für Bewegung/Eintritt/Austritt und nennt letztes
Ereignisziel, Pick-Knoten, Koordinaten, Fenster-/Szenenfokus und Tooltipzustand. `FX_WAIT_OK`
beziehungsweise die Timeoutdiagnose enthalten FX-Pulszahl, abgearbeitete `runLater`-Marker,
maximalen Pulsabstand und längste Zustandsprüfung. Es steht höchstens ein Queue-Marker aus.
Die kurzen Prüfungen laufen auf FX, das begrenzte `Future.get` ausschließlich auf JUnit;
Thread-Assertions verhindern versehentliches blockierendes Warten auf FX. Bei Timeout wird
zusätzlich der FX-Aufrufstapel vom JUnit-Thread erfasst. Diese Diagnose ist keine NFA-05-Messung.

Für die offene **Mac-Gegenprobe auf dem im PR genannten endgültigen Head** zuerst mehrere
frische gezielte native Aufrufe (oben) ohne Mithilfe, danach vollständigen JavaFX-Verify ausführen.
Bei einem Fehler die vollständigen `NATIVE_MOVE`-/`FX_WAIT`-/Timeoutausgaben, JDK-Pfad,
Startkontext und Skalierung sichern. Die erste nicht erfüllte Phase entscheidet über den nächsten
Schritt: falsche Istposition; richtige Position ohne Szenenereignis; Szenenereignis mit falschem
Ziel; richtiges Ziel ohne Kachelereignis/Hover; oder zugestellte Bewegung ohne sichtbaren Tooltip.
Weiterlaufende FX-Pulse/Queue-Marker unterscheiden fehlende native Zustellung von einem
blockierten FX-Thread. Falls selbst am neuen Innenpunkt keine Szenenereignisse ankommen,
im selben Fenster physische gegen Robot-Bewegung abgrenzen; Mithilfe als Diagnose kennzeichnen,
nie als erfolgreichen nativen Einzeltest zählen. Mac-Befund/Review-Thread bleiben bis zum
erfolgreichen selbständigen Nachweis offen.

`programmgesteuertesRecyclingSchliesstAktualisiertUndVerwendetHinweisWieder` prüft davon getrennt logischen FX-Fokus, explizites `Tooltip.show`, Foto-/Leerwechsel, Schließen, richtige Metadaten und Instanzwiederverwendung. Diese Logikprobe ist **keine native Mausabnahme**. Ihre Testwurzel ignoriert zufällige Desktop-Mausereignisse; die native Probe verwendet normale Mausverarbeitung. Der 1.000-ID-Accessibility-Test bleibt eigenständig.

Die drei automatischen CI-Jobs in `.github/workflows/ci.yml` führen derzeit nur `./mvnw -B verify` aus: **Keiner führt den nativen Test aus**, auch nicht `windows-latest` oder `macos-latest`. Ein grüner CI-Lauf ersetzt deshalb den lokalen Opt-in-Aufruf nicht. Für eine Mac-Gegenprobe denselben Commit unter JDK 21 mit vollständigem JavaFX-Verify und mehreren frischen gezielten nativen Läufen prüfen; Ergebnisse einschließlich Skalierung und eventueller Positions-/Ereignisdiagnose in PR/TESTING festhalten. Zugehörige API: [JavaFX-21-Robot](https://openjfx.io/javadoc/21/javafx.graphics/javafx/scene/robot/Robot.html), [Tooltip](https://openjfx.io/javadoc/21/javafx.controls/javafx/scene/control/Tooltip.html).

Die folgenden Schritte sind eine Prüfanleitung, kein Nachweis ausgeführter Tests. Ergebnisse und noch offene Prüfungen werden in [TESTING.md](../TESTING.md) festgehalten.

1. Mit `.\mvnw.cmd javafx:run` beziehungsweise `./mvnw javafx:run` starten. Erwartet: zunächst Ladehinweis, danach die gespeicherten Alben oder „Noch keine Alben vorhanden.“. Ohne Auswahl ist „Album öffnen“ deaktiviert. Es erscheinen keine automatisch erzeugten Beispielalben.
2. Wenn ein gespeichertes Album vorhanden ist, auswählen und „Album öffnen“ betätigen. Erwartet: der gewählte Albumname und ausschließlich dessen Fotoeinträge in Importreihenfolge. Ein fehlender Titel erscheint als „Ohne Titel“; eine fehlende Beschreibung wird ausgelassen.
3. „Zurück zur Übersicht“ betätigen. Erwartet: Übersicht wird erneut geladen; dasselbe Album bleibt anhand seiner ID ausgewählt, sofern es noch existiert. „Aktualisieren“ wiederholt das Laden und erhält diese Auswahl ebenfalls.
4. Dasselbe Album per Doppelklick und anschließend nach Rückkehr per Enter öffnen. Erwartet: jeweils dasselbe Album. Ein vorhandenes leeres Album zeigt „0 Fotos“ und „Dieses Album enthält noch keine Fotos.“.
5. Während eines sichtbaren Ladevorgangs das Fenster verschieben/verkleinern; beim Laden der Fotoeinträge auch „Zurück zur Übersicht“ betätigen. Erwartet: Fenster und Zurück-Aktion bleiben bedienbar; eine spätere Fotoantwort öffnet das verlassene Album nicht wieder. Bei zu schnellem lokalen Laden ist dieser manuelle Teil nicht beobachtet; die verzögerte Abfrage wird gezielt im Modelltest geprüft. Dies ist keine NFA-05-Messung.
6. App schließen und mit demselben Datenordner erneut starten. Erwartet: bereits gespeicherte Alben werden wieder angezeigt. Die Auswahl über einen App-Neustart hinweg ist nicht Bestandteil dieses Schritts.

Leere Alben lassen sich über „Neues Album …“ anlegen. Für Foto-/Bildprüfungen ist weiterhin ein isolierter, mit dem Team vorbereiteter Bestand nötig, da der Fotoimport hier noch nicht angebunden ist. Testdaten aus automatisierten Tests werden nicht in den Benutzerbestand übernommen. Der normale Main-Aufruf zeigt jetzt die Galerie; [Mac-Sichtprüfung mit Neustart](pruefprotokolle/PL-01_main-anbindung_macOS_2026-11-12.md).

Die kompakte Galerie verwendet die von Niklas am 16.11.2026 bestätigte gemeinsame Messreferenz: **1280 × 800 logische JavaFX-Szenenpixel**, ohne OS-Fensterrahmen, mit Bedienelementen und Innenabständen. Sechs Spalten und fünf vollständige Reihen ergeben 30 sichtbare Vorschauen. Die geometrische Definition und die bestätigte Referenz sind im Messwerkzeug aus #32 in [NFA-05](NFA-05.md) dokumentiert. In kleineren Fenstern bleiben Auswahl/Einzelansicht und Scrollen verfügbar. [Bedienung](BILDANZEIGE.md#kompakte-kachelgalerie--16112026) und [historische Sichtprüfung mit 36 künstlichen Bildern und Neustart](pruefprotokolle/Kachelgalerie_Windows_2026-11-16.md) bleiben von der späteren formalen NFA-05-Zeitmessung getrennt. Diese benötigt nach Integration einen gemeinsam festgelegten Funktionscommit und dasselbe v2-Archiv.

### Leeren Bestand und Ladefehler getrennt prüfen

Die Fehlerprüfung verwendet einen neuen, eigenen Ordner unter `target`; den regulären Benutzerbestand nicht verändern. Im Repository nach dem Build diesen PowerShell-Block ausführen. Nach dem ersten Start das Fenster schließen, damit der zweite Start beginnt:

```powershell
$pl05Pruefordner = Join-Path (Get-Location).Path ('target\pl05-manuell-' + [guid]::NewGuid())
New-Item -ItemType Directory -Path $pl05Pruefordner | Out-Null
$pl05OptionenVorher = $env:JAVA_TOOL_OPTIONS
try {
    $env:JAVA_TOOL_OPTIONS = ($pl05OptionenVorher + ' -Dframevault.home="' + $pl05Pruefordner + '"').Trim()
    .\mvnw.cmd javafx:run
    [IO.File]::WriteAllText((Join-Path $pl05Pruefordner 'framevault-data.json'), 'null')
    .\mvnw.cmd javafx:run
} finally {
    $env:JAVA_TOOL_OPTIONS = $pl05OptionenVorher
}
```

Beim ersten Start wird „Noch keine Alben vorhanden.“ erwartet. Beim zweiten Start wird eine verständliche Meldung über beschädigte Daten mit „Erneut versuchen“ erwartet; kein Leerhinweis. Wiederholen muss denselben Fehler anzeigen, solange die Datei `null` enthält. Die Navigation darf den Dateiinhalt nicht verändern.

Für einen erfolgreichen Wiederholungsversuch im **gleichen Testordner** die Datei bei geöffnetem Fehlerfenster im Editor durch `{"formatVersion":1,"nextImportPosition":1,"albums":[],"photos":[]}` ersetzen und „Erneut versuchen“ betätigen. Erwartet: der Fehler verschwindet, nun erscheint der tatsächlich leere Bestand. Dies ist ausschließlich eine Fehler-Testdatei, kein Weg zum Anlegen von Nutzeralben.

`JAVA_TOOL_OPTIONS` erreicht auch die vom JavaFX-Maven-Plugin gestartete JVM; ein bloßes `-Dframevault.home=...` am Maven-Aufruf reicht dafür nicht zuverlässig aus. In der IDE kann dieselbe Eigenschaft direkt als VM-Option der Anwendung gesetzt werden. Die obigen manuellen Befehle sind als Anleitung dokumentiert, nicht als bereits ausgeführt.

### Anlegen → Neustart → Wiederanzeigen

PL-03 speichert echt; Toms Formular aus #25 nutzt `AlbumService.erstellen(String)`. Die folgende Prüffolge ist über die Anwendung ausführbar. Toms manueller Windows-Nachweis steht in TESTING.md; eine neue gemeinsame Galerie-/AK-IMG-01-Abnahme wird daraus nicht abgeleitet.

1. In der Anwendung „Album erstellen“ verwenden und einen freien Namen wie „PL-05 Neustartprüfung“ speichern. Erwartet: das neue leere Album erscheint in der Übersicht.
2. Album öffnen und zur Übersicht zurückkehren. Erwartet: Leerhinweis im Album und anschließend erhaltene Auswahl.
3. App vollständig schließen und mit demselben Datenordner erneut starten. Erwartet: das gespeicherte Album mit demselben Namen ist wieder sichtbar und lässt sich öffnen.

Die automatisierten Formular-/Galerietests verwenden die vorhandenen Dienste und isolierten Speicher. Die Nutzerbestätigung der Mac-Sicht-/Neustartprüfung für AK-IMG-01 ist separat im oben verlinkten Protokoll dokumentiert; weitere Plattformen und NFA-05 bleiben offen.

## Paketstruktur

| Paket | Inhalt | Darf abhängen von |
| --- | --- | --- |
| `de.dhbw.framevault.domain` | Album, Foto, Wertobjekte, Geschäftsregeln | nichts (kein JavaFX, keine Dateien, kein JSON) |
| `de.dhbw.framevault.application` | Use Cases, Ports | domain |
| `de.dhbw.framevault.infrastructure` | JSON-Persistenz, Bildkopien | application, domain |
| `de.dhbw.framevault.ui` | JavaFX-Oberfläche und Navigationszustand | application, domain |

`Main.Start` im Wurzelpaket ist der gemeinsame Verdrahtungsort und kennt die konkreten Komponenten dieser Schichten.

## NFA-05: Messvorbereitung

Gemeinsamen künstlichen 1.000-Bilder-Bestand, plattformgleiche Befehle, Messdefinition und Übergabepunkte beschreibt [NFA-05](NFA-05.md). Generator und Messserie sind explizite Testwerkzeuge unter `src/test/java/de/dhbw/framevault/performance/`; sie laufen nicht im normalen Verify oder in der CI. Der Produktionsstart erzeugt keine Prüfdaten.

Die Kalibrierung prüft zusätzlich zum Bildladen die tatsächliche Bildschirmaufnahme an einer künstlichen Testansicht. Niklas’ Kachelgalerie ist mit #33 integriert; Windows-Abgleich bleibt bei ihm. Seit Teamabstimmung vom 16.11.2026 sind **1280×800 logische JavaFX-Szenenpixel einschließlich Bedienung/Innenabständen und ohne OS-Rahmen** bestätigt. Vor formalen Mac-/Windows-Serien sind gemeinsamer Funktionscommit und Rechner-/Skalierungs-/Energiebedingungen festzulegen und die Zeitphasen zu diagnostizieren. Historische Diagnosen der alten Liste und erfolgreiche Werkzeug-/Geometrietests sind keine NFA-05-Erfüllung. Der Integrationsnachzug selbst startet keine neue Performanceaufgabe.


Seit der Werkzeugkorrektur nach #35 erhält jede NFA-Mess-JVM eine eigene vollständige Laufkopie. Der gemeinsame Ausgangsbestand bleibt strikt unverändert; nur die Nachkontrolle einer Laufkopie erlaubt genau die leere reguläre `daten/framevault.lock`. Kopien verbleiben bei den Serienartefakten (zehn Läufe zusätzlich etwa 3,03 GiB); Vorbereitung liegt vor der Zeitmessung und kann den OS-Dateicache erwärmen. [Verfahren, Integritätsfelder und Grenzen](NFA-05.md#isolierte-laufbestände-und-betriebsdatei-seit-35). Die zugehörige Start-/Dateiintegration ohne Fenster läuft im normalen Verify; Fensterkalibrierung und Messserien bleiben explizite Opt-ins.


## JaCoCo je Schicht auswerten

Der Bericht liegt nach `verify` unter `target/site/jacoco/` (HTML, XML und CSV), Ausführungsdaten unter `target/jacoco.exec`. Vor einem neuen Vergleichslauf vorhandene Daten und Berichte sichern und aus dem aktiven Ausgabeort verschieben; Append innerhalb getrennter Test-JVMs beibehalten, Datensätze unterschiedlicher Profile jedoch getrennt halten. NFA-Bestände/alte Nachweise unter `target` nicht durch ein pauschales `clean` löschen. Für UI-Coverage JavaFX ausdrücklich aktivieren und getrennte Forks verwenden. [Schichtenanalyse vom 18.11.2026 mit Befehlen, Zählern und Folgeprüfungen](COVERAGE.md). Coverage misst ausgeführten Code und ersetzt keine fachliche Abnahme.
