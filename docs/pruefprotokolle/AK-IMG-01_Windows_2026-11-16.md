# AK-IMG-01 – Galerie und echter Main-Neustart auf Windows

Geprüfter Anwendungscommit: **`667f5710205b27a66485c03741f0b52cef5d7f8d`** (`origin/main` nach Fetch am 16.11.2026). Enthält die Galerie-Main-Anbindung aus #31 und den Dokumentationsmerge #27. Basis: REQUIREMENTS v2.3, GR-13/UD-14 und AK-IMG-01 sowie die vorbereitete lokale Prüffolge vom 16.11.2026 (`FrameVault_UI_Prueffolge_2026-11-16.md` außerhalb des Repositorys).

**Ergebnis:** Funktionsablauf für fehlende Anwendungskopie mit echtem Prozessneustart und Dateierhalt bestanden. Zusätzlich ein Lesbarkeitsbefund bei ausgewählter Galeriezeile; keine uneingeschränkte Usability-Abnahme. Kein Import-, Recovery- oder NFA-05-Nachweis.

## Umgebung und Isolation

Windows 11 Home, Version **10.0.26300**, amd64; Lenovo **83DJ**, Intel Core Ultra 7 **155H**, 16 Kerne / 22 logische Prozessoren, **31,4 GiB** gemeldeter RAM, Intel Arc Graphics, Desktop **2880 × 1800**. Oracle JDK **21.0.12.1**, Maven **3.9.11**, JavaFX **21.0.6**. JAVA_HOME/PATH nur in den jeweiligen Buildprozessen gesetzt; keine dauerhafte Konfigurationsänderung.

Separater Worktree `.review-worktrees/ak-img-01-20261116`, Branch `docs/ak-img-01-abnahme` vom geprüften main. Ursprünglicher Checkout und andere Worktrees unverändert. Kein Commit/Push/PR für diesen Prüfauftrag.

Der produktive Import ist im Main-Fenster noch nicht angebunden. Die [Prüfdatenhilfe](../testhilfen/GaleriePruefdaten.java) verwendet deshalb die vorhandenen `Album`-/`Photo`-/`Bestand`-Typen, `DateiBildAblage.uebernehmen` und `JsonBestandSpeicher.speichern`. Sie schreibt ausschließlich nach `target/ak-img-01` im aktuellen Worktree und verweigert das Überschreiben eines vorhandenen Testordners. Zwei selbst erzeugte 600 × 320-PNG-Schachbretter (orange/weiß und blau/weiß), Originale separat unter `originale/`, Anwendungskopien unter `daten/images/`. Keine persönlichen Fotos oder regulären FrameVault-Daten verwendet.

- Album: `a0000000-0000-4000-8000-000000000001`, „AK-IMG-01 Neustartpruefung“.
- Foto 1: `b0000000-0000-4000-8000-000000000001`, `orange.png`, „Prueffoto 1“, „Erhaltene Beschreibung 1“, Importposition 1.
- Foto 2: `b0000000-0000-4000-8000-000000000002`, `blau.png`, „Prueffoto 2“, „Erhaltene Beschreibung 2“, Importposition 2.

## Tatsächlich ausgeführt

1. Fetch, Commit-Abstammung und `Main.Start` geprüft: derselbe JSON-Speicher für Album-/Bilddienst, dieselbe Datenordnerkonfiguration und `FrameVaultApp(alben, bilder, hintergrund)` vorhanden.
2. `.\mvnw.cmd -version`, dann `.\mvnw.cmd -B clean verify '-Dframevault.javafxTests=true' '-DreuseForks=false' '-Dmaven.repo.local=C:/Users/nikla/.m2/repository'`: **BUILD SUCCESS, 286 Tests, 0 Failures, 0 Errors, 0 Skipped**, 1:24 min, Ende **16.11.2026 09:49:09 Europe/Berlin**. Darin Main-Lebenszyklus sowie sieben Galerie-/Formularausführungen einschließlich fehlender/defekter Kopie. Keine neue JUnit-Klasse hinzugefügt. JavaFX-Klassenpfadwarnung ohne Fehlschlag.
3. Prüfdatenhelfer gegen die tatsächlichen Anwendungsklassen kompiliert und Daten/Baseline angelegt. Erster Helfercompile verwendete irrtümlich `Sha256.wert()`; auf den vorhandenen Zugriff `hex()` korrigiert, danach erfolgreich kompiliert. Kein Anwendungscode geändert. Eine vorläufige PS1-Komforthilfe ließ sich wegen der lokalen Skriptausführungsrichtlinie nicht starten und wurde entfernt; die folgenden Einzelbefehle benötigen keine Richtlinienänderung.
4. Zwei erste echte Main-Prozesse gestartet. Die Fensterprüfung wurde durch Benutzereingaben und minimierte Fenster unterbrochen; kein vollständiger Sichtnachweis aus diesen Versuchen. Nur die eindeutig am isolierten Datenpfad identifizierten eigenen Prozesse beendet (Exit −1 durch Teststeuerung). Metadaten-/Original-/Kontrollbildprüfung blieb erfolgreich. Diese Versuche sind kein regulärer Schließnachweis.
5. Nach Niklas’ ausdrücklicher Koordination („Ja, Sichtprüfung fortsetzen“) erste Kopie wiederhergestellt, frischen regulären **`Main.main` → `Application.launch(Main.Start.class)`**-Prozess mit JDK 21 gestartet. Album über die echte UI geöffnet: **beide farbigen Vorschaubilder**, zwei Einträge, Dateinamen und beide Titel/Beschreibungen selbst über Computer Use erfasst. Beide Fotos einzeln geöffnet und die richtigen Bildinhalte/Texte gesehen. Regulär über das Fenster geschlossen; Prozess **Exit 0**.
6. Bei geschlossener App nur die erste verwaltete Testkopie mit der Prüfhilfe nach `target/ak-img-01/gesicherte-erste-kopie.png` verschoben. Kein Original und kein Metadateneintrag gelöscht. Die Anwendung findet am bisherigen Kopienpfad damit keine Datei.
7. Neuen Main-Prozess mit **demselben** Datenordner gestartet. Galerie zeigt weiter **2 Fotos**: Foto 1 als Platzhalter mit **„Die Bilddatei fehlt. Der Eintrag bleibt erhalten.“**, Titel/Dateiname/Beschreibung erhalten; Foto 2 zeigt weiterhin das blaue Bild mit seinen Texten. Foto 1 einzeln geöffnet: derselbe fehlende-Kopie-Hinweis und erhaltene Fototexte; anschließend über „Nächstes Foto“ das zweite Bild mit korrekten Texten sichtbar. Kein Absturz und kein verschwundener Eintrag. Regulär geschlossen; Prozess **Exit 0**.
8. Nach dem Schließen in einer frischen Java-Instanz `JsonBestandSpeicher` und `BildAnzeigeService` erneut verwendet: beide Foto-IDs in derselben Zuordnung/Reihenfolge und unveränderte Titel/Beschreibungen; Foto 1 **FEHLT**, Foto 2 **VORHANDEN**. JSON, beide externen Originale und zweite Anwendungskopie gegenüber der Baseline nach **SHA-256 und Änderungszeit unverändert**. Zweites Bild zusätzlich per ImageIO als 600 × 320 dekodiert. Die erste Kopie bleibt ausschließlich als gesicherte Testdatei außerhalb von `daten/images/` erhalten.

Die erfolgreichen Sichtbeobachtungen stammen aus selbst erfassten FrameVault-Screenshots und Accessibility-Zuständen, nicht nur aus einer Nutzerbestätigung. Hintergrund-/Fremdfenstererfassungen aus den unterbrochenen Versuchen wurden nicht als FrameVault-Nachweis verwendet. Die erfolgreichen Hauptprozesse wurden direkt mit dem vom getesteten Build gelieferten Klassenpfad gestartet; die Test-JVM aus `MainJavaFxTest` wird davon getrennt.

### Dateierhalt

| Datei | Unveränderter SHA-256 |
| --- | --- |
| `daten/framevault-data.json` | `d83c2696c686be5ecc0b56d4c2f54fb921ca2a849426c3f44286f2b90cc7d1af` |
| `originale/orange.png` | `126a89f0acf343f2530db41b8dcc9fc6fb5259456cdd4c7b8b82d8687493d4e5` |
| `originale/blau.png` und zweite Anwendungskopie | `8b932ec427d992fd52ef41e4d73dd9b83f2b4d5b096e7e81f090c6abfa284aad` |

Baseline mit Änderungszeiten: `target/ak-img-01/baseline.properties`. Rohlogs außerhalb des Repositorys: `.review-artifacts/20261116-ak-img-01/`, insbesondere `verify.log`, `vorbereiten.log`, `main-sichtbar-vorhanden.log`, `kopie-ausgelagert-sichtlauf.log`, `main-sichtbar-fehlt-neustart.log` und `kontrolle-sichtlauf-abschluss.log`. Die beiden erfolgreichen Prozess-Exitcodes sind in der Ausführungssitzung bestätigt; die nativen Startlogs enthalten die bekannte JavaFX-Klassenpfadwarnung.

### Zusätzlicher Sichtbefund

**Markierte Galeriezeile:** Der Hinweistext des grauen Platzhalters wird nach Auswahl weiß und ist auf dem hellgrauen Hintergrund kontrastarm. Unmarkiert und in der Einzelansicht ist der Text schwarz und lesbar. Reproduktion: nach fehlender Kopie das Album öffnen und Foto 1 einmal markieren. Betroffen ist die Darstellung in `ui/BildVorschau.java` innerhalb der `ListCell` aus `ui/AlbumNavigation.java`. Vor einer uneingeschränkten Lesbarkeitsabnahme eine feste, zum Platzhalterhintergrund passende Textfarbe bzw. abgestimmte Auswahlgestaltung vorsehen. In diesem Prüfauftrag keine UI-Korrektur umgesetzt.

## Auf Niklas’ Rechner wiederholen

Im vorhandenen Prüfworktree können dieselben Daten benutzt werden. Der Endzustand hat eine fehlende erste Anwendungskopie; vor dem Normalfall diese **bei geschlossener App** mit der Hilfe wiederherstellen. Die Baseline wird dabei nicht erneuert. Ein späteres `clean` entfernt alle lokalen Prüfdaten; dann `vorbereiten` statt `wiederherstellen` verwenden.

```powershell
Set-Location 'C:\Users\nikla\OneDrive\Dokumente\Studium\Semester 3\Software Engineering\Projekt_Fotoalbum\.review-worktrees\ak-img-01-20261116'
$taskJdk = 'C:\Program Files\Java\jdk-21.0.12.1'
[xml]$taskXml = Get-Content -Raw target/surefire-reports/TEST-de.dhbw.framevault.MainJavaFxTest.xml
$taskCp = ($taskXml.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
New-Item -ItemType Directory -Path target/ak-img-helper -Force | Out-Null
& "$taskJdk\bin\javac.exe" -encoding UTF-8 -cp $taskCp -d target/ak-img-helper docs/testhilfen/GaleriePruefdaten.java
if ($LASTEXITCODE -ne 0) { throw 'Kompilierung fehlgeschlagen' }
$taskHelperCp = 'target/ak-img-helper;' + $taskCp
& "$taskJdk\bin\java.exe" -cp $taskHelperCp GaleriePruefdaten wiederherstellen
if ($LASTEXITCODE -ne 0) { throw 'Prüfdatenaktion fehlgeschlagen' }
$taskDaten = (Resolve-Path target/ak-img-01/daten).Path
& "$taskJdk\bin\java.exe" "-Dframevault.home=$taskDaten" -cp $taskCp de.dhbw.framevault.Main
```

Album öffnen; beide Bilder und Texte in Galerie/Einzelansicht kontrollieren, regulär schließen. Danach:

```powershell
& "$taskJdk\bin\java.exe" -cp $taskHelperCp GaleriePruefdaten fehlt
if ($LASTEXITCODE -ne 0) { throw 'Prüfdatenaktion fehlgeschlagen' }
& "$taskJdk\bin\java.exe" "-Dframevault.home=$taskDaten" -cp $taskCp de.dhbw.framevault.Main
```

Nach dem echten Neustart: weiterhin zwei Einträge; bei Foto 1 Platzhalter/Hinweis und dieselben Texte, bei Foto 2 weiterhin blaues Bild und eigene Texte; beide Einzelansichten kontrollieren. Regulär schließen, dann:

```powershell
& "$taskJdk\bin\java.exe" -cp $taskHelperCp GaleriePruefdaten pruefen
if ($LASTEXITCODE -ne 0) { throw 'Baseline-Vergleich fehlgeschlagen' }
```

Erwartet: vier `UNVERAENDERT`-Zeilen, `FOTOS=2`, Status `FEHLT`/`VORHANDEN` und abschließend `PRUEFUNG_BESTAND_ORIGINALE_KONTROLLBILD=BESTANDEN`. Ein anderer Checkout benötigt vorher den oben dokumentierten Verify und eine frische `vorbereiten`-Ausführung. Keine Ausführung von PS1-Dateien und keine Änderung der PowerShell-Ausführungsrichtlinie erforderlich.

## NFA-05: Messbereitschaft und fehlender Aufbau

Der reale Galerie-Startpfad ist jetzt verfügbar; der produktive Import ist für einen vorbereiteten Performance-Testbestand keine notwendige Voraussetzung. **Eine belastbare AK-NFA-05.1-Abnahmemessung ist hier noch nicht vorbereitet und wurde nicht ausgeführt.** Zwei kleine Bilder oder die Gesamtdauer des Verify beantworten die Vorgabe nicht.

- Benötigt: fest versionierter/beschriebener Datensatz mit **1.000 gültigen, zugeordneten Anwendungskopien**, Dateiformaten, Größen, Auflösungen und Hashmanifest. Die vorhandenen 1.000er-Domänentests prüfen Kapazität mit Datenobjekten, keine 1.000 realen Vorschaubilder.
- Der Referenzrechner ist oben erfasst. Für die Messung zusätzlich Fenstergröße, Skalierung, Betrieb am Netz, Hintergrundlast und Datenträger/Testdatenort festhalten. Aktuell liegen die Prüfdaten in einem OneDrive-Worktree; Synchronisationszustand und Betriebssystem-Dateicache kontrollieren und dokumentieren.
- Je Lauf eine neue App-JVM ohne vorherigen Vorschau-Cache; OS-Dateicache gesondert behandeln und seinen Zustand benennen. Zehn unabhängig vorbereitete Läufe; **mindestens neun ≤ 2.000 ms**. Ergebnisse einzeln protokollieren, keine Dauer aus Serviceantwort oder `Image.progress == 1` allein als tatsächliche Darstellung ausgeben.
- **Darstellungs-/Endpunktproblem aus dem Code und Fensterbild:** `AlbumNavigation` verwendet eine vertikale `ListView` mit 110 Pixel hohen Vorschauen und virtuellen Zellen. Im normalen Fenster werden wenige Zeilen gleichzeitig sichtbar, nicht 30. Bildladen beginnt in `ListCell.updateItem`; es gibt keinen gesonderten Nachweis, dass die ersten 30 gerenderten Vorschauen bereitstehen. Das Modell wartet zudem auf die vollständige `bilderVon`-Liste für das Album. Vor der formalen Messung muss die Oberfläche den geforderten sichtbaren Endpunkt ermöglichen und ein Messverfahren Öffnungsaktion → tatsächlich dargestelltes 30. Vorschaubild erfassen. Durchscrollen, bloßes Vorladen oder ein reiner Dienstbenchmark ersetzen diese Vorgabe nicht. Eine abweichende Interpretation müsste ausdrücklich abgestimmt und dokumentiert werden.

Keine NFA-05-Erfüllung oder Zeitüberschreitung aus dieser Prüfung abgeleitet. Keine Änderung an Requirements oder Performance-Implementierung.

## Nachtrag zur Veröffentlichung – 16.11.2026

Dieser Bericht bleibt der historische Nachweis für **main `667f571`, 286 Tests um 09:49:09 und den Zwei-Bild-Neustart**. Er wurde einschließlich Hashes, Befund und Vorversuchen aus dem lokalen Worktree `docs/ak-img-01-abnahme` in den Kachelgalerie-PR übernommen. Der bisherige Berichtstext bleibt unverändert; dies ist kein neuer Testlauf. Der separate Worktree wird nicht überschrieben, seine überlappenden Nachweise brauchen keine zweite Veröffentlichung.

Die anschließende [Kachel-/Kontrastregression](Kachelgalerie_Windows_2026-11-16.md) prüft einen anderen Quellstand auf derselben Basis: 289 Tests um 10:43:03, 36 künstliche Bilder und erneut ein echter Neustart. Sie belegt die Korrektur des oben festgehaltenen Kontrastbefunds und 30 gleichzeitig sichtbare Vorschauen. Die Aussagen oben zum damaligen Listenlayout beschreiben ausschließlich den historischen main. 1280 × 800 logische Szenenpixel sind im neuen Stand ein Vorschlag zur Abstimmung; die formale NFA-05-Zeitmessung bleibt offen. Die [einmalige Zuordnung in TESTING](../../TESTING.md#16112026--veröffentlichung-und-zuordnung-der-galerienachweise) trennt beide Nachweise.
