# Photo Album – Anforderungen

Stand: 01.10.2026 · Version 0.5 · Status: Stakeholder, Systemgrenze, Use-Case-Analyse, Diagramm und ergänzte Beschreibung für Foto hinzufügen; mit Projektbeschreibung v3-2 abgeglichen

## Stakeholder und Systemgrenze

### Auftrag und Grundlage

Diese Fassung bearbeitet zwei Übungen aus `Block_2_Requirements_Engineering.pdf`: **gedruckte Folie 9 „Stakeholder-Matrix“** (PDF-Seite 8) und **Seite/Folie 13 „Use-Case-Analyse und Ableitung von Anforderungen“**. Die ergänzende Darstellung der Systemgrenze befindet sich auf PDF-Seite 9, gedruckte Folie 8. Das zu analysierende Use-Case-Diagramm ist auf PDF-Seite 14 vollständig sichtbar; auf PDF-Seite 12 sind Teile verdeckt.

**Projektziel:** Jugendliche und junge Erwachsene sollen mit Photo Album Fotoalben erstellen und ihre Fotos darin verwalten können.

**Maßgeblicher Projektauftrag:** `SE_II_1_Projektbeschreibung_Photo_Album_v3-2.pdf`, vollständig gelesen. Relevant sind insbesondere § 4 (Auftraggeberin), § 5.1 (Pflichtfunktionen), § 5.2 (Geschäftsregeln), § 6 (Technik) und § 7 (Requirements Engineering). Die Folien verwenden teilweise ältere Abschnittsnummern 4.1/4.2; in dieser Projektbeschreibung stehen Pflichtfunktionen und Geschäftsregeln unter 5.1/5.2.

**Quellenstatus:** Projektvorgaben sind verbindlich. Die Stakeholdergruppen stammen aus dem Auftrag und Block 2, PDF-S. 7. Einflussbewertungen und zusätzlich konkretisierte Anforderungen sind als Arbeitsentwurf zu verstehen. Interviews und Moodle-Antworten aus der Auftraggeber-Sprechstunde liegen nicht vor; solche Entscheidungen werden nicht behauptet.

### Stakeholder-Matrix

Interesse bezeichnet die Betroffenheit vom Ergebnis, Einfluss die Möglichkeit, Umfang oder Abnahme zu bestimmen. Die Zuordnung einer Anforderung nennt ihren spezifischen Ursprung in dieser Übung; sie behauptet keine empirisch nachgewiesene Exklusivität des Interesses.

| ID | Stakeholder | Interesse und Anliegen | Einfluss mit Begründung | Eigene Anforderung an das Projekt/System |
| --- | --- | --- | --- | --- |
| SH-01 | Primäre Nutzer:innen: Jugendliche und junge Erwachsene | **Hoch:** eigene Fotos in benannten Alben organisieren und wiederfinden. | **Hoch:** ihre Nutzung und ihr Feedback bestimmen, ob die Kernabläufe den Bedarf erfüllen. | Das System muss Nutzer:innen die Möglichkeit bieten, ein Album mit einem selbst gewählten Namen anzulegen. |
| SH-02 | Auftraggeberin: die Dozentin Dr. rer. nat. Ana Nicolaescu, in der Rolle des Unternehmens | **Hoch:** eine abnehmbare Kernanwendung und nachvollziehbare Entscheidungen innerhalb des vereinbarten Umfangs erhalten. | **Hoch:** legt fachliche Vorgaben fest, beantwortet Fragen für alle Teams und bewertet die Abnahme. | Das System muss das Anlegen und Anzeigen von Alben sowie das Hinzufügen von Fotos ohne Anbindung eines KI-Dienstes ermöglichen. |
| SH-03 | Entwicklungsteam | **Hoch:** Geschäftsregeln ändern und überprüfen können, ohne die Oberfläche oder reale Speicherdienste zu benötigen. | **Mittel:** entscheidet über die Umsetzung innerhalb der fachlichen Vorgaben. | Die Geschäftsregeln der Album- und Fotoverwaltung müssen durch automatisierte Tests ohne gestartete Oberfläche und ohne Zugriff auf das reale Dateisystem prüfbar sein. |
| SH-04 | Datenschutzverantwortliche | **Hoch:** Weitergabe von Fotos und Metadaten kontrollieren und den Schutz betroffener Personen berücksichtigen. | **Hoch:** bestimmt mit, unter welchen Bedingungen eine externe Datenverarbeitung zulässig ist. | Das System muss eine Übermittlung von Fotos oder zugehörigen Metadaten an einen externen Dienst verhindern, solange die Nutzerin oder der Nutzer die konkrete Übermittlung nicht ausdrücklich bestätigt hat. |
| SH-05 | Betrieb / technische Betreuung | **Hoch:** gespeicherte Alben bei Speicherfehlern konsistent halten und Fehler erkennen können. | **Mittel:** stellt Anforderungen an Speicheranbindung und Fehlerbehandlung. | Wenn das Speichern einer Albumänderung fehlschlägt, muss das System den zuvor gespeicherten Albumzustand unverändert erhalten. |

**Herkunft und Verbindlichkeit:** SH-01 ist Pflicht nach § 5.1. SH-02 folgt aus den Pflichtfunktionen und der ausdrücklich freiwilligen KI-Umsetzung (§§ 5.1/8). SH-05 konkretisiert den bei Fehlern unveränderten Zustand aus § 5.1. SH-03 ist ein Entwurf zur geforderten Testbarkeit (Projektbeschreibung §§ 6/10; Block 3, PDF-S. 8/12). SH-04 ist ein zusätzlicher Datenschutzvorschlag aus Block 2, PDF-S. 45/49; seine konkrete Freigaberegel muss fachlich abgestimmt werden. Er behauptet keine vollständige Erfüllung rechtlicher Anforderungen.

### Fachliche Systemgrenze

| Bereich | Einordnung | Umfang dieser Fassung |
| --- | --- | --- |
| Albumverwaltung | Im System, Pflicht (§ 5.1) | Alben erstellen, anzeigen, umbenennen und löschen. |
| Fotoverwaltung | Im System, Pflicht (§ 5.1) | Fotos einem Album hinzufügen, anzeigen und entfernen; einem Foto einen Titel bzw. eine Beschreibung geben. Physische Löschung separat präzisieren. |
| Geschäftsregeln und Fehlerbehandlung | Im System, Pflicht (§§ 5.1/5.2) | Leere/zu lange Albumnamen, Albumkapazität, Textlängen und Duplikate prüfen; bei definierten Fehlern fachliche Fehlermeldung und unveränderter Zustand. Konkrete Grenzen sind noch zu klären. |
| Oberfläche | Im System, Pflicht (§ 6) | Einfache, zweckmäßige Bedienung über JavaFX, Swing oder Konsole; Ansichten, Eingaben und Fehlermeldungen. Die Auswahl ist offen. |
| Eigene Speicheranbindung | Im System, Pflicht (§ 6) | Lokale Datenhaltung im Dateisystem; Format dokumentieren; Lesen, Schreiben und Fehlerbehandlung koordinieren. |
| Nutzer:innen | Außerhalb, aktive Akteure | Bedienen die Oberfläche und wählen Bilddateien aus. |
| Lokales Dateisystem | Außerhalb, erforderliche technische Schnittstelle | Liefert bzw. speichert Bilddateien und Albumdaten. Das Dateisystem selbst wird nicht entwickelt. |
| KI-Dienst | Außerhalb, optionale Schnittstelle | Könnte Beschreibungen vorschlagen. Umsetzung freiwillig; Komponentenentwurf und Eval-Set sind nach §§ 8/10 trotzdem erforderlich. Kein Anbieter gewählt. |
| Druck- und Bezahldienste | Bewusst außerhalb des Auftrags | Keine Druckbestellung, Druckdienstintegration oder Zahlungsabwicklung in dieser Fassung. |
| Benutzerverwaltung, Cloud, Chat, Datenbank und weitere externe APIs | Außerhalb des Pflichtumfangs (§ 6) | In dieser Fassung nicht eingeplant. Zusätzliche Technologien erfordern fachliche Begründung im ADR und eine CI ohne manuelle Installation. |

Damit sind die Pflichtfunktionen aus § 5.1 im Systemumfang enthalten. Die folgende Use-Case-Analyse ordnet sie fachlichen Zielen zu und leitet zunächst drei FA für „Foto hinzufügen“ ab. Die lokale Datenhaltung ist eine bestätigte Vorgabe, keine Annahme mehr. Der Wunsch nach mobiler Bedienung aus den Folien erweitert den Auftrag nicht um eine native Smartphone-App.

### Kontextdiagramm

```mermaid
flowchart LR
    U["Nutzer:innen"]
    FS[("Lokales Dateisystem")]
    KI["KI-Dienst · optional, nicht beschlossen"]
    AG["Auftraggeberin: Dozentin"]
    DEV["Entwicklungsteam"]
    DS["Datenschutzverantwortliche"]
    OPS["Betrieb / technische Betreuung"]

    subgraph SYSTEM["Systemgrenze: Photo Album"]
        APP["Albumverwaltung · Fotoverwaltung<br/>Geschäftsregeln · einfache Oberfläche<br/>lokale Speicheranbindung"]
    end

    U -->|"S-01: Eingaben, Dateiauswahl, Bestätigungen"| APP
    APP -->|"S-01: Ansichten, Ergebnisse, Fehler"| U
    APP -->|"S-02: Lese- und Schreibaufträge"| FS
    FS -->|"S-02: Daten, Ergebnisse, Speicherfehler"| APP
    APP -.->|"S-03 optional: freigegebene Bilddaten"| KI
    KI -.->|"S-03 optional: Vorschlag oder Fehler"| APP

    AG -.->|"Umfang und Abnahme"| APP
    DEV -.->|"Wartbarkeit und Testbarkeit"| APP
    DS -.->|"Datenschutzvorgaben"| APP
    OPS -.->|"Betriebs- und Speicheranforderungen"| APP

    subgraph OUT["Bewusst außerhalb des Auftrags · keine Anbindung"]
        PRINT["Druckdienst"]
        PAY["Bezahldienst"]
    end

    subgraph EXTRA["Nicht verpflichtend · in dieser Fassung nicht eingeplant"]
        X["Benutzerverwaltung · Cloud · Chat<br/>Datenbank · weitere externe APIs"]
    end
```

**Legende:** Durchgezogene Pfeile sind erforderliche Interaktionen über die Systemgrenze. Die gestrichelte S-03-Verbindung ist eine mögliche Erweiterung. Die übrigen gestrichelten Pfeile zeigen Anforderungseinfluss, keine technischen APIs oder zusätzlich zu bauenden Administrationsoberflächen. Die ausgeschlossenen bzw. nicht eingeplanten Zusatzfunktionen haben bewusst keine Verbindung zur Anwendung.

### Schnittstellen und relevante Fehlerfälle

| ID | Gegenüber und Datenfluss | Anforderung an die Grenze | Zu spezifizierende Fehlerfälle |
| --- | --- | --- | --- |
| S-01 | Nutzer:innen → Eingaben und Bestätigungen; System → Ansichten und Ergebnisanzeigen | Das System prüft Eingaben vor Zustandsänderungen und macht Ablehnungen sichtbar. | Ungültiger Albumname; keine Datei ausgewählt; Nutzer:in bricht einen Dialog ab. Die genauen Validierungsregeln folgen in den Use Cases. |
| S-02 | Lokales Dateisystem ↔ Bilddateien und Albumdaten | Das Speicherformat wird dokumentiert (§ 6). Die Anwendung behandelt Lese- und Schreibfehler; eine fehlgeschlagene Speicherung darf nicht als erfolgreich angezeigt werden. SH-05 schützt den bisherigen gespeicherten Zustand. | Datei fehlt oder ist nicht lesbar; Schreibrecht fehlt; Speichermedium voll; Daten sind beschädigt. |
| S-03 | Optionaler KI-Dienst: freigegebene Bilddaten → Dienst; Beschreibungsvorschlag → Anwendung | Nur bei beschlossener Erweiterung: SH-04 beachten, zulässige Daten festlegen, Vorschläge validieren und erst nach Bestätigung übernehmen. | Keine Freigabe; Dienst nicht erreichbar; Timeout; leere oder unzulässige Antwort. Zeitgrenze und konkretes Fallback sind noch festzulegen. |

## Use-Case-Analyse und Ableitung von Anforderungen

### Aufgabenbezug und Prüfung des Ausgangsdiagramms

Grundlage: Block 2, PDF-Seite 13 (Auftrag), PDF-Seite 14 (unverdecktes Ausgangsdiagramm, gedruckte Folie 12), PDF-Seite 15 (Ableitungsbeispiele) und Projektbeschreibung v3-2, §§ 5.1/5.2/6. Die SAE-Qualitätsregeln aus Block 2, PDF-Seite 11 verlangen ein fachliches Ziel, erkennbaren Nutzen und eine Benennung mit Verb. Das Diagramm zeigt Ziele und Beteiligte, keine zeitliche Reihenfolge.

**Fehlende Use Cases:** Album umbenennen, Album löschen, Foto anzeigen, Foto entfernen sowie Foto beschreiben (Titel bzw. Beschreibung vergeben). Die KI-Option ersetzt den verpflichtenden manuellen Beschreibungsablauf nicht.

| ID | Fachliches Nutzerziel | Ausgangsdiagramm | Abdeckung im korrigierten Modell |
| --- | --- | --- | --- |
| UC-01 | Album erstellen | Vorhanden | Neues benanntes Album anlegen. |
| UC-02 | Album anzeigen | Vorhanden | Ein vorhandenes Album mit seinen Fotos öffnen. |
| UC-03 | Album umbenennen | Fehlt | Namen eines vorhandenen Albums ändern. |
| UC-04 | Album löschen | Fehlt | Ein vorhandenes Album löschen; genaue Löschsemantik bleibt O-02. |
| UC-05 | Foto hinzufügen | Vorhanden | Eine ausgewählte Bilddatei einem bestehenden Album hinzufügen. Unten vollständig für diese Übung beschrieben. |
| UC-06 | Foto anzeigen | Fehlt | Ein Foto aus einem Album zur Betrachtung anzeigen. |
| UC-07 | Foto entfernen | Fehlt | Ein Foto aus einem Album entfernen; physische Löschung bleibt O-02. |
| UC-08 | Foto beschreiben | Fehlt | Einem Foto manuell einen Titel bzw. eine Beschreibung geben. |

Ungültige Eingaben und Fehlerbehandlung aus § 5.1 sind Bestandteil der betroffenen Abläufe. Sie bilden kein zusätzliches, eigenständiges Nutzerziel. Die Übersicht deckt damit den Pflichtumfang ab; neben UC-05 sind die übrigen Use Cases zunächst nur identifiziert, noch nicht vollständig beschrieben.

**Beziehungen und Akteure:**

| Prüfpunkt | Befund | Korrektur bzw. Modellentscheidung |
| --- | --- | --- |
| „Album erstellen“ → «include» → „Eingaben validieren“ | Die Pfeilrichtung entspricht einer Include-Beziehung. Fachlich ist die Zerlegung hier fragwürdig: „Eingaben validieren“ ist ein interner Prüfschritt ohne eigenständiges Nutzerziel; ein sinnvoll wiederverwendeter Teilablauf ist nicht ausgearbeitet. | Validierung als Systemschritt sowie Fehlerpfade der jeweiligen Use Cases beschreiben. Das technische Teilziel entfällt aus der fachlichen Übersicht. Include ist dadurch nicht generell verboten. |
| „Beschreibung per KI vorschlagen“ → «extend» → „Foto hinzufügen“ | Die Pfeilrichtung von der Erweiterung zum Basisfall ist korrekt. Die Beziehung wäre bei einem ausdrücklich vorgesehenen Erweiterungspunkt während des Imports möglich; dieser ist im Ausgangsmodell nicht beschrieben. Zugleich fehlt „Foto beschreiben“ als Pflichtziel. | Im Entwurf die KI-Option UC-08 zuordnen: Erweiterungspunkt „Beschreibung eingeben“, Bedingung „KI-Option umgesetzt und Vorschlag ausdrücklich angefordert“. Die manuelle Beschreibung bleibt ohne Erweiterung vollständig nutzbar; Annahme A-04. |
| Nutzer:in | Primärer Akteur: verfolgt das Ziel, eigene Alben und Fotos zu verwalten. | Außerhalb der Systemgrenze mit den acht Pflicht-Use-Cases verbinden. Keine Anmeldung voraussetzen; Benutzerverwaltung ist nicht verpflichtend. |
| Dateisystem | Unterstützender technischer Akteur, kein primärer Nutzer. Bei der bestehenden Systemgrenze liegt das Dateisystem außerhalb der Anwendung (S-02). Die eigene Speicheranbindung liegt innerhalb. | Als externen unterstützenden Akteur beibehalten. Würde das Dateisystem zum betrachteten System gehören, müsste es als interner Bestandteil aus der Akteurliste entfallen; das ist hier nicht die gewählte Grenze. |
| KI-Dienst | Optionaler unterstützender Systemakteur; nicht die Instanz, die das Nutzerziel festlegt. | Nur mit der optionalen KI-Erweiterung verbinden. Seine Darstellung macht die Umsetzung nicht zur Pflicht. |

**Zur Frage „Welcher Akteur ist falsch klassifiziert?“:** Das vollständig sichtbare Diagramm weist keine Primär-/Sekundärklassifikation aus. Ein eindeutiger Akteurfehler lässt sich daher bei unserer Systemgrenze nicht belegen. Insbesondere sind externe Systeme als UML-Akteure zulässig; die Rechtecknotation mit «actor» ist ebenfalls zulässig. Falsch wäre, das Dateisystem als primären Nutzer oder die interne Speicheranbindung als externen Akteur zu behandeln. Diese fachliche Einordnung ist die Korrektur, keine pauschale Streichung des Dateisystems. Grundlage: [OMG UML, ISO/IEC 19505-2, Abschnitt 16.3.1 „Actor“](https://www.omg.org/spec/UML/ISO/19505-2/PDF).

### Korrigiertes Use-Case-Diagramm

Das ausgearbeitete Diagramm orientiert sich am **monochromen Design der gedruckten Folie 12**: dunkle Konturen, hellgraue Ellipsen, menschlicher Akteur als Strichfigur, technische Akteure als Rechtecke und eine rechteckige Systemgrenze. Keine roten Akzente.

![Use-Case-Diagramm Photo Album](docs/design/use-case-photo-album.png)

Dateien: [SVG – skalierbar und bearbeitbar](docs/design/use-case-photo-album.svg) · [PNG – hochauflösend](docs/design/use-case-photo-album.png).

Die einzige Extend-Beziehung führt von OPT-01 zu UC-08. Eine zusätzliche Include-Beziehung wird nicht eingeführt, weil bislang kein fachlich begründeter, separat beschriebener gemeinsamer Teilablauf vorliegt. Validierungen bleiben Systemschritte.

<details>
<summary>Textdefinition des gleichen Modells (Mermaid)</summary>

```mermaid
flowchart LR
    USER["«actor» Nutzer:in<br/>primär"]
    FILES["«actor» Lokales Dateisystem<br/>unterstützend"]
    AI["«actor» KI-Dienst<br/>optional, unterstützend"]

    subgraph PHOTOALBUM["Photo Album"]
        UC01(["UC-01 Album erstellen"])
        UC02(["UC-02 Album anzeigen"])
        UC03(["UC-03 Album umbenennen"])
        UC04(["UC-04 Album löschen"])
        UC05(["UC-05 Foto hinzufügen"])
        UC06(["UC-06 Foto anzeigen"])
        UC07(["UC-07 Foto entfernen"])
        UC08(["UC-08 Foto beschreiben"])
        OPT01(["OPT-01 Beschreibung per KI vorschlagen<br/>optional, Umsetzung nicht beschlossen"])
        OPT01 -.->|"«extend» bei angefordertem KI-Vorschlag"| UC08
    end

    USER --- UC01
    USER --- UC02
    USER --- UC03
    USER --- UC04
    USER --- UC05
    USER --- UC06
    USER --- UC07
    USER --- UC08

    UC01 --- FILES
    UC02 --- FILES
    UC03 --- FILES
    UC04 --- FILES
    UC05 --- FILES
    UC06 --- FILES
    UC07 --- FILES
    UC08 --- FILES
    OPT01 --- AI
```

</details>

Darstellung in Mermaid mit Use-Case-Symbolen: Umrandung = Anwendung, abgerundete Ziele = Use Cases, Rechtecke mit «actor» = externe Rollen. Durchgezogene Linien zeigen Beteiligung, keine Datenfluss- oder Ablaufreihenfolge. Der gestrichelte Extend-Pfeil zeigt von der optionalen Erweiterung auf UC-08. Der Erweiterungspunkt liegt bei der Beschreibungseingabe; Ausführung nur bei umgesetzter KI-Option und ausdrücklicher Anforderung. Datenfreigabe und Übernahme des Vorschlags bleiben gesondert zu prüfen (SH-04/S-03). Das Dateisystem unterstützt Lesen bzw. Speichern; diese Infrastrukturhandlungen werden nicht zu fachlichen Use Cases aufgebläht.

### UC-05 – Foto hinzufügen

Separat lesbare Fassung: [Use-Case-Beschreibung Foto hinzufügen](docs/use-cases/UC-05-foto-hinzufuegen.md). Dieser Abschnitt ist die maßgebliche Fassung; das Einzeldokument ist bei Änderungen mitzuführen.

| Merkmal | Beschreibung |
| --- | --- |
| Ziel / Nutzen | Ein ausgewähltes Foto einem vorhandenen Album hinzufügen, damit es dort verwaltet und angezeigt werden kann. |
| Primärer Akteur | Nutzer:in. |
| Unterstützender Akteur | Lokales Dateisystem über S-02. Kein KI-Dienst im Pflichtablauf. |
| Bezug | SH-01 (Fotos organisieren), SH-02 (Kernfunktion ohne KI), SH-05 (konsistenter Speicherzustand); Projektbeschreibung §§ 5.1/5.2/6. |
| Vorbedingung V1 | Ein bestehendes Album ist geöffnet und als Ziel der Aktion eindeutig bestimmt; siehe A-03. |
| Auslöser | Die Nutzerin oder der Nutzer startet „Foto hinzufügen“ für dieses Album. |
| Erfolgsnachbedingung | Das ausgewählte Foto ist dem Zielalbum genau einmal zusätzlich zugeordnet und gespeichert. Es erscheint in dessen Ansicht; die Fotoanzahl ist gegenüber dem Ausgangszustand um eins erhöht. |
| Mindestgarantie bei Ablehnung / Fehler | Albumzuordnungen, Fotoanzahl und zuvor gespeicherter Albumzustand bleiben unverändert; eine fachliche Fehlermeldung nennt den Ablehnungs- bzw. Fehlergrund. |
| Noch offene Fachdetails | Erlaubte Dateitypen, maximale Albumkapazität und Definition von „identisch“ gemäß O-01. Diese beeinflussen Validierung und konkrete Testdaten, nicht die grundlegende Abfolge. |

#### Standardablauf (sechs Schritte)

| Schritt | Handelnder | Aktion |
| --- | --- | --- |
| S1 | System | Bietet die Auswahl einer lokalen Bilddatei für das geöffnete Zielalbum an. |
| S2 | Nutzer:in | Wählt eine Datei aus und bestätigt das Hinzufügen. |
| S3 | System | Liest die Datei und prüft ihre Verarbeitbarkeit sowie den Dateityp gegen die noch festzulegenden erlaubten Formate. Bei nicht lesbarer Datei folgt A2. |
| S4 | System | Prüft, ob im Zielalbum bereits ein identisches Foto enthalten ist und ob die vereinbarte Albumkapazität das Hinzufügen erlaubt. Bei einem Duplikat folgt A1. |
| S5 | System | Speichert das Foto und seine Zuordnung zum Zielalbum als fachlich zusammengehörige Änderung. Erst nach erfolgreichem Speichern gilt das Hinzufügen als erfolgreich. |
| S6 | System | Zeigt das hinzugefügte Foto in der geöffneten Albumansicht an; das Album enthält nun ein Foto mehr. |

Lesbarkeit, gültiges Format, freie Kapazität und Nichtvorhandensein eines Duplikats sind **Prüfergebnisse**, keine Voraussetzungen, die der Nutzer vorab garantieren muss. Ungültige Eingaben müssen den Ablauf erreichen können, damit das System sie ablehnt. Das Speicherformat und die technische Umsetzung der konsistenten Änderung werden im Entwurf festgelegt.

#### Alternativablauf A1 – Foto bereits im Zielalbum

Abzweig bei S4: Das System erkennt nach der noch zu bestätigenden Identitätsregel ein bereits enthaltenes Foto.

1. Das System lehnt das erneute Hinzufügen ab; S5 und S6 werden nicht ausgeführt.
2. Das System zeigt den fachlichen Hinweis „Das Foto ist bereits in diesem Album enthalten.“
3. Der Use Case endet ohne Änderung der Fotozuordnungen, der Anzahl oder des gespeicherten Albumzustands. Das Zielalbum bleibt geöffnet.

Eine erneute Dateiauswahl startet einen neuen Versuch. Die konkrete Identitätsregel bleibt O-01; gleicher Dateiname allein wird nicht stillschweigend als Identität festgelegt.

#### Alternativablauf A2 – Datei nicht lesbar

Abzweig bei S3: Die ausgewählte Datei kann nicht gelesen werden, beispielsweise weil sie inzwischen fehlt oder Leserechte fehlen.

1. Das System bricht das Hinzufügen ab; S4 bis S6 werden nicht ausgeführt.
2. Das System zeigt den fachlichen Hinweis „Die ausgewählte Datei kann nicht gelesen werden.“
3. Der Use Case endet ohne Änderung der Fotozuordnungen, der Anzahl oder des gespeicherten Albumzustands. Das Zielalbum bleibt geöffnet.

#### Weitere Fehler- und Abbruchfälle

Die zwei ausführlichen Alternativabläufe A1/A2 erfüllen die Übung. Die folgenden Fälle ergänzen die Beschreibung für den Projektumfang. Die Meldungstexte sind Formulierungsvorschläge; Grenzwerte und Identitätsregel bleiben offen.

| Fall | Abzweig / Bedingung | Systemreaktion und Endzustand |
| --- | --- | --- |
| A3 – Ungültige Bilddatei | S3: Die Datei ist kein verarbeitbares Bild oder hat ein nicht erlaubtes Format. | Hinzufügen ablehnen; „Die ausgewählte Datei ist kein unterstütztes, lesbares Bild.“ anzeigen. S4 bis S6 entfallen; Albumzustand bleibt unverändert. |
| A4 – Album voll | S4: Das Hinzufügen würde die vereinbarte maximale Fotoanzahl überschreiten. | Hinzufügen ablehnen; „Das Album hat die maximale Fotoanzahl erreicht.“ anzeigen. S5 und S6 entfallen; Albumzustand bleibt unverändert. |
| A5 – Speichern fehlgeschlagen | S5: Foto und Albumzuordnung können nicht vollständig gespeichert werden, beispielsweise wegen fehlenden Speicherplatzes oder Schreibrechten. | Hinzufügen als fehlgeschlagen melden: „Das Foto konnte nicht gespeichert werden.“ Kein Erfolg und kein zusätzliches Foto in der Albumansicht; zuvor gespeicherter Albumzustand bleibt erhalten. Teiländerungen dürfen nicht als gültige Albumänderung bestehen bleiben. |
| A6 – Dateiauswahl abgebrochen | S1/S2: Nutzer:in beendet die Auswahl ohne Bestätigung. | Zur geöffneten Albumansicht zurückkehren; keine Änderung und keine Fehlermeldung. S3 bis S6 entfallen. |

Nach jedem dieser Fälle bleibt das Zielalbum geöffnet. Ein weiterer Versuch startet den Use Case erneut. Die technischen Maßnahmen zum Erhalt des Speicherzustands werden im Architekturentwurf festgelegt.

#### Abgrenzung und Annahmen

Das Zielalbum muss bereits existieren. Das ist eine **Vorbedingung**, keine «include»- oder «extend»-Beziehung zu „Album erstellen“. Beim Hinzufügen wird weder jedes Mal ein Album erstellt noch der laufende Erstellungsvorgang erweitert. Titel und Beschreibung werden über UC-08 „Foto beschreiben“ vergeben; sie sind hier keine zusätzlichen Pflichtschritte. KI ist für diesen Use Case nicht erforderlich.

Die Beschränkung auf ein geöffnetes beziehungsweise aktuell ausgewähltes Album ist der Ablaufentwurf A-03 aus dem Folienbeispiel und noch fachlich zu bestätigen. Erlaubte Dateitypen, maximale Albumkapazität und Definition identischer Fotos bleiben unter O-01 offen; es werden keine konkreten Werte oder technischen Identitätsverfahren vorausgesetzt.

### Drei abgeleitete funktionale Anforderungen

Die IDs beginnen für dieses Projekt bei FA-01; die abweichenden Beispiel-IDs auf PDF-Seite 15 werden nicht übernommen. Jede Anforderung beschreibt **Systemverhalten**, keine Pflicht der Nutzerin oder des Nutzers.

| ID | Verbindlichkeit | Anforderung nach Satzschablone | Ableitung / Quelle | Beobachtbares Prüfergebnis |
| --- | --- | --- | --- | --- |
| FA-01 | muss | Nach erfolgreichem Hinzufügen muss das System das hinzugefügte Foto in der geöffneten Albumansicht anzeigen. | **Systemschritt UC-05/S6**; Erfolgsnachbedingung; § 5.1 und Block 2, PDF-S. 15. | Nach erfolgreichem Speichern ist das neue Foto im Zielalbum sichtbar. |
| FA-02 | muss | Wenn im Zielalbum bereits ein nach der vereinbarten Identitätsregel identisches Foto enthalten ist, muss das System das erneute Hinzufügen ablehnen, den Hinweis „Das Foto ist bereits in diesem Album enthalten.“ anzeigen und das Album unverändert lassen. | **Alternativablauf UC-05/A1**; §§ 5.1/5.2. | Ablehnung und fachlicher Hinweis; identische Fotozuordnungen, Fotoanzahl und gespeicherter Albumzustand wie vor dem Versuch. |
| FA-03 | muss im Ablaufentwurf A-03 | Das System muss das Hinzufügen eines Fotos auf ein bestehendes, aktuell geöffnetes Zielalbum beschränken. | **Vorbedingung UC-05/V1**; konkretisiert „zu einem Album“ aus § 5.1 nach dem Beispiel auf Block 2, PDF-S. 15. | Ohne bestehendes geöffnetes Zielalbum wird kein Foto hinzugefügt; bei erfüllter V1 kann die Dateiauswahl starten. |

FA-01 und FA-02 leiten sich aus dem Pflichtumfang ab. Bei FA-02 muss die Identitätsregel aus O-01 noch konkretisiert werden, bevor eindeutige Duplikat-Testdaten feststehen. FA-03 übernimmt ausdrücklich das Ablaufmodell der Folie; die Einschränkung auf ein **geöffnetes** Album ist keine zusätzliche, bereits protokollierte Auftraggeberentscheidung. Sie ist unter A-03 als Entwurfsannahme sichtbar.

Die drei Anforderungen erfüllen die geforderte Ableitung aus Systemschritt, Alternativablauf und Vorbedingung. Sie decken noch nicht sämtliche Systemschritte oder den vollständigen Pflichtumfang ab. Given/When/Then-Kriterien und weitere FA folgen in den nächsten Übungen.

## Auftraggeber-Entscheidungen

**Bestätigt durch den schriftlichen Projektauftrag:**

| ID | Festlegung | Quelle |
| --- | --- | --- |
| PA-01 | Die Dozentin ist Auftraggeberin; veröffentlichte Antworten gelten für alle Teams. | § 4, PDF-S. 2 |
| PA-02 | Album- und Fotoverwaltung sowie Behandlung ungültiger Eingaben/Fehler sind Pflicht, wie oben abgegrenzt. | § 5.1, PDF-S. 2 |
| PA-03 | Albumname darf nicht leer sein; Albumkapazität und Textlängen sind begrenzt; identische Fotos dürfen im selben Album nicht doppelt vorkommen. Konkrete Werte und Dateitypen bleiben zu erfragen. | § 5.2, PDF-S. 3 |
| PA-04 | Java 21, Maven oder Gradle mit Wrapper, JUnit 5, PR-basierte CI mit Build/Tests, geschützter main-Branch, einfache UI und lokale Dateispeicherung mit dokumentiertem Format. | § 6, PDF-S. 3 |
| PA-05 | KI-Komponentenentwurf und Eval-Set erforderlich; KI-Umsetzung freiwillig. | §§ 8/10, PDF-S. 3/4 |

Ein Sprechstundenprotokoll mit zusätzlichen verbindlichen Entscheidungen liegt noch nicht vor. In den Folien stehen 100 Fotos je Album, 100 Zeichen für Fototitel und 1–50 Zeichen für Albumnamen. Diese Angaben werden hier als **zu bestätigende Quellenhinweise** behandelt, weil § 5.2 ausdrücklich die Erhebung und Dokumentation der konkreten Werte verlangt. Für Beschreibungen, Dateitypen, Dateigröße und Fotoidentität werden keine Werte erfunden.

## Annahmen

- **A-01 – Stakeholderbewertung:** Interesse und Einfluss in der Matrix sind aus den beschriebenen Rollen abgeleitete Arbeitseinschätzungen. Sie wurden noch nicht durch Interviews bestätigt.
- **A-02 – Umfang des Entwurfs:** Nicht verpflichtende Zusatzfunktionen bleiben für diese Fassung uneingeplant. Die optionale KI-Schnittstelle wird sichtbar gehalten; eine Umsetzung ist damit nicht beschlossen.
- **A-03 – Zielalbum beim Hinzufügen:** UC-05 startet aus einem bestehenden geöffneten Album, entsprechend Block 2, PDF-S. 15. „Geöffnet“ meint das aktuell zur Bearbeitung ausgewählte Album; das funktioniert auch in einer Konsole. Dieser Ablaufentwurf begründet V1 und FA-03 und ist bei der fachlichen Abstimmung zu bestätigen. Er setzt kein Benutzerkonto voraus.
- **A-04 – Position der optionalen KI-Erweiterung:** OPT-01 erweitert „Foto beschreiben“ am Punkt „Beschreibung eingeben“, wenn die Funktion umgesetzt und ein Vorschlag ausdrücklich angefordert wird. Das ist eine Modellentscheidung zur Übung, keine beschlossene KI-Implementierung.

Die frühere Annahme lokaler Dateispeicherung ist durch PA-04 bestätigt und entfällt als offene Annahme.

### Offene Fachfragen und Teamentscheidungen

| ID | Offener Punkt | Klärung / Zuständigkeit |
| --- | --- | --- |
| O-01 | Welche Maximalwerte gelten für Albumname, Fotoanzahl, Titel und Beschreibung; wie werden Zeichen/Leerzeichen gezählt; was bedeutet „identisch“ und welche Dateitypen sind zulässig? | Auftraggeberin bzw. veröffentlichte Moodle-Antworten nach § 5.2. Die Werte aus den Folien ausdrücklich abgleichen und danach mit Quelle als Entscheidung dokumentieren. |
| O-02 | Was bedeutet „Foto entfernen“ bzw. „Album löschen“ für mehrfach zugeordnete Fotos, gespeicherte Kopien und Originaldateien? | Auftraggeberin: Block 2, PDF-S. 30/32 und Block 3, PDF-S. 25 in einer widerspruchsfreien Löschregel zusammenführen; Fehlerfälle und Bestätigung festlegen. |
| O-03 | Welche zulässige UI, welches Build-Werkzeug und Dateiformat wählt das Team; bleibt KI bei einem Entwurf oder wird sie umgesetzt? | Teamentscheidung innerhalb von § 6; Begründungen dokumentieren. Falls KI umgesetzt wird, Datenfreigabe, Qualitätsziele und Fehlerverhalten mit der Auftraggeberin konkretisieren. |

Bei der weiteren Stakeholdererhebung sind auch abgebildete Personen, Eltern minderjähriger Nutzer:innen und Support zu berücksichtigen (Block 2, PDF-S. 7). Ihre eigenständigen Bedarfe sind noch nicht erhoben; daraus werden hier keine zusätzlichen Funktionen abgeleitet.

## KI und Sicherheit

Dieser Abschnitt ist nach § 7 auch ohne implementierte KI-Funktion erforderlich. Für den aktuellen Kontextentwurf gilt:

- Der Systemumfang verlangt keine Übermittlung von Fotos an einen externen Dienst. SH-04 formuliert eine Freigaberegel für eine mögliche spätere Anbindung; ihre konkrete Ausgestaltung ist noch abzustimmen.
- Dateieingaben müssen validiert und fachliche Fehler ohne Zustandsänderung behandelt werden (§ 5.1). § 10 verlangt später Security-Tests für Dateieingaben.
- Bilddaten, Dateinamen, Metadaten und externe Beschreibungstexte sind Daten und dürfen keine Anweisungen oder Berechtigungen für die Anwendung erzeugen (Block 2, PDF-S. 49).
- Der spätere KI-Entwurf beschreibt Port, Adapter und technisch durchgesetzte Schutzregeln. Dazu gehören zulässige Daten, Eingabe-/Ausgabeprüfung, menschliche Bestätigung und Verhalten bei Ausfall. Es werden jetzt weder Agenten-Tools noch ein KI-Anbieter festgelegt.

## Bearbeitungsstand

- [x] Mindestens vier Stakeholder mit Interesse und Einfluss beschrieben.
- [x] Pro Stakeholder einen eigenständigen, zugeordneten Anforderungsvorschlag formuliert.
- [x] Systeminneres, externe Schnittstellen und bewusste Ausschlüsse im Kontextdiagramm dargestellt.
- [x] Quellen, Entwurfsannahmen und offene Entscheidungen kenntlich gemacht.
- [x] Alle sieben Seiten der Projektbeschreibung gelesen und den Entwurf mit §§ 4–8 abgeglichen.
- [x] Ausgangsdiagramm aus Block 2, Seite 13/14 gegen den Pflichtumfang geprüft; fehlende Use Cases, Beziehungen und Akteurrollen begründet.
- [x] Korrigiertes Use-Case-Diagramm mit acht Pflichtzielen und gekennzeichneter KI-Option ergänzt.
- [x] UC-05 „Foto hinzufügen“ mit Vor-/Nachbedingungen, sechs Standardschritten und zwei Alternativabläufen beschrieben.
- [x] FA-01 bis FA-03 jeweils aus Systemschritt, Alternativablauf und Vorbedingung abgeleitet.
- [ ] Ergänzende Anforderungen, Stakeholderbewertungen und konkrete Geschäftsregeln mit Team/Auftraggeberin abstimmen.
- [ ] Übernahme in das Projekt-Repository und Commit. In diesem Ordner ist bislang kein Git-Repository eingerichtet.

Die Übungen aus Folie 9 und Seite 13 sind als Dokumententwurf ausgearbeitet. Für die vollständige Block-2-v1 fehlen insbesondere die Ergänzung auf insgesamt 6–10 FA, 3–5 messbare NFA, ein zweiter vollständig beschriebener Use Case, die übrigen Fehler-/Abbruchpfade, Given/When/Then-Kriterien, UI-Prototyp, Peer Review und `AI_USAGE.md`. Diese gehören zu den nachfolgenden Übungen des Blocks.
