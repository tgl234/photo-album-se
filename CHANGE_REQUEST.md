# FrameVault – Change Request CR-1: Umsetzungskonzept

Stand: 02.11.2026 · Status: Teamentwurf für v1.1.0 (die vollständige Impact Analysis nach Block 6 folgt vor der Umsetzung), keine bestätigte Auftraggeberfreigabe für TW-01.

## Ausgangslage (v1.0.0)

Ein Foto gehört genau einem Album. Wird derselbe Bildinhalt in zwei verschiedenen Alben importiert, entstehen getrennte Anwendungskopien mit gegebenenfalls unterschiedlichen Titeln und Beschreibungen. „Aus Album entfernen“ löscht nach Warnung immer auch diese FrameVault-Kopie und ihre Metadaten, niemals die Originaldatei außerhalb der Anwendung.

## Offizielle CR-1-Funktionsänderungen (geplant für v1.1.0)

1. **CR-1.1 – Mehrfachzuordnung:** Ein gemeinsames Foto kann mehreren Alben zugeordnet werden; nur eine Anwendungskopie und globale Titel-/Beschreibungswerte. Die UI bietet „Zu anderem Album hinzufügen“ ohne Neuimport.
2. **CR-1.2 – Löschen:** „Aus Album entfernen“ entfernt nur die jeweilige Zuordnung. Fotos ohne Albumzuordnung bleiben in „Nicht zugeordnete Fotos“ gespeichert. Endgültiges Löschen ist separat und erst ohne verbliebene Albumzuordnungen nach Bestätigung möglich.
3. **CR-1.3 – Tags:** Bis zu fünf Tags je Foto mit jeweils 1–20 Unicode-Codepoints (nach Trimmen), case-insensitiv eindeutig; Tags können hinzugefügt und entfernt werden.
4. **CR-1.4 – Filter:** Album nach Tag filtern, Trefferzahl anzeigen und Filter mit „×“ aufheben, ohne Tags zu löschen.

## Datenübernahme v1.0 → v1.1

**Pflicht:** v1.1 erkennt die Datenformatversion und liest die mit v1.0 gespeicherten Alben, Fotos und Texte weiter ein. Die bisherige Einzelzuordnung wird zur ersten Albumzuordnung des Fotos. In v1.0 doppelt gespeicherte Inhalte dürfen als getrennte Fotos bestehen bleiben.

### Optional (Could): automatische Zusammenführung

Nur wenn CR-1.1 bis CR-1.4 umgesetzt und getestet sind und Zeit bleibt. Die Migration ist **kein offizieller CR-Funktionspunkt**; CR-1 verlangt sie nicht.

1. Bereits v1.0 speichert eine Datenformatversion, eine stabile Importreihenfolge und eine Foto-ID.
2. Beim ersten Start von v1.1 mit v1.0-Daten erkennt FrameVault das alte Format und startet die Migration ohne Interaktionsdialog.
3. Vor Änderungen werden JSON-Metadaten und verwaltete Bildkopien vollständig gesichert und das Backup überprüft.
4. Inhaltsgleiche Bildkopien werden anhand des SHA-256-Hashes gruppiert. Für jede Gruppe wird eine gemeinsame Bilddatei und ein gemeinsamer Fotoeintrag erstellt; alle unterschiedlichen Albumzuordnungen bleiben erhalten.
5. Titel und Beschreibung werden **unabhängig voneinander** aus dem jeweils ersten **nichtleeren** Wert nach gespeicherter Importreihenfolge übernommen. Weitere abweichende, nichtleere Werte erscheinen mit Herkunft im lokalen Migrationsbericht. Bei identischer oder fehlender Importposition gilt die stabile Foto-ID als dokumentierter Tie-Breaker. Es gibt keine blockierenden Konfliktdialoge.
6. FrameVault validiert die neue Struktur und aktiviert sie erst nach vollständiger erfolgreicher Übernahme. Erst danach werden alte redundante Anwendungskopien sicher entfernt. Nach Erfolg erscheint eine kurze Zusammenfassung, der Bericht bleibt lokal zugänglich.
7. Bei Abbruch oder Fehler verbleibt beziehungsweise wird der konsistente v1.0-Zustand aus dem Backup wiederhergestellt. Beim nächsten Start wird die Migration erneut versucht; es darf keine unbemerkte Teilmigration geben.

## Wesentliche Abnahmetests

- **Pflicht:** v1.0-Datenbestand mit mehreren Alben und Fotos wird von v1.1 vollständig eingelesen; Titel, Beschreibungen und Zuordnungen bleiben erhalten.
- *(optional, nur bei Migration)* Gleiche Bilddatei in zwei v1.0-Alben: Nach v1.1 eine verwaltete Kopie, ein Fotoeintrag, beide Albumzuordnungen vorhanden.
- *(optional, nur bei Migration)* Unterschiedliche nichtleere Titel: Der Titel des zuerst importierten Fotos gewinnt; der andere steht mit Herkunft im Bericht. Entsprechend, unabhängig davon, für die Beschreibung.
- *(optional, nur bei Migration)* Erster Titel leer, zweiter nichtleer: Der erste nichtleere Titel wird übernommen, ohne Dialog.
- *(optional, nur bei Migration)* Fehler während Migration: v1.0-Daten vollständig wiederherstellbar, beim nächsten Start erneuter Migrationsversuch.
- *(optional, nur bei Migration)* Nach erfolgreicher Migration erneut starten: Keine weitere Migration und keine duplizierten Zuordnungen.
- v1.1-Zuordnung entfernen: Bildkopie bleibt bestehen; bei letzter Zuordnung unter „Nicht zugeordnete Fotos“ auffindbar.

## Nicht freigegebene Zusatzidee

**TW-01:** Direkte endgültige Löschung eines Fotos aus allen Alben in einer einzigen Aktion ist ein gesonderter Teamwunsch und **nicht** durch CR-1.2 gedeckt. Ohne ausdrückliche Auftraggeberfreigabe bleibt nur die CR-konforme zweistufige Löschung.

## Dokumentation / Durchführung

Fachliche Detailanforderungen und testbare Kriterien stehen in `REQUIREMENTS.md` (UD-18 bis UD-22, GR-15/16; optionale Kriterien AK-MIG-01 bis AK-MIG-06). Technische Backup-, Aktivierungs-, Wiederanlauf- und Löschverfahren werden erst in `ARCHITECTURE.md`, konkrete Testumgebungen und Nachweise in `TESTING.md` festgelegt. Git-Releases `v1.0.0` und `v1.1.0` dokumentieren die schrittweise Entwicklung.

### Persistenzanteil Robin (02.12.2026)

Auf Basis von main `cc59f9f` und der vor Implementierung gelesenen separaten
[Impact Analysis #68](https://github.com/tgl234/photo-album-se/pull/68): Format 2
mit `albumIds[]` und `tags[]`, schreibfreies Einlesen von Format 1 und v2-Speicherung
beim nächsten tatsächlichen Commit. Keine automatische Zusammenführung. Modell,
strukturelle Integrität, Risiken, Alternativen und Übergang sind in
[ADR-005](docs/adr/ADR-005-datenformat-v2.md) beschrieben; der
[Datenvertrag §9](docs/DATENVERTRAG.md#9-persistenzschnittstelle-v11--cr-1-02122026)
enthält die konkreten Schnittstellen. D6-Commitpunkt, Journal und Sperren bleiben
erhalten. [TESTING.md](TESTING.md) enthält tatsächliche automatisierte Nachweise.

Keine Übernahme der fachlichen Mehrfachzuordnung, globalen Importsuche und neuen
Löschregeln von Tom; keine Releasevorbereitung oder Tags. Josephs eigenständige
Tag-/Filterregeln (#70) werden nicht dupliziert; ihre Anbindung/Validierung ist
vor der v1.1-Abnahme noch erforderlich. Ein vollständiger CR-1-Abschluss, ein
Teamreview oder eine manuelle/macOS-/NFA-05-Abnahme wird damit nicht behauptet.

Nachtrag zum [Review von Lennart in #68](https://github.com/tgl234/photo-album-se/pull/68#pullrequestreview-6156030084):
Der Format-PR bleibt unabhängig von den Dienstanpassungen baubar. Zusätzliche
Plan-/Recovery-Tests unterscheiden Zuordnungsvorgänge ohne Bildoperationen von
endgültiger physischer Löschung und prüfen das tatsächlich erzeugte v1-ALT/v2-NEU-Journal.
Die Auswahl zwischen mehreren gleichhashigen v1-Foto-IDs ist inzwischen in
#68 (`f2b0a73`) festgelegt: zuerst Zielalbum auf Kapazität und beliebiges
SHA-256-Duplikat prüfen; ohne Fehler kleinste `importPosition` wählen,
bei Gleichstand kleinste Foto-ID. UC-13 nutzt die angezeigte Foto-ID.
Tom implementiert diese Dienstregel; die Persistenz erhält alle alten Einträge,
IDs, Importpositionen, Kopien und Texte unverändert und wählt selbst keinen Kandidaten.
Abgleich jedes Reviewpunkts und Übergangssemantik: [ADR-005](docs/adr/ADR-005-datenformat-v2.md).
Toms Antworten werden berücksichtigt; Lennarts erneute unabhängige Freigabe
wird damit nicht als erfolgt ausgegeben. Kein Release zwischen Format-PR
und der anschließenden Anpassung von Diensten und Oberfläche.
