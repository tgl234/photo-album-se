# ADR-005: Datenformat 2 für CR-1 / v1.1

Datum: 02.12.2026 · Status: im Persistenz-PR umgesetzt, Teamreview offen.

## Kontext und Impact vor Umsetzung

Basis ist main `cc59f9f` (Release v1.0.0). CR-1.1 verlangt mehrere Zuordnungen zu
einem Foto, CR-1.2 erlaubt keine Zuordnung, CR-1.3 benötigt persistente Tags.
Der bisherige Datenvertrag §3 hat `formatVersion: 1` und `albumId`.
Die vor Implementierung gelesene Impact Analysis in [PR #68](https://github.com/tgl234/photo-album-se/pull/68)
sieht Format 2 mit `albumIds[]` und `tags[]` vor. Das ist zum Zeitpunkt dieses PR
ein separater Entwurf, keine behauptete Teamfreigabe.

Betroffen: `Photo`, die strukturelle Integrität und Albumabfragen in `Bestand`,
JSON-Adapter und D6-Snapshots. Dienste, Löschregeln, Tag-Fachregeln, UI und Release
bleiben in den anderen Arbeitspaketen. Risiken sind Datenverlust durch eine
stillschweigende Formatänderung, fehlende Prüfung der zweiten Zuordnung sowie
das Verwerfen neuer Felder bei einer Textänderung. Die Absicherung besteht aus
v1-Fixture, vollständigem Roundtrip, Fehler- und gemischten Journaltests.

## Entscheidung

- Anwendungsversion v1.0 verwendet Datenformat 1, v1.1 verwendet Datenformat 2.
  Das Journalformat bleibt unverändert; seine Snapshots dürfen beide Formate enthalten.
- Format 2 ersetzt `albumId` durch `albumIds`, eine geordnete Liste eindeutiger
  Album-UUIDs. `[]` bedeutet nicht zugeordnet. Jede ID muss existieren; Kapazität
  und Inhaltsduplikate werden für jede Zuordnung geprüft. Eine Foto-ID, ein Bildpfad,
  globale Titel-/Beschreibungswerte und eine globale Importposition bleiben bestehen.
- `tags` wird als Stringliste in Reihenfolge gespeichert. Ein fehlendes Feld wird
  leer eingelesen; explizites null, Nichtlisten und Nichtstrings werden abgelehnt.
  `Photo.tags()` ist unveränderlich. Joseph bindet die Fachvalidierung aus #70
  (`Tag`/`FotoTags`: Trimmen, Länge, Anzahl, Eindeutigkeit) an dieses Feld an;
  diese Regeln werden hier nicht parallel neu implementiert.
- Format 1 wird vollständig validiert und ausschließlich im Speicher abgebildet:
  `albumId` → `[albumId]`, Tags → `[]`. Lesen und Startprüfung schreiben die aktive
  Datei nicht um. Auch eine unveränderte D6-Operation löst kein Upgrade aus.
- Erst eine tatsächliche Änderung schreibt Format 2: Tempdatei schreiben und prüfen,
  bisherigen aktiven Stand bytegenau nach `.bak` kopieren, atomar ersetzen.
  Fehlendes Atomic-Move wird als Fehler behandelt. Beschädigte, unbekannte oder
  unklare Ausgangsbestände werden auch beim direkten Speichern nicht überschrieben.
- Anwendungsschreibvorgänge bleiben unter der Dateisperre beim gemeinsamen
  `DateiAenderungskoordinator`. Er erhält die ursprünglichen v1-Bytes als alten
  Journal-Snapshot und v2-Bytes als neuen. Der Commitpunkt bleibt der atomare Austausch.
- Es findet keine automatische Zusammenführung und keine Bildmigration statt.
  Alte Foto-IDs, getrennte Kopien gleichen Inhalts und abweichende Texte bleiben erhalten.

## Verworfene Alternativen

- Eigene JSON-Zuordnungstabelle: zusätzliche Struktur und Referenzprüfung ohne
  Anforderung an eine individuelle Reihenfolge je Album; der vorhandene Vertragsentwurf
  kann mit der kleineren Änderung `albumIds` fortgeführt werden.
- Umschreiben beim Laden: unnötiges Risiko und zusätzlicher Schreibpfad außerhalb
  einer beabsichtigten Änderung. Kein Bedarf, weil beide Formate gelesen werden.
- Inhaltsgleiche v1-Fotos automatisch zusammenführen: optionaler Could-Umfang,
  benötigt Konfliktentscheidungen und Bildbackup. Für dieses Arbeitspaket verworfen.
- Bei Mehrfachzuordnung über den alten `albumId()`-Aufruf einfach die erste ID liefern:
  könnte alte Löschpfade fälschlich weiterarbeiten lassen und Zuordnungen verbergen.

## Konsequenzen und Übergabe

Der alte Einzelalbum-Konstruktor bleibt für vorhandene Importaufrufer erhalten.
Der veraltete `albumId()`-Accessor funktioniert nur bei genau einer Zuordnung und
wirft sonst eine Ausnahme. Er ist eine Übergangshilfe und keine v1.1-Dienstschnittstelle.
Tom ersetzt die alten schreibenden Pfade samt Album-/Fotolöschung, Zuordnung und
globaler Importsuche; Niklas stellt die verbleibende UI-Prüfung auf Mitgliedschaft um.
`Bestand.mitGeaendertemFoto` erlaubt Tags, aber keine Veränderung der Zuordnungen
oder Bilddaten; Textänderungen erhalten Tags und sämtliche Zuordnungen.

Dieser PR ist eine Grundlage für v1.1, kein vollständiger v1.1-Release. Vor dem
Release müssen die Dienste die CR-1.2-Regeln statt der noch vorhandenen v1.0-Löschregeln
verwenden. v1.0 kann Format 2 nicht lesen: für ein Downgrade Anwendung schließen und
eine zusammengehörige vollständige Datensicherung zurückspielen, niemals nur eine
beliebige spätere `.bak` umbenennen. `.bak` ist der jeweils vorige JSON-Stand und
kein dauerhaftes Vollbackup der Bilder.

Ein unklarer Journalzustand sperrt weitere Änderungen und bleibt zur Diagnose
erhalten. Keine automatische Übernahme beschädigter JSON-Dateien aus `.bak` und
keine neue automatische Löschbereinigung. Tests/Nachweise: [TESTING.md](../../TESTING.md).

## Abgleich mit Lennarts Review zu #68 (02.12.2026)

Aktualisierter Entwurf: `f2b0a737e436d790f57d856d5db8f581be2a09da`. Lennarts
[Review](https://github.com/tgl234/photo-album-se/pull/68#pullrequestreview-6156030084)
steht noch auf Changes requested. Tom hat die drei Punkte inzwischen in #68
beantwortet und die Auswahlregel festgelegt; Lennarts erneute unabhängige
Freigabe steht aus. Persistenzentscheidungen und Übergabe an die Dienste:

1. **Alte Inhaltsduplikate** ([Hinweis](https://github.com/tgl234/photo-album-se/pull/68#discussion_r4773613687)):
   v1-Fotos bleiben auch nach dem ersten v2-Commit eigenständige Einträge mit ihren
   IDs, Bildkopien und Texten. Der Speicher wählt bei gleichem Hash keine Foto-ID,
   sortiert nicht um und vereinigt keine Metadaten. Eine zusätzliche Zuordnung in
   einem vorgegebenen Plan betrifft ausschließlich die darin explizit genannte ID;
   der zweite gleichhashige Eintrag bleibt unverändert. **Festlegung aus #68**
   ([Toms Antwort](https://github.com/tgl234/photo-album-se/pull/68#discussion_r4774277463)):
   Toms künftiger Importdienst wählt den Eintrag mit der kleinsten `importPosition`,
   bei Gleichstand die kleinste Foto-ID. Vor jeder Zuordnung prüft er das Zielalbum
   auf Kapazität und jeden Eintrag gleichen SHA-256; auch ein anderer Alt-Eintrag
   im Zielalbum führt zur Duplikatablehnung. Die übrigen Alt-Einträge bleiben
   unverändert. Bei UC-13 wird ausdrücklich die angezeigte Foto-ID verwendet,
   ohne Originaldatei. Die Persistenz bewahrt IDs und Importpositionen für diese
   Auswahl, implementiert aber keine eigene Suche oder Auswahl. Der Gleichstandsfall
   lockert nicht die bestehende Integritätsregel eindeutiger Importpositionen.
   Dienstimplementierung sowie UC-13/AK-CR-1.5/1.6 bleiben bei Tom.
2. **Journal und Dateioperationen** ([Hinweis](https://github.com/tgl234/photo-album-se/pull/68#discussion_r4773613690)):
   Das tatsächlich vom Koordinator geschriebene Journal wird im Test dekodiert:
   ALT ist bytegleich mit aktivem v1, NEU mit dem bestätigten v2-Stand. Reines
   Lesen, Startprüfung und ein unveränderter Plan schreiben nichts um. Tests
   unterscheiden reine Zuordnungs-/Album-Snapshots (`Plan.nurBestand`, null
   Bildoperationen) von endgültigem Löschen eines nicht zugeordneten Fotos
   (`Plan.mitEntfernen`, eine reversible Verschiebung). Für beide Planarten
   werden Speicherfehler, Bereinigungsfehler und Wiederanlauf geprüft, für die
   physische Löschung zusätzlich ein Abbruch nach der Verschiebung.
3. **Eigenständiger Schritt 1** ([Hinweis](https://github.com/tgl234/photo-album-se/pull/68#discussion_r4773613700)):
   Branch/Build benötigen weder Toms Schritt 2/3 noch Josephs #70. Vorhandene
   Einzelalbum-Konstruktoren und der nur für Einzelzuordnung gültige Accessor
   halten bestehende Aufrufer kompilierbar. Der Import erzeugt bis Schritt 2/3
   weiterhin eigene Kopien, die bestehenden Löschdienste verwenden bei
   Einzelzuordnung weiterhin die v1.0-Regeln. Bei mehreren/keinen Zuordnungen
   brechen diese alten Dienstpfade vor Journal- und Bildänderungen ab; das wird
   mit echten Diensten getestet. Das ist ein technisch separat prüfbarer
   Zwischenstand, keine fachliche CR-1.2-Freigabe. Unabhängiges Review und grüne
   Plattform-CI sind vor dem Merge erforderlich und werden nicht ersetzt.
