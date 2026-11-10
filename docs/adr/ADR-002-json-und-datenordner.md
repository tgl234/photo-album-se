# ADR-002: JSON-Bibliothek, Datenordner und Speicherstrategie

Status: angenommen · Datum: 05.11.2026, aktualisiert 09.11.2026 · Bezug: UD-07, UD-11, UD-14, UD-23, NFA-02 · Autoren: Tom, Robin · Umsetzung: PR #9 (PL-03)

## Kontext

FrameVault speichert Alben und Fotometadaten lokal als JSON und die Bilder als Kopien (Q1 § 6, UD-07/11). Die Daten müssen nach Fehlern konsistent bleiben (NFA-02) und auf Windows und macOS am üblichen Ort liegen (UD-14). ADR-001 hat die Wahl der JSON-Bibliothek ausdrücklich auf dieses ADR verschoben.

## Entscheidung

1. **JSON-Bibliothek: Jackson** über die BOM `com.fasterxml.jackson:jackson-bom` **2.21.8** mit `jackson-databind` und `jackson-datatype-jsr310` (für `Instant`). Die BOM hält die Modulversionen kompatibel; die Reihe 2.21 ist als Long-Term-Support bis mindestens 31.01.2028 gepflegt, 2.21.8 ist vom 17.10.2026. Jackson wird nur im Paket `infrastructure` verwendet; die Domäne bleibt frei davon (NFA-03).
2. **Strenges Einlesen:** Unbekannte Felder, `null` für Zahlen und fehlende Pflichtfelder führen zu einem Fehler statt zu stillschweigend falschen Daten (`FAIL_ON_UNKNOWN_PROPERTIES`, `FAIL_ON_NULL_FOR_PRIMITIVES`, `FAIL_ON_MISSING_CREATOR_PROPERTIES`). Zeitwerte werden als ISO-8601-Text geschrieben.
3. **Datenordner:** Windows `%LOCALAPPDATA%\FrameVault` (lokal, nicht im servergespiegelten Profil), macOS `~/Library/Application Support/FrameVault`, sonst `$XDG_DATA_HOME/FrameVault` bzw. `~/.local/share/FrameVault`. Für Tests mit der Systemeigenschaft `framevault.home` überschreibbar.
4. **Eine Bestandsdatei** `framevault-data.json` mit `formatVersion`; Bildkopien unter `images/<Foto-ID>.<Endung>`. Im JSON stehen nur relative Pfade.
5. **Konsistenz:** Speichern schreibt zuerst eine temporäre Datei, liest sie zur Kontrolle zurück und ersetzt die aktive Datei atomar. Für Änderungen, die JSON und Bilddateien gemeinsam betreffen (Löschen, Import), führt ein Änderungskoordinator beides zusammen aus: Journal, reversibles Verschieben in einen Recovery-Ordner, atomarer JSON-Austausch als Commitpunkt, Auswertung des Journals beim Neustart, vier Ergebniszustände. Festgelegt im Datenvertrag (D6, §5); die Implementierung folgt in einem eigenen PR.

## Alternativen

| Alternative | Warum nicht |
| --- | --- |
| Gson | ebenfalls geeignet und unterstützt Records; für `Instant` und die strengen Einleseregeln wäre aber eigener Adaptercode nötig |
| `org.json` / eigener Parser | kein Mapping auf Records, viel Handarbeit und Fehlerquellen |
| Eine Datei pro Album | mehrere Dateien müssten gemeinsam konsistent bleiben – schwieriger als ein atomarer Austausch einer Datei |
| Datenbank (SQLite, H2) | laut Q1 nicht verlangt, zusätzliche Komplexität und Abhängigkeiten |

## Konsequenzen

- Zwei Abhängigkeiten über eine BOM mit fester Version in der `pom.xml`. Buildnachweis: CI von PR #9 auf Windows, macOS und Ubuntu grün; lokal `mvnw verify` unter Windows und macOS.
- Bei jeder Änderung wird die ganze Datei geschrieben. Bei höchstens 1.000 Fotos je Album ist das voraussichtlich unkritisch; gemessen wird es mit NFA-05.
- Ab v1.1 steigt `formatVersion` auf 2; v1-Dateien müssen weiterhin eingelesen werden (CR-1).
