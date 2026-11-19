# PL-05 – echte Windows-Importabnahme, 18.11.2026

**Ergebnis: bestanden auf `c96955f30384f240561970720f36179811d41507` aus [#38](https://github.com/tgl234/photo-album-se/pull/38).**
#39 ist bereits als `d58c7e7` integriert. Dieser datierte Nachweis ergänzt die
[unveränderte Vorbereitung vom 17.11.](PL-05_Import_Windows_2026-11-17.md).
Er behauptet keine damalige Ausführung und ersetzt keine anderen Messreihen.

## Umgebung und Daten

Windows 11 Home 64-Bit, 26H2, Build 26300.9974; Oracle JDK 21.0.12.1+1-LTS-4,
Maven 3.9.11, JavaFX 21.0.6. Echte Main-App, unveränderte JavaFX-Szene 1280 × 800 logische Pixel.
Zweimal `mvnw.cmd -B javafx:run` im UI-Worktree; kein Testdienst und keine injizierte Dateiauswahl.

Neuer Datenordner relativ zum übergeordneten Arbeitsverzeichnis:
`.review-artifacts/20261118-abnahme-block2/daten/`.
`JAVA_TOOL_OPTIONS` enthielt nur für die gestarteten Prozesse `-Dframevault.home="<absoluter Datenordner>"`;
JAVA_HOME/PATH ebenfalls nur prozesslokal. Der reguläre Benutzerbestand wurde nicht verwendet.
Originale aus `.review-artifacts/20261117-pr39-pr38/native-import/originale/` lagen außerhalb
des Datenordners. Keine persönlichen Bilder; künstliche 160 × 90-Pixel-Testbilder mit weißem Quadrat.

| Datei | Bytes | SHA-256 vor/nach Import, Dialogabbruch und Neustart |
| --- | ---: | --- |
| `01-gueltig.jpg` (blau) | 1158 | `407bca95953d97a2af783b07bcb6acc2b672e47e46333d2b3c587ebcac1e6eda` |
| `02-gueltig.png` (orange) | 392 | `d147e2fc59d4956e86d4c13295c592f5adb6a4e5bfe9bb30d3b079a13fa217c0` |
| `03-beschaedigt.jpg` (Textinhalt) | 54 | `43381450be3eb92c00c959b4cd7017966f18e2b4bb1ef73469861b1c33c90552` |

Zusätzlich jeweils Dateigrößen und nanosekundengenaue Änderungszeiten gegen die Baseline
`originale-vorher.json` vom 17.11. verglichen: unverändert.

## Tatsächlich ausgeführte Schritte

| Schritt | Beobachtung / Ergebnis |
| --- | --- |
| Main starten, „Neues Album …“, Name `Import-Abnahme A`, „Erstellen“ | Leeres Album erscheint in der Übersicht, wird geöffnet. |
| „Fotos importieren …“, Testordner im nativen Windows-Dialog öffnen, erste Datei markieren, Strg+A | Alle drei vorbereiteten Dateien sichtbar gemeinsam ausgewählt; Dateifilter JPEG/PNG. |
| „Öffnen“ | Auftrag startet; Ergebnisreihenfolge JPEG → PNG → beschädigtes JPG. Zweimal „Erfolg – übernommen“, einmal „Abgelehnt: Kein lesbares Bild oder beschädigter Bildinhalt.“ Summe 2/1/0/0. |
| Ergebnis schließen | Galerie zeigt `2 Fotos`, blaue und orange dekodierte Vorschau, keine Kachel für die beschädigte Datei. |
| „Fotos importieren …“ erneut, nativen Dialog „Abbrechen“ | Kein Import/Fehler/neuer Bericht; beide Vorschauen und bisherige Ergebniszusammenfassung bleiben. Dateien inklusive Backup vor/nach Abbruch byte- und zeitgleich. |
| Fensterkreuz; Prozessende abwarten | App-JVM PID **28284** beendet; Maven Exit **0**, 14:35:40 Europe/Berlin. |
| Neuer Main-Start, gleicher Datenordner; Album auswählen/öffnen | Frische JVM PID **16400**; dasselbe Album und dieselben zwei gültigen Fotos, beide Vorschauen nach dem Laden sichtbar. Abgelehnte Datei fehlt. |
| Fensterkreuz; Prozessende abwarten | Zweite App-JVM beendet; Maven Exit **0**, 14:38:14 Europe/Berlin. |

Album-ID `cdae703d-c0f1-4dc7-9914-4705d5371561`; Fotos
`d72ee2fe-9efe-4410-a777-95c036910e7f` (JPEG, Importposition 1) und
`53578181-5a93-4713-adce-a78bd42578a2` (PNG, Position 2). Beide ausschließlich diesem Album
zugeordnet, Titel/Beschreibung leer. `nextImportPosition=3`. Genau zwei Anwendungskopien, deren
SHA-256 den gültigen Originalen entsprechen. Vollständiges JSON, Backup und Kopien nach Abbruch
und Neustart samt Änderungszeiten identisch. Keine `framevault-aenderung.json`, `.tmp`-Dateien
oder Dateien in Recovery; normale `framevault.lock` ist eine Betriebsdatei und wurde erhalten.
Der Importbericht bleibt innerhalb der Sitzung erhalten; eine Berichtspersistenz über Neustarts
wird weder verlangt noch behauptet. In diesem Durchlauf kein zweites Kontrollalbum angelegt und
keine gesonderte Einzelansichtsprüfung ausgeführt; Albumwechsel/Einzelansicht sind separat automatisiert geprüft.

## Nachweise und Grenzen

Lokale Rohdateien unter `.review-artifacts/20261118-abnahme-block2/`:
`main-nativ-1.log`, `main-nativ-2.log`, `exit-1.json`, `exit-2.json`,
`prozesse-1.json`, `prozesse-2-vor-ende.json`, `windows.json`,
`vorher.json`, `nach-import.json`, `nach-abbruch.json`, `nach-neustart.json`,
Prüfskript `check_native.py` und unveränderte Fensteraufnahmen unter `shots/`.
Eine erste Erfassung der zweiten Prozessliste war leer; die Liste vor dem Schließen belegt PID 16400.

Die Automation verlor beim Tippen im JavaFX-Albumdialog zunächst den Fokus; der Name wurde über
das sichtbare Formularfeld gesetzt und die Schaltfläche per Bildschirmklick betätigt. Der native
Dateidialog wurde mit echten Maus-/Tastatureingaben bedient. Veraltete Accessibility-Indizes wurden
nicht als erfolgreiche Eingabe gewertet. Das vorbereitete PowerShell-Startskript war durch die lokale
Skriptrichtlinie blockiert; stattdessen den dokumentierten Maven-Befehl direkt ausgeführt,
keine Sicherheits-/Systemeinstellung geändert. Daraus folgt kein Produktfehler.

Kein Anwendungscode geändert. Letzter Verify mit JavaFX-Opt-in auf dem identischen Quellstand
`2d09a40`: 387 bestanden, drei dokumentierte Skips, keine Fehler; Ende 18.11., 14:01:48.
Quellmanifest/Surefire-Summe erneut geprüft, keinen zusätzlichen Verify-Lauf durchgeführt.
Neue Änderungen sind ausschließlich Dokumentation. CI am veröffentlichten Head separat prüfen;
erst danach #38 auf Ready for review setzen. Fremdes Review und Merge bleiben offen.

Der kleine native Batch prüft den echten Integrationspfad und Originalschutz. Keine vollständige
Fünferauswahl nach AK-10.4, kein provozierter Speicherfehler, keine neue Mac-, formale NFA-05-,
Peer-Team- oder Usability-Abnahme. Historische Nachweise und #36 blieben unverändert.
