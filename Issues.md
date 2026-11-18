# FrameVault – User-Story-Backlog

Stand: 18.11.2026 · Block 2 · Verantwortlich: Lennart · Review: Niklas, ersatzweise Joseph.

Die Stories übersetzen die bestehenden Nutzerziele aus [REQUIREMENTS.md v2.3](REQUIREMENTS.md) in einen Planungsbacklog. Maßgeblich bleiben dortige Anforderungen, Geschäftsregeln und Akzeptanzkriterien. Dieses Dokument ergänzt keine Fachregeln und bestätigt weder Umsetzung noch Abnahme. Die nachträgliche Ablage ist kein Nachweis eines bereits in Block 2 erstellten Backlogs.

## Umfang und Fortschritt

Alle neun Kernstories sind für **v1.0.0 verpflichtend**. Einzel- und Mehrfachimport gehören dazu. Fortschritt und Nachweise werden in den bestehenden [Paket-Issues #14–#18](https://github.com/tgl234/photo-album-se/issues), zugehörigen PRs und [TESTING.md](TESTING.md) geführt. Die Story-IDs `US-01` bis `US-09` bleiben stabil und ergänzen die UC-/FA-/AK-IDs; sie ersetzen diese nicht. Eine gemergte Teilimplementierung schließt eine Story ohne ihren vollständigen Abnahmenachweis nicht ab.

| Story | Nutzerziel | Use Case | Funktionale Anforderungen | Zuständiger Umsetzungskontext |
| --- | --- | --- | --- | --- |
| [US-01](#us-01--album-erstellen) | Album erstellen | UC-01 | FA-05 | Tom/Robin, Oberfläche mit Niklas (#15/#16/#18) |
| [US-02](#us-02--album-anzeigen) | Album anzeigen | UC-02 | FA-06 | Niklas, Anzeigeweg mit Lennart (#18/#14) |
| [US-03](#us-03--album-umbenennen) | Album umbenennen | UC-03 | FA-03 | Tom/Robin, Oberfläche mit Niklas (#15/#16/#18) |
| [US-04](#us-04--album-löschen-v10) | Album löschen | UC-04 | FA-07 | Tom/Robin, Oberfläche mit Niklas (#15/#16/#18) |
| [US-05](#us-05--fotos-hinzufügen) | Fotos hinzufügen | UC-05 | FA-02, FA-04, FA-10 | Joseph/Niklas, Bildablage mit Robin (#17/#18/#16) |
| [US-06](#us-06--foto-anzeigen) | Foto anzeigen | UC-06 | FA-01 | Niklas/Lennart, Bildablage mit Robin (#18/#14/#16) |
| [US-07](#us-07--foto-entfernen-v10) | Foto entfernen | UC-07 | FA-08 | Fotoanwendung Joseph/Niklas, Koordinator Robin/Tom (#17/#18/#16/#15) |
| [US-08](#us-08--beschreibung-bearbeiten) | Beschreibung bearbeiten | UC-08 | FA-09 | Joseph/Niklas (#17/#18) |
| [US-09](#us-09--fototitel-bearbeiten) | Fototitel bearbeiten | UC-09 | FA-11 | Joseph/Niklas (#17/#18) |

Die Zuständigkeiten übernehmen den [Teamplan](docs/UMSETZUNGSPLAN.md); aus diesem Backlog entsteht kein zusätzlicher Implementierungsauftrag für andere Teammitglieder. Die Dokumentation dieses Backlogs gehört zu [#14](https://github.com/tgl234/photo-album-se/issues/14).

## Kernstories für v1.0.0

### US-01 – Album erstellen

Als Nutzerin möchte ich ein benanntes Album erstellen, damit ich Fotos nach einem eigenen Thema ordnen kann.

- **Bezug:** [UC-01](REQUIREMENTS.md#uc-01--album-erstellen), [FA-05](REQUIREMENTS.md#funktionale-anforderungen), GR-01/02.
- **Umfang:** Name bereinigen und prüfen; Kollision nach der einmaligen „1“-Regel behandeln und eine Anpassung erläutern. Bei ungültiger Eingabe, Abbruch oder sicher zurückgesetztem Speicherfehler entsteht kein Album.
- **Abnahmebezug:** [AK-05.1, AK-05.2, AK-05.3, AK-05.4, AK-05.5, AK-05.6](REQUIREMENTS.md#funktionale-kriterien) und [AK-05.7](REQUIREMENTS.md#ergänzende-kriterien-für-speicherfehler-und-unicode). Abbruch/Speicherfehler zusätzlich nach den gemeinsamen Qualitätskriterien unten.

### US-02 – Album anzeigen

Als Nutzerin möchte ich ein ausgewähltes Album mit seinen Fotos anzeigen, damit ich den Inhalt meiner Sammlung überblicken kann.

- **Bezug:** [UC-02](REQUIREMENTS.md#use-cases), [FA-06](REQUIREMENTS.md#funktionale-anforderungen), GR-13.
- **Umfang:** Zugehörige Fotoeinträge anzeigen; fehlende Anwendungskopien als Platzhalter behandeln und deren Metadaten erhalten. Ein Lese-/Speicherfehler darf nicht als leerer Bestand ausgegeben werden.
- **Abnahmebezug:** [AK-06.1](REQUIREMENTS.md#funktionale-kriterien), [AK-IMG-01](REQUIREMENTS.md#ergänzende-kriterien-für-speicherfehler-und-unicode) sowie [AK-NFA-05.1](REQUIREMENTS.md#qualitätskriterien) für die Vorschauleistung.

### US-03 – Album umbenennen

Als Nutzerin möchte ich ein Album umbenennen, damit sein Name weiterhin zum Inhalt passt.

- **Bezug:** [UC-03](REQUIREMENTS.md#use-cases), [FA-03](REQUIREMENTS.md#funktionale-anforderungen), GR-01/02.
- **Umfang:** Dieselbe Albumidentität und Fotozuordnungen erhalten; Namen mit denselben Regeln wie beim Erstellen prüfen. Der eigene unveränderte Name erzeugt keine Kollision. Bei Ablehnung oder Abbruch bleibt der bisherige Name bestehen.
- **Abnahmebezug:** [AK-03.1, AK-03.2](REQUIREMENTS.md#funktionale-kriterien); Fehler-/Abbruchfälle nach den gemeinsamen Qualitätskriterien.

### US-04 – Album löschen (v1.0)

Als Nutzerin möchte ich ein nicht mehr benötigtes Album nach einer Sicherheitsabfrage löschen, damit ich meine Sammlung bereinigen kann und die Löschfolgen vorher kenne.

- **Bezug:** [UC-04](REQUIREMENTS.md#use-cases), [FA-07](REQUIREMENTS.md#funktionale-anforderungen), GR-08/09/11/15.
- **Umfang:** Vor Bestätigung Album und Löschfolgen benennen. In v1.0 werden auch die enthaltenen FrameVault-Kopien und Fotometadaten gelöscht; externe Originale und andere Alben bleiben erhalten. Abbruch bleibt folgenlos. Fehler vor dem Commit, Bereinigung nach dem Commit und unklare Zustände sind nach D6 zu unterscheiden.
- **Abnahmebezug:** [AK-07.1, AK-07.2](REQUIREMENTS.md#funktionale-kriterien), [AK-07.3, AK-07.5](REQUIREMENTS.md#ergänzende-akzeptanzkriterien-für-v10-v11-und-migration) sowie die gemeinsamen D6-Qualitätskriterien. AK-07.4 gehört erst zu v1.1.

### US-05 – Fotos hinzufügen

Als Nutzerin möchte ich eine oder mehrere lokale Bilddateien zu einem bestehenden Album hinzufügen, damit ich meine Fotos dort sammeln und erfolgreiche sowie abgelehnte Importe nachvollziehen kann.

- **Bezug:** [UC-05](REQUIREMENTS.md#uc-05--foto-hinzufügen), [FA-02, FA-04, FA-10](REQUIREMENTS.md#funktionale-anforderungen), GR-03/04/05/06/11/12.
- **Umfang:** JPEG/PNG nach verarbeitbarem Inhalt und Größenlimit prüfen; Inhaltsduplikate und Kapazität je Album beachten. Mehrfachauswahl geordnet verarbeiten, gültige Einzelimporte erhalten und Ablehnungen je Datei erklären. Fehlgeschlagene Einzelimporte dürfen keine Teilzustände hinterlassen. Externe Originale bleiben unverändert; Titel/Beschreibung sind beim Import optional.
- **Abnahmebezug:** [AK-02.1, AK-02.2, AK-02.4, AK-04.1, AK-04.2, AK-04.3, AK-10.1, AK-10.2, AK-10.3, AK-10.4, AK-10.5, AK-11.3](REQUIREMENTS.md#funktionale-kriterien) und [AK-IMP-01](REQUIREMENTS.md#ergänzende-abnahmekriterien--letzte-fachliche-entscheidungen). AK-02.3 wird gemäß Versionshinweis erst mit v1.1 abgenommen.

### US-06 – Foto anzeigen

Als Nutzerin möchte ich ein ausgewähltes Foto in der Einzelansicht öffnen, damit ich es genauer betrachten kann.

- **Bezug:** [UC-06](REQUIREMENTS.md#use-cases), [FA-01](REQUIREMENTS.md#funktionale-anforderungen), GR-13 und UD-23.
- **Umfang:** Lesbaren Bildinhalt anzeigen; volle Auflösung erst beim Öffnen laden. Bei fehlender Anwendungskopie einen verständlichen Platzhalter anzeigen und den Eintrag samt Metadaten erhalten.
- **Abnahmebezug:** [AK-01.1](REQUIREMENTS.md#funktionale-kriterien) und [AK-IMG-01](REQUIREMENTS.md#ergänzende-kriterien-für-speicherfehler-und-unicode). Die Leistungsanforderung für die ersten 30 Vorschauen gehört zur Albumöffnung US-02, nicht zu einer neuen Zeitgrenze für die Einzelansicht.

### US-07 – Foto entfernen (v1.0)

Als Nutzerin möchte ich ein Foto nach einer eindeutigen Warnung aus seinem Album entfernen, damit ich meine Sammlung bereinigen kann, ohne die externe Originaldatei zu verlieren.

- **Bezug:** [UC-07](REQUIREMENTS.md#use-cases), [FA-08](REQUIREMENTS.md#funktionale-anforderungen), GR-09/11/15.
- **Umfang:** In v1.0 gehören Entfernung der einzigen Albumzuordnung, Löschung der FrameVault-Kopie und Metadaten zusammen. Erst nach bestätigter Warnung ändern; bei Abbruch nichts ändern. Fehler vor dem Commit, ausstehende Bereinigung und unklare Zustände nach D6 behandeln. Das Verhalten ab v1.1 ist davon getrennt.
- **Abnahmebezug:** [AK-08.2, AK-08.3, AK-08.4, AK-08.5, AK-08.6, AK-08.7](REQUIREMENTS.md#ergänzende-akzeptanzkriterien-für-v10-v11-und-migration). AK-08.1 benötigt Mehrfachzuordnung und gilt erst ab v1.1.

### US-08 – Beschreibung bearbeiten

Als Nutzerin möchte ich die Beschreibung eines Fotos eingeben, ändern oder leeren, damit ich den Bildinhalt mit eigenen Worten festhalten kann.

- **Bezug:** [UC-08](REQUIREMENTS.md#use-cases), [FA-09](REQUIREMENTS.md#funktionale-anforderungen), GR-07 und UD-15.
- **Umfang:** Bereinigte Beschreibung nach der bestehenden Codepoint-Grenze speichern; Leeren entfernt die Beschreibung. Ungültige Eingaben verändern den bisherigen Text nicht. Bildinhalt, Titel und Zuordnung bleiben erhalten.
- **Abnahmebezug:** [AK-09.1, AK-09.2, AK-09.3](REQUIREMENTS.md#funktionale-kriterien) und [AK-09.4](REQUIREMENTS.md#ergänzende-kriterien-für-speicherfehler-und-unicode).

### US-09 – Fototitel bearbeiten

Als Nutzerin möchte ich einem Foto einen eigenen Titel geben, ihn ändern oder entfernen, damit ich es in meiner Sammlung leichter wiedererkenne.

- **Bezug:** [UC-09](REQUIREMENTS.md#use-cases), [FA-11](REQUIREMENTS.md#funktionale-anforderungen), GR-10 und UD-15.
- **Umfang:** Optionalen Titel nach Bereinigung und Codepoint-Grenze speichern; Leeren entfernt ihn. Ungültige Eingaben erhalten den bisherigen Titel; Beschreibung, Bild und Zuordnung bleiben unverändert. Ein Import benötigt keinen eigenen Titel.
- **Abnahmebezug:** [AK-11.2, AK-11.3](REQUIREMENTS.md#funktionale-kriterien) und [AK-11.4](REQUIREMENTS.md#ergänzende-kriterien-für-speicherfehler-und-unicode). Die gemeinsame Titeländerung in mehreren Alben nach AK-11.1 gehört erst zu v1.1.

## Gemeinsame Qualitäts- und Fertigstellungsbedingungen

Die folgenden Anforderungen gelten ergänzend zu den Story-spezifischen AK; sie werden nicht durch neue User Stories oder neu formulierte Grenzwerte ersetzt:

| Bezug | Anwendung auf die Stories |
| --- | --- |
| NFA-01 / [AK-NFA-01.1](REQUIREMENTS.md#qualitätskriterien) | Zutreffende Fehlerhinweise für die jeweiligen Vorgänge, höchstens 50 Wörter. |
| NFA-02 / [AK-NFA-02.1, AK-NFA-02.2, AK-NFA-02.3](REQUIREMENTS.md#qualitätskriterien), [AK-PERSIST-01](REQUIREMENTS.md#ergänzende-abnahmekriterien--letzte-fachliche-entscheidungen) | Schreibende Stories US-01/03/04/05/07/08/09: Abbruch/Ablehnung, vollständiger Rollback, übernommene Änderung mit Bereinigung und Wiederherstellungsbedarf unterscheiden. Maßgeblich ist [D6](docs/DATENVERTRAG.md#5-konsistenz-und-wiederanlauf--gemeinsam-mit-lennart-konkretisieren). Lesen bleibt von der Schreibsperre zu unterscheiden. |
| NFA-03 / [AK-NFA-03.1](REQUIREMENTS.md#qualitätskriterien) | Fachregeln unabhängig von UI und realem Datei-/Netzwerkzugriff prüfen. |
| NFA-04 / [AK-NFA-04.1](REQUIREMENTS.md#qualitätskriterien) | Keine externe Übermittlung von Bild-/Metadaten ohne konkrete Freigabe; keine KI-Funktion im Produktumfang (UD-08). |
| NFA-05 / [AK-NFA-05.1](REQUIREMENTS.md#qualitätskriterien) | US-02: bei 1.000 Bildern mindestens neun von zehn definierten Läufen mit ersten 30 sichtbaren Vorschauen in höchstens 2.000 ms; Referenz und Messverfahren in [NFA-05.md](docs/NFA-05.md). |
| [AK-T-01](REQUIREMENTS.md#qualitätskriterien) | Reproduzierbarer Build/Test und dokumentierter Desktopstart auf Windows/macOS mit JDK 21. |

Eine Story ist erst abgeschlossen, wenn ihr gesamter Versionsumfang implementiert ist, die einschlägigen Normal-, Fehler-, Abbruch- und Grenzfälle mit passenden Nachweisen geprüft sind und die zugehörigen Änderungen fremdes Review, grüne CI und Merge durchlaufen haben. Bei speichernden Vorgängen ist der Zustand nach erneutem Laden beziehungsweise dem geforderten Wiederanlauf einzubeziehen. Unit-Tests ersetzen keine ausdrücklich verlangte Fenster-, Plattform- oder Performance-Abnahme.

## Abgrenzung zu v1.1, optionalen Aufgaben und TW-01

Mehrfachzuordnung und einmalige Bildspeicherung, andere Löschfolgen mit nicht zugeordneten Fotos, Tags/Filter sowie UC-10 bis UC-13 gehören zu [CR-1 für v1.1](CHANGE_REQUEST.md). Dafür ist die dortige Impact Analysis vor Umsetzung maßgeblich; die neun Kernstory-IDs bleiben erhalten und erhalten bei der Weiterentwicklung einen klaren Versionsbezug.

Die AK-02.3, AK-08.1, AK-11.1 und AK-07.4 sind hier ausdrücklich keine v1.0-Abnahmenachweise. Automatische Migration und „Datei reparieren“ sind optional. TW-01, die direkte globale Fotolöschung aus einem Album, bleibt ohne Auftraggeberfreigabe ausgeschlossen. Diese Abgrenzungen stammen aus [REQUIREMENTS.md](REQUIREMENTS.md#versionierung-und-abnahmegrenzen), nicht aus einer neuen Backlogentscheidung.
