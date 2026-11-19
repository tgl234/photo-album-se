# FrameVault – evolutionärer UI-Prototyp

Teil von Block 2 · aufgenommen am **18.11.2026** · Niklas · Review: Lennart.

Dieser evolutionäre Prototyp besteht aus der laufenden JavaFX-Anwendung und wird im Produkt
weiterentwickelt. Albumformulare, Navigation, Galerie und Importdienst bilden bereits einen
durchgängigen Ablauf; als nächste UI-Schritte folgen insbesondere Fototextbearbeitung und weitere
Bedienprüfungen. Die Aufnahmen dokumentieren den erreichten Zwischenstand, keine historische
Block-2-Durchführung oder vollständige Produktabnahme.

**Dargestellter App-Commit:** [`c96955f30384f240561970720f36179811d41507`](https://github.com/tgl234/photo-album-se/commit/c96955f30384f240561970720f36179811d41507)
aus [PR #38](https://github.com/tgl234/photo-album-se/pull/38), einschließlich der Main-Anbindung
aus #39. Die Aufnahmen entstanden am 18.11. auf dem damals noch offenen Import-PR.
**Nachtrag 19.11.:** #38 ist inzwischen als `19660ff` auf main gemergt; der feste App-Commit
bleibt zur Reproduktion der Aufnahmen erhalten. Dieser Dokumentationsbranch entstand separat
von main `9017bca` und hat den aktuellen main-Stand übernommen.

Echte, unveränderte Fensteraufnahmen unter Windows 11/JDK 21/JavaFX 21.0.6, über Main gestartet;
JavaFX-Szene 1280 × 800 logische Pixel. Nur künstliche blaue/orange Testbilder und ein eigener
isolierter FrameVault-Datenordner; keine persönlichen Fotos, keine Mockups.

## Prototyp selbst ausprobieren

Voraussetzungen: Git, **JDK 21**, ein Desktop mit Fenstersystem und beim ersten Build Internet
für den Maven-Wrapper. Die [Start-/Prüfanleitung auf dem gezeigten App-Stand](https://github.com/tgl234/photo-album-se/blob/c96955f30384f240561970720f36179811d41507/docs/ENTWICKLUNG.md)
erklärt JDK-Auswahl, Maven-Start und `framevault.home`; die folgenden Schritte ergänzen den Import.
In einem **neuen, noch nicht existierenden** Checkout arbeiten. Der explizite PR-Fetch macht den
App-Commit auch bei offenem #38 erreichbar. Zur Reproduktion genau des dargestellten Stands
weiterhin den angegebenen Commit auschecken, statt dem wechselnden main zu folgen.

```text
git clone --no-checkout https://github.com/tgl234/photo-album-se.git FrameVault-Prototyp
cd FrameVault-Prototyp
git fetch origin refs/pull/38/head
git checkout --detach c96955f30384f240561970720f36179811d41507
git rev-parse HEAD
```

**Windows / PowerShell:** JDK 21 nach der verlinkten Anleitung auswählen. Der Wrapper muss bei
`-version` Java 21 melden. Diesen Block in derselben Sitzung ausführen; die zweite Startzeile erst
nach dem vollständigen Schließen der ersten App erreichen lassen. Beide Starts nutzen denselben
neuen Testdatenordner; der reguläre FrameVault-Bestand wird nicht geöffnet.

```powershell
.\mvnw.cmd -version
$prototypDaten = Join-Path ([IO.Path]::GetTempPath()) ('framevault-prototyp-' + [guid]::NewGuid())
$prototypOptionenVorher = $env:JAVA_TOOL_OPTIONS
try {
    $env:JAVA_TOOL_OPTIONS = ($prototypOptionenVorher + ' -Dframevault.home="' + $prototypDaten + '"').Trim()
    .\mvnw.cmd javafx:run
    .\mvnw.cmd javafx:run
} finally {
    $env:JAVA_TOOL_OPTIONS = $prototypOptionenVorher
}
```

**macOS / Terminal:** den vollständigen Block ausführen. Er wählt ausschließlich ein registriertes
JDK 21 und prüft dessen `bin/java`; fehlt es oder meldet es eine andere Hauptversion, bricht der
Block vor dem Wrapper ab. `JAVA_HOME`/`PATH` werden erst nach erfolgreicher Prüfung im geklammerten
Unterprozess gesetzt; die Terminal-Sitzung behält ihre bisherigen Werte. Der temporäre Datenordner
bleibt für die Kontrolle erhalten, beide Starts verwenden denselben Ordner.

```sh
(
    if ! prototyp_jdk=$(/usr/libexec/java_home -F -v 21); then
        printf '%s\n' 'Start abgebrochen: Kein registriertes JDK 21 gefunden. Bitte JDK 21 installieren.' >&2
        exit 1
    fi
    if [ -z "$prototyp_jdk" ] || [ ! -x "$prototyp_jdk/bin/java" ]; then
        printf '%s\n' 'Start abgebrochen: Die JDK-Auswahl liefert keinen gültigen Pfad mit bin/java.' >&2
        exit 1
    fi
    if ! prototyp_java_info=$("$prototyp_jdk/bin/java" -XshowSettings:properties -version 2>&1); then
        printf '%s\n' 'Start abgebrochen: bin/java des ausgewählten JDK lässt sich nicht prüfen.' >&2
        exit 1
    fi
    prototyp_hauptversion=$(printf '%s\n' "$prototyp_java_info" |
        awk '$1 == "java.specification.version" && $2 == "=" { print $3 }')
    if [ "$prototyp_hauptversion" != '21' ]; then
        printf 'Start abgebrochen: JDK 21 erforderlich; ausgewähltes bin/java meldet Hauptversion "%s".\n' \
            "$prototyp_hauptversion" >&2
        exit 1
    fi
    export JAVA_HOME="$prototyp_jdk"
    export PATH="$JAVA_HOME/bin:$PATH"
    ./mvnw -version || exit 1
    prototyp_daten=$(mktemp -d -t framevault-prototyp) || exit 1
    JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dframevault.home=\"$prototyp_daten\"" ./mvnw javafx:run || exit 1
    JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -Dframevault.home=\"$prototyp_daten\"" ./mvnw javafx:run
)
```

Shell-Ablauf mit simulierten JDK-Rückgaben unter Windows geprüft; die echte Mac-Gegenprobe dieses
abgesicherten Blocks bleibt offen. Der feste App-Commit oben wird dadurch nicht verändert.

1. Außerhalb dieses Datenordners in einem eigenen Testbildordner mit einem Bildeditor zwei
   kleine künstliche Bilder als `01-gueltig.jpg` und `02-gueltig.png` speichern (verschiedene
   Bildinhalte, zusammen deutlich unter 20 MiB je Datei). Mit einem Texteditor als reinen Text
   `03-beschaedigt.jpg` anlegen; tatsächliche Endung `.jpg`, nicht `.jpg.txt`. Keine privaten Fotos.
2. **UC-01:** „Neues Album …“, `Prototyp A`, „Erstellen“. Erwartet: das neue Album ist in der
   Übersicht auswählbar. Mit „Album öffnen“ öffnen; es ist zunächst leer.
3. **UC-05:** „Fotos importieren …“, den Testbildordner öffnen und alle drei Dateien gemeinsam
   auswählen (Strg bzw. Cmd für Mehrfachauswahl), „Öffnen“. Erwartet: Bericht **2 übernommen,
   1 abgelehnt** mit Grund zum beschädigten Inhalt; nach Schließen des Berichts zwei Vorschauen
   in `Prototyp A`, kein Eintrag für die beschädigte Datei. Die Zeilen folgen der vom nativen
   Dialog gelieferten Reihenfolge; diese kann zwischen Plattformen abweichen.
4. Dateidialog nochmals öffnen und „Abbrechen“: keine neuen Fotos und kein neuer Bericht.
   App vollständig schließen. Beim zweiten Start `Prototyp A` öffnen: beide gültigen Bilder
   bleiben sichtbar. Die externen Testbilder bleiben unverändert.

Dies ist eine **Anleitung**, kein neu ausgeführter Abnahmelauf. Der tatsächliche Windows-Nachweis
auf diesem App-Commit ist unten verlinkt; eine native Mac-Abnahme wird hier nicht behauptet.

## UC-01 – Album erstellen

In der Übersicht „Neues Album …“ wählen, `Import-Abnahme A` eingeben und „Erstellen“ betätigen.
Das neue leere Album erscheint anschließend gespeichert in der Übersicht.
Fachlicher Bezug: [UC-01 / FA-05](../../REQUIREMENTS.md#uc-01--album-erstellen), AK-05.1.
Die Aufnahme prüft die in AK-05.1 verlangte Rand-Leerraumbereinigung nicht.

![Echtes Albumformular mit dem Namen Import-Abnahme A](uc01-album-erstellen.jpg)

## UC-05 – Foto hinzufügen

Im geöffneten Album „Fotos importieren …“ wählen. Die native Windows-Mehrfachauswahl enthält
ein gültiges JPEG, ein gültiges PNG und ein beschädigtes JPG; „Öffnen“ startet den Import.
Bezug: [UC-05 / FA-02, FA-04, FA-10](../../REQUIREMENTS.md#uc-05--foto-hinzufügen).

![Native gemeinsame Auswahl der drei künstlichen Importdateien](uc05-native-mehrfachauswahl.jpg)

Der Bericht erhält die Eingabereihenfolge: **2 übernommen, 1 abgelehnt**, mit verständlichem Grund
für das beschädigte Bild. Anschließend zeigt die Galerie genau die beiden gültigen Vorschauen.

![Echter Importbericht mit zwei Erfolgen und einer Ablehnung](uc05-importbericht.jpg)

![Galerie des Zielalbums mit den zwei übernommenen Fotos](uc05-galerie.jpg)

## Nachweis und offene Übungsaufgaben

Die native Dialog-/Abbruch-/Prozessneustartprüfung wurde einmal im UI-Arbeitspaket ausgeführt;
[Ablauf und Ergebnis auf demselben App-Commit, anschließend in #38 dokumentiert](https://github.com/tgl234/photo-album-se/blob/c47b6ec8e3c0b19d3157b559e4ad5ad5bc4e137e/docs/pruefprotokolle/PL-05_Import_Windows_2026-11-18.md)
bleiben dort. Diese Seite zählt keinen zweiten Testlauf. Für die vier Aufnahmen wurden Dateihashes,
JPEG-Dekodierung sowie relative Links/Abschnittsanker geprüft; in diesem Doku-Branch kein Appcode geändert.

Ein Peer-Review mit einem anderen Team und ein ausdrücklich protokollierter „Grill me“-Durchlauf
sind damit nicht belegt. Für Toms Abfrage am 19.11. bleiben diese Nachweise offen; interne PR-Reviews
und einzelne verworfene KI-Vorschläge werden nicht als diese Übungen ausgegeben.
[KI-Unterstützung und Prüfumfang](../ai-usage/block-2-ui-prototyp.md).
