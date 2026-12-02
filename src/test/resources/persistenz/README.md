# v1.0.0-Testbestand

`v1.0.0-bestand.json` wurde am 02.12.2026 mit dem unveränderten Serializer aus
Git-Tag `v1.0.0` (`e3f4ec6730b39c30acdadedcd636be0170044793`) geschrieben.
Zur parallelen Ausführung wurde ausschließlich der Klassen-/Konstruktorname von
`JsonBestandSpeicher` zu `LegacyJsonBestandSpeicher` umbenannt. Der Quelltext kam
direkt aus `git show v1.0.0:src/main/java/de/dhbw/framevault/infrastructure/JsonBestandSpeicher.java`.
Ausgeführt mit JDK 21.0.13 und den Projekt-Jackson-Abhängigkeiten 2.21.8.
Der Einzelalbum-Konstruktor der Domäne wurde weiterverwendet; keine nachträgliche
JSON-Konvertierung des neuen Serializers.

Synthetische Daten, kein Nutzerbackup: drei Alben einschließlich eines leeren Albums,
zwei Fotos mit identischem synthetischem Hash in unterschiedlichen Alben, getrennte
IDs und Bildpfade, unterschiedliche Titel, Beschreibung mit Unicode und null,
Importpositionen 3/6, nächste Position 17. Die IDs sind fest, Zeitpunkte UTC.
Bildinhalte sind nicht Teil dieser Fixture. Die Tests erzeugen ihre eigenen Dateien
im Temp-Verzeichnis; sie prüfen deren unveränderte Bytes und getrennte Pfade.

Die Fixture bleibt Format 1, wenn sich der aktuelle Writer weiterentwickelt. Damit
ist der Kompatibilitätstest unabhängig von der neuen JSON-Serialisierung.
Lennarts gesicherter echter Altbestand und eine manuelle macOS-Gegenprobe wurden
in diesem Arbeitspaket nicht ausgeführt.
