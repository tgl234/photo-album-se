# CR-1 – Persistenz v1.1 und v1.0-Kompatibilität (Robin)

Datum: 02.12.2026 · Werkzeug: Codex (GPT-6), lokale Git-/Java-/Maven-Werkzeuge,
GitHub für PR und CI. Keine Bildinhalte oder privaten Nutzerbestände übertragen.
Basis: main `cc59f9f`; Arbeitspaket unabhängig von den noch offenen PRs #68/#70.

## Versionierter Arbeitsauftrag v1 (inhaltlich gekürzt)

> Übernimm selbstständig meinen vollständigen Persistenzanteil an FrameVault CR-1/v1.1
> im Repository photo-album-se. Aktuellen main laden, CR-1, CHANGE_REQUEST,
> Datenvertrag, Architektur und vorhandene Teamarbeit prüfen. Neues versioniertes
> JSON-Format mit Foto-Album-Mehrfachzuordnungen und tags als Stringliste, v1.0
> verlustfrei lesen, Originale und getrennte Bildkopien erhalten. Journal, Rollback,
> Recovery und Schreibsperren absichern, keine riskante automatische Migration.
> Passende automatisierte Tests, TESTING und KI-Nachweis ergänzen, alte Nachweise
> erhalten. Fachliche Mehrfachzuordnung, neue Löschregeln und Release bleiben Tom.
> Gemeinsame Datenklassen technisch anpassen, keine inkompatible Schnittstelle
> erfinden. Eigenen Branch, relevante Tests und mvn verify, Diff prüfen, PR erstellen,
> kein Merge und kein eigenes Approve. Abschließend Stand, Tests, Schnittstellen,
> offene Aufgaben und WhatsApp-Text berichten.

## Ergebnis und überprüfte Entscheidungen

- Format 2 folgt dem Entwurf aus #68: `albumIds[]`, `tags[]`, übrige Felder erhalten;
  `Photo` hält unveränderliche Listen. v1-Einzelalbum-Konstruktor bleibt verfügbar.
- Format 1 wird ohne Dateiänderung gelesen. Der erste tatsächliche Commit schreibt
  v2 über die vorhandene sichere Schreibfolge; D6-Snapshots behalten ihre ursprünglichen
  Bytes. Kein neuer Journaltyp und kein zweiter Schreibweg in den Diensten.
- Technisch nötige `Bestand`-Anpassungen: jede Referenz, Kapazität und Duplikate je
  zugeordnetem Album prüfen; Albumabfragen; Tags als globale Metadaten übernehmen.
  Keine neuen fachlichen Zuordnungs-/Löschoperationen von Tom vorweggenommen.
- Josephs vorhandene Klassen `Tag`, `FotoTags`, `TagFilter` in #70 gelesen. Ihre
  Fachregeln nicht als zweiten Regelsatz nachgebaut. Die konkrete Stringlisten-
  Schnittstelle und noch nötige Anbindung stehen im Datenvertrag §9.
- Beschädigte/unklare Ausgangsbestände auch beim direkten Speichern ablehnen;
  sonst könnte ein Port-Aufrufer die geschützte Lesefehlerbehandlung umgehen.

## Kritische Bewertung und verworfene Vorschläge

- **Verworfen:** v1-Bestände beim Start automatisch umschreiben oder gleiche
  Bildinhalte zusammenführen. Das ist für die Pflichtkompatibilität unnötig, würde
  Konfliktentscheidungen und Bildsicherungen benötigen und Risiken erhöhen.
- **Verworfen:** aus mehreren Album-IDs für alte Aufrufer einfach die erste liefern.
  Das verdeckt inkompatible Löschlogik. Der Übergangsaccessor lehnt null/mehrere
  Zuordnungen ab; Tom muss die betreffenden Dienste vor dem Release umstellen.
- Ein erster Implementierungsschritt verschob die Prüfung unbekannter Referenzen
  hinter die Importpositionsprüfung. Ein bestehender Regressionstest meldete den
  Unterschied; Produktcode korrigiert, Test nicht abgeschwächt.
- Die Altformat-Fixture wurde mit dem Serializer aus dem echten v1.0.0-Tag geschrieben,
  um einen gemeinsamen Fehler im neuen Writer/Reader nicht als Kompatibilitätsnachweis
  auszugeben. Sie ist synthetisch, kein Test von Lennarts echtem Backup.
- Grenzen: Tag-Fachvalidierung aus #70 noch nicht integriert; keine vollständige
  CR-1-Dienst-/UI-/Releaseabnahme. D6-Neustarttests verwenden neue Instanzen und
  gespeicherte Zustände, keine echten Prozessabbrüche/Stromausfälle.

## Tatsächliche Verifikation

16 neue Integrationstests. Nach korrigiertem Erstlauf gezielt 92/92 grün (damals
15 neue Tests). Voller Verify 492 erfasst/457 erfolgreich/35 übersprungen, ohne
Testfehler. Anschließend Clean Verify mit denselben Ergebnissen und sauberem
JaCoCo-Bericht; Details einschließlich Fehlversuch und Grenzen in [TESTING](../../TESTING.md).
Diff gegen main geprüft; alte Testnachweise bleiben erhalten. Unabhängiges
Teamreview und CI sind gesonderte Schritte und werden nicht als eigene Freigabe ausgegeben.

## Arbeitsauftrag v2 – Abgleich #68 und Lennarts Review (02.12.2026)

> Aktuellen Impact-Analysis-Entwurf und Lennarts Hinweise berücksichtigen:
> v2 mit albumIds/String-Tags, v1 lesen, erster v2-Commit mit Journal/Rollback/Recovery,
> alte doppelte Bildkopien ohne Zusammenführung, eigenständig kompilierbarer PR.
> Nur Persistenzanteil, Tests/Dokumentation und bestehenden Feature-PR aktualisieren;
> kein Merge ohne unabhängiges Review.

Entwurf `c4cc696` und alle drei Inline-Hinweise sowie Changes-requested-Review
von `Nufner` über die GitHub-API gelesen. Keine Freigabe daraus abgeleitet.
Die bestehende Implementierung erfüllt die Formatvorgabe; kein neuer Produktions-
oder Dienstcode nötig. Ergänzt wurden 15 technische Plan-/Recovery-Fälle mit realen
JPEG-Kopien, Prüfung des tatsächlich erzeugten Journals, unverändertem zweitem
Altduplikat, Null-Bildoperationen bei reinen Zuordnungsplänen, Rollback bei
Speicherfehlern, Bereinigungsfehler und simulierter Abbruch nach physischem Verschieben.
Zusätzlich Backup-Schreibfehler beim ersten Upgrade und unveränderter v1-Plan.

Bewusst keine ID-Auswahl für Toms künftigen Import erfunden: #68 enthält dazu
eine offene Reviewfrage. Kein Zugriff auf Lennarts persönliches Backup behauptet.
Die alten Dienste werden auf sicheren Abbruch bei mehreren/keinen Zuordnungen
geprüft, nicht als CR-1.2-Implementierung ausgegeben. Ergebnisse des erneuten
vollständigen Verify stehen im neuen datierten Abschnitt von TESTING.md.

## Arbeitsauftrag v3 – entschiedene Schnittstelle nachführen

Auf Nutzerauftrag Toms Antwort und Entwurf #68 bei `f2b0a73` gelesen. Die zuvor
offene Auswahlregel ist jetzt festgelegt: Zielalbum vorab auf Kapazität und
alle gleichhashigen Einträge prüfen; danach kleinste Importposition,
bei Gleichstand kleinste Foto-ID. UC-13 nutzt die angezeigte ID.
ADR-005, Datenvertrag, CHANGE_REQUEST und PR-Beschreibung entsprechend korrigiert.
Historische Testnachweise bleiben unverändert; ein neuer Nachtrag ordnet die
früher offene Frage der nun getroffenen Entscheidung zu.

Keine Umsetzung von Toms Importsuche, keine Lockerung eindeutiger Importpositionen,
keine Zusammenführung alter Kopien. Da ausschließlich Dokumentation geändert
wird, kein neuer lokaler Maven-Lauf; Quellen/Tests/Build gegen `963e4d5` abgeglichen.
Dessen GitHub-CI direkt geprüft: Windows/macOS/Ubuntu 3/3 erfolgreich. Der Nutzer
hat die vorgeschlagenen Folgeschritte beauftragt, einschließlich unabhängiger
Reviewanfrage an Lennart (`Nufner`). Kein Merge und kein eigenes Approve.
