# KI-Nachweis für CRC-Karten und Klassendiagramm (Block 3)

Am 18.11.2026 wurde Codex für den Entwurf und den Quellcodeabgleich der [CRC-Karten](../design/crc-karten.md) eingesetzt.

**Arbeitsauftrag.** CRC-Karten für `Album`, `Bestand`, `AlbumService`, `ImportService` und den Koordinator erstellen. Grundlage sind Toms Block-3-Aufgabenverteilung und der Java-Quellcode auf `main` (`9017bca`).

**Ergebnis und Entscheidung.** Die fünf Karten ordnen jeder Verantwortung ihre beteiligten Klassen und Schnittstellen zu. Die allgemeine Zuordnung von Kapazitäts- und Duplikatprüfung zu `Album` aus den Entwurfshinweisen wurde für die Ist-Dokumentation verworfen. In FrameVault hängen diese Regeln an der von `Bestand` verwalteten Fotozuordnung und werden in `Bestand.pruefeHinzufuegen` geprüft. Die Koordinatorkarte benennt den Anwendungsport und ordnet Journal und Rücksetzung ausdrücklich dem Datei-Adapter zu.

**Prüfung.** Die beschriebenen Zuständigkeiten wurden mit dem Java-Code, den Anforderungen und dem Datenvertrag abgeglichen. Das Teamreview durch Joseph steht aus.

## Klassendiagramm · 18.11.2026

Auf den Folgeauftrag, die Block-3-Artefakte gemeinsam fertigzustellen, hat Codex das [Klassendiagramm](../design/klassendiagramm.md) aus dem Java-Quellcode auf demselben `main`-Stand ergänzt. Die Klassen und Schnittstellen für Albumverwaltung, Fotoimport, Bildanzeige und koordinierte Speicherung wurden übernommen. Die Multiplizität `0..1000` ergibt sich aus der Kapazitätsprüfung in `Bestand`. Der Diagrammtext unterscheidet zwischen dem implementierten Importdienst und den im JavaFX-Start eingebundenen Diensten.

**Prüfung.** Mermaid 11.12.2 hat den Diagrammblock unter Windows erfolgreich geparst. Relative Links und Überschriftenanker wurden im Repository geprüft.
