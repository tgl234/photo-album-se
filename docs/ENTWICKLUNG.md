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

Stand 07.11.2026: Die Oberfläche liest echte Alben und Foto-Metadaten über `AlbumService` und `JsonBestandSpeicher`. Unter Windows liegt der reguläre Bestand in `%LOCALAPPDATA%\FrameVault`, unter macOS in `~/Library/Application Support/FrameVault`. Es werden keine Beispielalben mehr erzeugt. Die Navigation schreibt keine Daten.

`Main.Start` verdrahtet die Komponenten; `FrameVaultApp` und `AlbumNavigation` erhalten den Dienst und einen Hintergrund-Executor. `AlbumNavigationModell` verwaltet Ladezustand und ID-Auswahl. Details und offene Schnittstellen stehen in [ARCHITECTURE.md](../ARCHITECTURE.md).

Die Übersicht zeigt Albumnamen; die Fotoanzahl erscheint nach dem Öffnen. Fotoeinträge zeigen Dateiname, optionalen Titel und Beschreibung, noch keine Bildvorschau. Albumformulare (Neues Album, Umbenennen) sind angebunden; Import- und Fotometadatendienste sind noch nicht integriert. Löschung, Recovery nach D6 und v1.1-Funktionen gehören nicht zu diesem Schritt.

## PL-02: Albumformulare und Neustart prüfen (I-02)

Prüfanleitung, kein Nachweis. Ergebnisse in [TESTING.md](../TESTING.md) eintragen.

1. Starten, „Neues Album …“ wählen, „Urlaub“ eingeben, „Erstellen“. Erwartet: Dialog schließt, „Urlaub“ steht ausgewählt in der Übersicht.
2. Erneut „Neues Album …“, „urlaub“ eingeben. Erwartet: Hinweis „Der Name „urlaub“ ist bereits vergeben. Das Album heißt deshalb „urlaub1“.“; beide Alben in der Übersicht.
3. Erneut „Neues Album …“, „Urlaub“ eingeben. Erwartet: Dialog bleibt offen, Meldung „Dieser Name ist bereits vergeben, auch mit angehängter „1“ …“; Eingabe bleibt erhalten; nichts gespeichert.
4. Leere Eingabe bzw. 51 Zeichen: Meldung im Dialog, nichts gespeichert. „Abbrechen“ ändert nichts.
5. „Urlaub“ auswählen, „Umbenennen …“: Feld ist mit „Urlaub“ vorbelegt; „Sommer“ eingeben. Erwartet: Album heißt „Sommer“ und bleibt ausgewählt.
6. FrameVault schließen und neu starten. Erwartet: „Sommer“ und „urlaub1“ sind wieder da (I-02, Voraussetzung für `v0.1.0`).

## PL-05: Navigation im Fenster prüfen

Die folgenden Schritte sind eine Prüfanleitung, kein Nachweis ausgeführter Tests. Ergebnisse und noch offene Prüfungen werden in [TESTING.md](../TESTING.md) festgehalten.

1. Mit `.\mvnw.cmd javafx:run` beziehungsweise `./mvnw javafx:run` starten. Erwartet: zunächst Ladehinweis, danach die gespeicherten Alben oder „Noch keine Alben vorhanden.“. Ohne Auswahl ist „Album öffnen“ deaktiviert. Es erscheinen keine automatisch erzeugten Beispielalben.
2. Wenn ein gespeichertes Album vorhanden ist, auswählen und „Album öffnen“ betätigen. Erwartet: der gewählte Albumname und ausschließlich dessen Fotoeinträge in Importreihenfolge. Ein fehlender Titel erscheint als „Ohne Titel“; eine fehlende Beschreibung wird ausgelassen.
3. „Zurück zur Übersicht“ betätigen. Erwartet: Übersicht wird erneut geladen; dasselbe Album bleibt anhand seiner ID ausgewählt, sofern es noch existiert. „Aktualisieren“ wiederholt das Laden und erhält diese Auswahl ebenfalls.
4. Dasselbe Album per Doppelklick und anschließend nach Rückkehr per Enter öffnen. Erwartet: jeweils dasselbe Album. Ein vorhandenes leeres Album zeigt „0 Fotos“ und „Dieses Album enthält noch keine Fotos.“.
5. Während eines sichtbaren Ladevorgangs das Fenster verschieben/verkleinern; beim Laden der Fotoeinträge auch „Zurück zur Übersicht“ betätigen. Erwartet: Fenster und Zurück-Aktion bleiben bedienbar; eine spätere Fotoantwort öffnet das verlassene Album nicht wieder. Bei zu schnellem lokalen Laden ist dieser manuelle Teil nicht beobachtet; die verzögerte Abfrage wird gezielt im Modelltest geprüft. Dies ist keine NFA-05-Messung.
6. App schließen und mit demselben Datenordner erneut starten. Erwartet: bereits gespeicherte Alben werden wieder angezeigt. Die Auswahl über einen App-Neustart hinweg ist nicht Bestandteil dieses Schritts.

Ohne gespeicherten Bestand bleiben die Schritte mit Album-/Fotoeinträgen offen; die App besitzt derzeit keine Erstellen-Schaltfläche. Testdaten aus automatisierten Tests werden nicht in den Benutzerbestand übernommen.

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

### Anlegen → Neustart → Wiederanzeigen: noch blockiert

PL-03 speichert bereits echt; `AlbumService.erstellen(String)` ist vorhanden. Im aktuellen Stand fehlt jedoch Toms Formular zum Anlegen eines Albums. Deshalb ist der vollständige manuelle I-02-Ablauf noch nicht über die Anwendung ausführbar. Nach Integration von Toms Formular lautet die Prüffolge:

1. In der Anwendung „Album erstellen“ verwenden und einen freien Namen wie „PL-05 Neustartprüfung“ speichern. Erwartet: das neue leere Album erscheint in der Übersicht.
2. Album öffnen und zur Übersicht zurückkehren. Erwartet: Leerhinweis im Album und anschließend erhaltene Auswahl.
3. App vollständig schließen und mit demselben Datenordner erneut starten. Erwartet: das gespeicherte Album mit demselben Namen ist wieder sichtbar und lässt sich öffnen.

Bis das Formular eingebunden ist, bleibt dieser Nachweis offen. Die automatisierten Tests verwenden die vorhandene Service-Operation und neue Speicher-/Navigationsinstanzen; sie ersetzen nicht den manuellen Neustart der fertigen Oberfläche.

## Paketstruktur

| Paket | Inhalt | Darf abhängen von |
| --- | --- | --- |
| `de.dhbw.framevault.domain` | Album, Foto, Wertobjekte, Geschäftsregeln | nichts (kein JavaFX, keine Dateien, kein JSON) |
| `de.dhbw.framevault.application` | Use Cases, Ports | domain |
| `de.dhbw.framevault.infrastructure` | JSON-Persistenz, Bildkopien | application, domain |
| `de.dhbw.framevault.ui` | JavaFX-Oberfläche und Navigationszustand | application, domain |

`Main.Start` im Wurzelpaket ist der gemeinsame Verdrahtungsort und kennt die konkreten Komponenten dieser Schichten.
