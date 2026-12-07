# KI-Nachweis: Risikoanalyse für v1.1.0 (Tom)

- **Aufgabe:** `RISK_ANALYSIS.md` nach CR-1 fortschreiben: bisherige Risiken neu bewerten, neue Risiken aus CR-1, Quality Gates, Rollout/Migration/Rollback für Format 2.
- **Werkzeug:** Claude (Anthropic), Opus 5.5, über Claude Code.
- **Ergebnis:** Abschnitt 7 mit Neubewertung R-01 bis R-07, neuen Risiken R-08 bis R-12 und QG-1 bis QG-6 für v1.1.0; die v1.0-Abschnitte bleiben als freigegebene Historie unverändert.
- **Bewertung:** Grundlage sind die gemergten PRs #68 bis #73 und die Review-Befunde aus #70, #72 und #74 (am Code geprüft, z. B. dass neue Dialoge in #74 über `FrameVaultStil.dialog` laufen). Abnahmewerte (NFA-05, verify, AK) sind bewusst als „offen“ markiert und werden erst nach der Abnahme eingetragen.
- **Verworfen:** Die v1.0-Abschnitte zu überschreiben. Die Freigabe vom 02.12. bleibt nachvollziehbar; v1.1 bekommt einen eigenen Abschnitt.
- **Eigene Prüfung:** Tom liest den Entwurf gegen; Freigabe durch das Team nach der Abnahme.

## Nachtrag 06.12.2026 – Abnahmewerte eingetragen

- **Aufgabe:** Ergebnisse der Windows-Abnahme vom 06.12. in Abschnitt 7 übernehmen.
- **Ergebnis:** R-02 als eingetreten (NFA-05 Windows 8/10), R-03/R-06/R-10 mit den Abnahmeergebnissen belegt, R-13 (mehrzeiliger Titel durch Enter) neu, Status von QG-1 bis QG-6 und ein Entscheidungsvorschlag „ja, unter Bedingungen“.
- **Bewertung:** Alle Zahlen stammen aus Toms Terminalausgaben und den `serie.json` der Messungen. Die Einzelwerte stehen im [Abnahmeprotokoll](../pruefprotokolle/V1.1_Windows_Abnahme_2026-12-06.md). Die ungültige zweite NFA-05-Serie wird nicht als Ergebnis gewertet, aber genannt.
- **Verworfen:** NFA-05 so lange neu zu messen, bis eine Serie 9/10 ergibt. Das hätte das Ergebnis geschönt. Die Messung wurde nach der ersten gültigen Serie beendet.
- **Offen:** Die Freigabe durch das Team und die macOS-Gegenprobe.

## Nachtrag 06.12.2026 – Review Lennart und macOS-Abnahme

- **Aufgabe:** Lennarts zwei Reviewpunkte zu #75 umsetzen und die macOS-Ergebnisse aus #77 übernehmen.
- **Ergebnis:**
  - Der Rollback tauscht jetzt den ganzen Datenordner aus, statt über ihn zu kopieren.
  - QG-2 bis QG-5 enthalten die macOS-Werte.
  - §7.6 nennt die Abweichungen bei QG-2 (macOS, nativer Tooltip-Test) und QG-3 (Windows, NFA-05) als Ausnahme, die das Team ausdrücklich beschließen muss.
- **Bewertung:** Die macOS-Zahlen stammen aus Lennarts Protokoll in #77 und wurden nur übernommen, nicht neu gemessen. Dass der Tooltip-Fehlschlag den Ereignisweg betrifft und schon bei v1.0 offen war, steht so in seinem Protokoll.
