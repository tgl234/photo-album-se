# PL-05 – nativer Import und Neustart unter Windows, 17.11.2026

**Status: vorbereitet, noch keine native Abnahme.** Josephs #39 wartet nach Niklas' Freigabe
noch auf Josephs Merge in `feature/pl-05-fotoimport-oberflaeche`. #38 bleibt Draft.
Keine App über Main für diesen nativen Ablauf gestartet und kein Ergebnis aus der Prüfanleitung
als tatsächlich beobachtet gewertet.

## Tatsächlich geprüfte Stände

- UI #38: `d919ec81bc9a7e9a84b2043230139eff180f2949`, vor diesem Dokumentationsnachtrag.
- Review #39 gegen diesen UI-Branch: **`b538f74a3bae5a2cd162cdb466d3431b18062412`**.
  Vollständiger Diff nur `Main.java`. Derselbe `speicher` und exakt derselbe `koordinator`
  werden an AlbumService und ImportService übergeben; Startcheck vor Änderungen erhalten;
  `FrameVaultApp(alben, bilder, importe, hintergrund)` verwendet.
- Separater Review-Worktree, Windows 11 amd64, Oracle JDK **21.0.12.1**, Maven **3.9.11**,
  JavaFX **21.0.6**: `mvnw.cmd -B -Dtest=MainJavaFxTest -Dframevault.javafxTests=true -DreuseForks=false test`,
  **1 erfolgreich, 0 Fehler/Fehlschläge/übersprungen**, Ende **15:44:24 Europe/Berlin**, 28,671 s.
  Der Test prüft Main-Lebenszyklus, vorhandenes Bild/Metadaten und Ende des Executors;
  er bedient keinen nativen Dateidialog und ersetzt keinen vollständigen Prozessneustart.
- Head unmittelbar vor [Approve](https://github.com/tgl234/photo-album-se/pull/39#pullrequestreview-5940590666)
  erneut geprüft, kein doppeltes eigenes Review, CI am exakten Head **3/3 grün**.
- Anschließend main `db72366` mit #37 in #38 übernommen (Merge `16e6dda`), TESTING-Konflikt
  unter vollständigem Erhalt beider Seiten gelöst. Produktionscode weiterhin identisch zu `d919ec8`;
  übernommener `ImportIntegrationTest` erneut unter JDK 21: **4/4 erfolgreich**, Ende 15:52:14.
  Main-Anbindung aus #39 und der native Ablauf bleiben davon getrennt offen.

## Vorbereitete isolierte Daten

Unter dem übergeordneten Arbeitsverzeichnis:
`.review-artifacts/20261117-pr39-pr38/native-import/`.
`daten/` ist ein eigener, zunächst leerer FrameVault-Datenordner. `originale/` liegt außerhalb
dieses Datenordners; reguläre Benutzerdateien und der normale FrameVault-Bestand bleiben erhalten.
Die Dateien wurden eigens per JDK-21-ImageIO erzeugt (160 × 90 Pixel, JPEG blau, PNG orange,
jeweils mit weißem Quadrat), die dritte Datei enthält absichtlich keinen dekodierbaren Bildinhalt.

| Datei | Bytes | SHA-256 vor der Prüfung |
| --- | ---: | --- |
| `01-gueltig.jpg` | 1158 | `407bca95953d97a2af783b07bcb6acc2b672e47e46333d2b3c587ebcac1e6eda` |
| `02-gueltig.png` | 392 | `d147e2fc59d4956e86d4c13295c592f5adb6a4e5bfe9bb30d3b079a13fa217c0` |
| `03-beschaedigt.jpg` | 54 | `43381450be3eb92c00c959b4cd7017966f18e2b4bb1ef73469861b1c33c90552` |

`originale-vorher.json` enthält zusätzlich Größen und Änderungszeitpunkte. Nach der Vorbereitung
alle drei Fingerabdrücke erneut verglichen: unverändert. `pruefe.py` prüft später Originalschutz,
genau zwei Fotoeinträge/Kopien, Kopiegleichheit, fehlende Journal-/Temporärreste und identischen
Bestand nach Neustart. Diese spätere Prüfung wurde noch nicht ausgeführt.

## Noch auszuführende Klickfolge nach Josephs Merge

Alle folgenden Erwartungen sind **offen**, keine bestandenen Tests.

1. Im UI-Worktree `git fetch origin` und `git merge --ff-only origin/feature/pl-05-fotoimport-oberflaeche`
   ausführen. Vorher `git status --short` prüfen; vorhandene Änderungen erhalten. Auf GitHub bestätigen,
   dass #39 tatsächlich gemergt ist, und den so übernommenen Commit festhalten.
2. Im übergeordneten Arbeitsverzeichnis PowerShell öffnen und
   `& .\.review-artifacts\20261117-pr39-pr38\native-import\start.ps1 -Lauf 1` ausführen.
   Das Skript wählt JDK 21, setzt nur für seinen Prozess `framevault.home` auf den isolierten Ordner
   und startet den echten Main über `mvnw.cmd -B javafx:run`. Es verweigert den alten Main-Code.
3. In FrameVault „Neues Album …“ → `Import-Abnahme A` → „Erstellen“.
   Zweites Album `Kontrollalbum B` ebenso anlegen. Album A auswählen → „Album öffnen“.
4. „Fotos importieren …“ anklicken. Im nativen Windows-Dateidialog zur vorbereiteten Mappe
   `originale` navigieren. Alle drei oben genannten Dateien **gemeinsam** auswählen
   (erste anklicken, mit Strg die zweite und dritte ergänzen) → „Öffnen“.
   Erwartet: Ergebnis in der vom Dialog gelieferten Reihenfolge; JPEG und PNG jeweils
   „Erfolg – übernommen“, beschädigte JPG-Datei „Abgelehnt“ mit verständlichem Bildinhalt-Hinweis;
   Summe **2 übernommen, 1 abgelehnt, 0 nicht bearbeitet, 0 ungeklärt**.
5. Ergebnisfenster schließen. Erwartet: Album A zeigt genau zwei wirklich dekodierte Vorschauen
   (blau/orange), keine Kachel für `03-beschaedigt.jpg`. Beide gültigen Fotos einzeln öffnen,
   zurück zur Galerie. „Fotos importieren …“ erneut → nativen Dialog „Abbrechen“.
   Erwartet: keine zusätzliche Datei, kein zusätzlicher Eintrag, keine Fehlermeldung und kein
   neuer Bericht; bisheriges Ergebnis bleibt aufrufbar. Kontrollalbum B öffnen: weiterhin leer.
6. App über das Fensterkreuz vollständig schließen. Warten, bis der Maven-Aufruf endet;
   Exitcode und Ende der App-JVM festhalten. Dann
   `python .review-artifacts/20261117-pr39-pr38/native-import/pruefe.py nach-import` ausführen.
   Erwartet: genau zwei Einträge/Kopien, Originale byte- und zeitgleich, keine Transaktionsreste.
   Zusätzlich die Albumzuordnung beider Fotos zu A und B als leer im JSON prüfen.
7. Mit `start.ps1 -Lauf 2` erneut über Main starten (neue JVM, derselbe Datenordner).
   Album A öffnen: dieselben zwei gültigen Fotos sichtbar, abgelehnte Datei fehlt;
   B bleibt leer. Vollständig schließen und
   `python .review-artifacts/20261117-pr39-pr38/native-import/pruefe.py nach-neustart` ausführen.
   Erwartet: unveränderte Metadaten, Kopien und externe Originale.
8. Im kombinierten UI-Worktree unter JDK 21
   `mvnw.cmd -B verify -Dframevault.javafxTests=true -DreuseForks=false` ausführen.
   Native Beobachtungen, beide App-Exitcodes, Commit und tatsächliche Surefire-Summe dokumentieren.
   Die Standard-CI aktiviert JavaFX-Fenstertests nicht.
9. Dokumentation in #38 committen/pushen, CI für den neuen Head abwarten.
   Erst bei bestandenem nativen Dialog, echtem Neustart, Verify und CI #38 auf Ready for review setzen.
   Tom (`tgl234`) und Robin (`RRobinRR`) sind bereits angefragt; Anfrage am endgültigen Stand prüfen.
   #38 offen lassen. Formale NFA-05-Messungen bleiben getrennt.
