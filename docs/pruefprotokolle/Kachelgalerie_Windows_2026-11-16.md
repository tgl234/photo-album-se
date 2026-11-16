# Kompakte Kachelgalerie – Windows, 16.11.2026

**Ergebnis:** Die ersten 30 geladenen Vorschauen sind im vorgeschlagenen Referenzfenster vollständig gleichzeitig sichtbar. Auswahl, Einzelansicht, Neuladen, Tastatur und Zellrecycling sind geprüft. AK-IMG-01 mit fehlender Anwendungskopie und echtem Prozessneustart bestanden; ausgewählter Platzhaltertext bleibt lesbar. **Keine formale NFA-05-Zeitmessung.**

## Geprüfter Stand und Referenz

- Separater Worktree `.review-worktrees/kachelgalerie-20261116`, Branch `feature/pl-05-kachelgalerie`, von frisch abgerufenem main **`667f5710205b27a66485c03741f0b52cef5d7f8d`** (enthält #31 und #27), plus UI-/Testdiff und neue `KachelGalerie`. Beim Test noch uncommittet/unveröffentlicht; der Basiscommit allein enthält die Änderung nicht. Die Veröffentlichung verwendet denselben Quellstand. Erneuter Fetch/Integrationsversuch vor Veröffentlichung: main unverändert, keine Codeänderung und daher kein neuer Testlauf.
- SHA-256 des Quellmanifests: **`275fb3496653665d77b3ecdc099aef5c47270f23f5b8a3b4b19cd489e7fb5650`**. Verfahren: alle 82 `src/**/*.java` nach relativem POSIX-Pfad sortieren; pro Datei `Pfad + " " + SHA256(Dateibytes) + "\n"`; SHA-256 über die UTF-8-Bytes dieses Manifests. Nach dem finalen Verify nur Dokumentation/Testhilfe gepflegt, keine Anwendung/Tests geändert.
- Windows 11 Home/amd64, Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**. JAVA_HOME/PATH nur prozessbezogen gesetzt; keine Systemeinstellungen geändert.
- **Arbeitsreferenz: JavaFX-Szene 1280 × 800 logische Pixel**, ohne Fensterrahmen. Sechs Spalten × fünf vollständige Reihen, einschließlich Titel und Kachelrahmen. Im erfassten Windows-Fenster einschließlich Rahmen etwa 1282 × 830. Kleinere Fenster haben weniger Spalten und scrollen; die 30er-Gleichzeitigkeit wird für die Referenzszene geprüft.
- Niklas hat ausdrücklich klargestellt, dass **noch keine Fenstergröße mit Lennart vereinbart wurde**. 1280 × 800 ist der für diesen Schritt vorgeschlagene Wert. Aktuelle [Requirements](../../REQUIREMENTS.md), NFA-05/UD-16/23 sowie AK-IMG-01/GR-13 gelesen und nicht geändert.

## Automatisierte Prüfungen

Dieser Bericht dokumentiert ausschließlich die Kachel-/Kontrastregression (289 Tests, 36 Bilder). Die vorherige reine Main-Abnahme (286 Tests, zwei Bilder, ursprünglicher Kontrastbefund) bleibt im [eigenen historischen Neustartbericht](AK-IMG-01_Windows_2026-11-16.md). Der [TESTING-Index](../../TESTING.md#16112026--veröffentlichung-und-zuordnung-der-galerienachweise) ordnet beide Läufe jeweils einmal zu.

Tatsächlicher abschließender Befehl im Worktree, JDK 21:

```powershell
.\mvnw.cmd -B verify '-Dframevault.javafxTests=true' '-DreuseForks=false' '-Dmaven.repo.local=C:/Users/nikla/.m2/repository'
```

**289 Tests erfolgreich**, keine Fehler/Fehlschläge/übersprungen, **10:43:03 Europe/Berlin**. Zehn Galerie-Fensterausführungen und ein Main-Lebenszyklustest; vorhandene Dienst-, Infrastruktur-, Formular-, Navigations- und Bildlademodelltests eingeschlossen. JAR und JaCoCo-Bericht erzeugt, keine Coverage-Abnahme behauptet. Bekannte JavaFX-Klassenpfadwarnung ohne Fehlschlag.

Neue Geometriefälle mit 30 und 1.000 künstlichen PNGs prüfen nach abgeschlossener Dekodierung sichtbare `ImageView`s mit Pixelzugriff und die vollständigen Kachelgrenzen innerhalb der `.clipped-container`-Bounds. Es genügt nicht, dass 30 Items oder Ladungsaufträge existieren. Zusätzlich: keine vollständige Bildladung durch unsichtbare Accessibility-Zellen, Foto 30 öffnen/zurück, ausgewählte ID nach Neuladen und Größenwechsel, Scrollen zum letzten Bild und zurück zu den ersten 30, unverändertes JSON sowie Pfeiltasten/Enter. Vorhandene FEHLT-/DEFEKT-Fälle prüfen den ausgewählten Hinweistext mit Farbe `#202020`; JPEG/PNG, Formulare und Main funktionieren weiter. Die bestehenden Modelltests prüfen I/O außerhalb des FX-Threads und verspätete Antworten bei Wechsel/Schließen.

**Entwicklungsläufe:** Die beiden ersten Verify-Läufe hatten je einen Fehler im neuen Test. Erst asynchron ersetzter Zurück-Knopf zwischen zwei FX-Aufrufen, dann unpassende Gesamt-Node-Grenze bei aktiver Accessibility. Gezielte Diagnose: 1.002 Kacheln, darunter unsichtbare JavaFX-Zellen. Ladung daher an Sichtbarkeit nach Layout gebunden und beim Unsichtbarwerden gestoppt; Prüfung auf tatsächlich geladene Bilder sowie Scrollen/Zellrecycling geändert. Danach gezielte **elf Fensterausführungen grün**, dann obiger vollständiger Verify. Keine vorhandenen Tests deaktiviert. Ein abschließender Helferaufruf verwendete versehentlich `java -encoding` statt `javac -encoding`; vor dem App-Start korrigiert, Helfer danach erfolgreich kompiliert.

## Selbst beobachtete Sichtprüfung mit echtem Neustart

Der Import ist im gestarteten Main-Fenster noch nicht angebunden. Deshalb erzeugt die [Prüfdatenhilfe](../testhilfen/KachelPruefdaten.java) ausschließlich eigene Daten unter `target/kachel-sichtpruefung`: 36 verschiedene farbige 600 × 320-PNG-Schachbretter, separate Originale, Anwendungskopien, ein Album „Kacheln 01 bis 36“ und Titel/Beschreibungen. Verwendet werden echte Domänentypen, `DateiBildAblage.uebernehmen`, `JsonBestandSpeicher` und `BildAnzeigeService`; kein paralleler Vertrag. Ein vorhandener Testordner wird nicht überschrieben.

Nach dem finalen Verify mit Computer Use selbst an echten FrameVault-Screenshots geprüft:

1. Echter `Main.main`/`Application.launch`-Prozess mit `framevault.home` auf diesen isolierten Datenordner. Album über die Oberfläche geöffnet. **Alle Vorschauen Foto 01 bis 30 einschließlich ihrer Kachelrahmen und Titel gleichzeitig vollständig sichtbar**; weitere Fotos liegen im scrollbaren Rest. Die Ladungen erscheinen schrittweise.
2. Foto 30 per Doppelklick geöffnet: richtiges violettes Bild, „Foto 30“, `30.png`, „Erhaltene Beschreibung 30“. Zurück zum Album: Foto 30 weiterhin blau markiert. „Album neu laden“: dieselbe Auswahl und danach wieder alle 30 Bilder sichtbar. Regulär über die Titelleiste geschlossen, **Main Exit 0**.
3. Bei geschlossener App nur Kopie 01 mit der Hilfe nach `gesicherte-erste-kopie.png` außerhalb von `daten/images` verschoben. Neue JVM mit **demselben** Datenordner gestartet.
4. Galerie enthält weiter 36 Einträge. Foto 01 zeigt **„Die Bilddatei fehlt. Der Eintrag bleibt erhalten.“**; ausgewählt bleibt dieser Text dunkel und vollständig lesbar. Foto 02 bis 30 zeigen weiterhin ihre Vorschaubilder. Foto 01 mit Enter geöffnet: derselbe Hinweis, Titel `Foto 01`, Dateiname `01.png`, Beschreibung erhalten. Über „Nächstes Foto“ das korrekte orange Foto 02 mit seinen Texten gesehen. Regulär geschlossen, **Main Exit 0**.
5. Frischer Prüfhelferprozess bestätigt **72 unveränderte Kontrolldateien** nach SHA-256 **und Änderungszeit**: JSON, 36 externe Originale, 35 Anwendungskopien 02–36. Damit bleiben sämtliche gespeicherten IDs, Albumzuordnungen, Texte und Reihenfolgen unverändert. Weiter 36 Fotos, Foto 01 **FEHLT**, Foto 30 **VORHANDEN**; Original 01 erhalten. Die gesicherte erste Kopie bleibt im isolierten Testordner.

Vor der Sichtbarkeitskorrektur gab es außerdem zwei reguläre Sichtprozesse mit denselben Daten, jeweils Exit 0; die endgültige Abnahme wurde danach vollständig wiederholt. Die automatisierte Test-JVM ist vom hier geprüften echten Prozessneustart getrennt. Keine persönlichen Fotos, kein regulärer FrameVault-Bestand; ursprünglicher Checkout und andere Worktrees unverändert. Keine manuelle Schnellwechsel-/Langzeit- oder macOS-Abnahme behauptet.

Lokale Rohbelege außerhalb des Repositorys: `.review-artifacts/20261116-kachelgalerie/verify-1.log`, `verify-2.log`, `geometrie-diagnose.log`, `fenster-final-kandidat.log`, `verify-final.log`, `source-sha256.txt`, `main-final-vorhanden.log`, `main-final-fehlt.log` und `dateikontrolle-final.log`; Surefire unter `target/surefire-reports`. Erfolgreiche Prozessausgänge wurden zusätzlich unmittelbar beim Schließen erfasst. Die Screenshots wurden während der Prüfung direkt ausgewertet; keine menschliche Sichtprüfung unterstellt.

## Auf Niklas’ Rechner wiederholen

Im Projektverzeichnis mit verfügbarem JDK 21/Fenstersystem zuerst obigen Verify ausführen. JAVA_HOME/PATH gegebenenfalls für diesen Prozess auf das installierte JDK 21 setzen. Die folgenden Befehle nutzen den Klassenpfad des bereits ausgeführten Main-Tests:

```powershell
[xml]$taskReport = Get-Content -Raw target/surefire-reports/TEST-de.dhbw.framevault.MainJavaFxTest.xml
$taskCp = ($taskReport.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
New-Item -ItemType Directory -Force target/sichthelfer | Out-Null
& "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -cp $taskCp -d target/sichthelfer docs/testhilfen/KachelPruefdaten.java
& "$env:JAVA_HOME/bin/java.exe" -cp "target/sichthelfer;$taskCp" KachelPruefdaten vorbereiten
$taskDaten = (Resolve-Path target/kachel-sichtpruefung/daten).Path
& "$env:JAVA_HOME/bin/java.exe" "-Dframevault.home=$taskDaten" -cp $taskCp de.dhbw.framevault.Main
```

Nach obigen sichtbaren Schritten 1–2 die App schließen; erst dann:

```powershell
& "$env:JAVA_HOME/bin/java.exe" -cp "target/sichthelfer;$taskCp" KachelPruefdaten fehlt
& "$env:JAVA_HOME/bin/java.exe" "-Dframevault.home=$taskDaten" -cp $taskCp de.dhbw.framevault.Main
```

Schritte 4–5 prüfen, App schließen und danach:

```powershell
& "$env:JAVA_HOME/bin/java.exe" -cp "target/sichthelfer;$taskCp" KachelPruefdaten pruefen
```

Erwartet: `UNVERAENDERTE_KONTROLLDATEIEN=72 FOTOS=36 FOTO_01=FEHLT FOTO_30=VORHANDEN`. Falls `vorbereiten` einen vorhandenen Testordner meldet, diesen nicht überschreiben; einen frischen separaten Worktree verwenden. Die Anwendung nicht mit dem regulären Datenpfad starten. Bei abweichender Skalierung/Szenengröße erst den nutzbaren Bereich kontrollieren; der Fensterrahmen zählt nicht zu den 1280 × 800.

## Grenze zur formalen NFA-05-Messung

Die geometrische Voraussetzung ist auf diesem Stand geprüft, auch mit 1.000 Einträgen. **2.000 ms und mindestens 9 von 10 Läufen sind nicht gemessen.** Die kleinen JUnit-PNGs und der 36-Bild-Sichtbestand sind kein Ersatz für Lennarts festen 1.000-Bild-Bestand.

Für die formale Abnahme fehlen die gemeinsame Festlegung von Szene/Skalierung und Referenzrechner, der feste gültige Datensatz, Lennarts Messwerkzeug einschließlich Öffnungs- und tatsächlichem Render-Endpunkt des 30. Bildes sowie dokumentierter Cache-Reset vor jedem der zehn unabhängigen Läufe. Ein erfolgreicher Serviceaufruf, 30 beauftragte Ladungen oder `Image.progress == 1` allein sind kein Nachweis des zeitgerecht sichtbaren 30. Bildes. Diese Änderung ergänzt keine Zeitmessinstrumentierung und gibt die NFA-05-Abnahme nicht vorweg.
