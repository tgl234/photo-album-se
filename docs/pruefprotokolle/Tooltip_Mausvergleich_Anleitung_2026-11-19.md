# #36 – physische Maus und Robot im selben Fenster vergleichen

**Vorbereitete Diagnose, kein ausgeführter Mac-Nachweis.** Hintergrund ist Lennarts Nachreview
auf `87a147b`: **0/5** native Mac-Läufe erfolgreich; erster Lauf zeigt den richtigen Tooltip für
Foto 1 und scheitert beim Austritt vor Foto 2, die anderen vier bereits beim ersten Austritt.
Vollständiger JavaFX-Verify: **363 bestanden, ein nativer Fehlschlag, zwei Mess-Opt-ins ausgelassen**.
Zeiger am Scrollbalken/Fokus korrekt, Szene ohne `MOUSE_MOVED`, FX-Pulse/Queue laufen weiter.
Mac 26.6.2 arm64, JBR 21.0.8, JavaFX 21.0.6, Skalierung 2×. Kein belegter Produktfehler.
[Nachreview](https://github.com/tgl234/photo-album-se/pull/36#pullrequestreview-5975446238).

## Checkout und Start

Den **im neuesten #36-Thread genannten endgültigen Commit** in einem separaten Checkout prüfen
(`git fetch origin refs/pull/36/head`, danach `git checkout --detach <genannter voller SHA>`).
`git rev-parse HEAD` zum Protokoll geben. #38 ist seit `19660ff` gemergt und in diesem Folgehead
integriert. Nicht den alten `87a147b` starten: dort fehlt die Vergleichsdiagnose.

Dasselbe **JBR/JDK 21 und denselben Terminal-/Maven-Startkontext** wie bei der fehlgeschlagenen
Probe verwenden. `JAVA_HOME` muss bereits auf dessen JDK-Wurzel zeigen. Der folgende Block prüft
genau dessen `bin/java` vor dem Wrapper; er wählt nicht unbemerkt einen anderen JDK-Anbieter.
Auf entsperrtem Mac mit physischer Maus/Trackpad, unveränderter Skalierung und genügend Platz
für die 1280×800-Szene starten. Fenster nicht verschieben, minimieren, skalieren oder scrollen.

```sh
(
    if [ -z "${JAVA_HOME:-}" ] || [ ! -x "$JAVA_HOME/bin/java" ]; then
        printf '%s\n' 'Bitte JAVA_HOME auf dasselbe JDK 21 wie im fehlgeschlagenen Lauf setzen.' >&2
        exit 1
    fi
    maus_java_info=$("$JAVA_HOME/bin/java" -XshowSettings:properties -version 2>&1) || exit 1
    maus_hauptversion=$(printf '%s\n' "$maus_java_info" |
        awk '$1 == "java.specification.version" && $2 == "=" { print $3 }')
    if [ "$maus_hauptversion" != '21' ]; then
        printf 'Abbruch: JDK 21 erforderlich, gefunden "%s".\n' "$maus_hauptversion" >&2
        exit 1
    fi
    export JAVA_HOME
    export PATH="$JAVA_HOME/bin:$PATH"
    ./mvnw -version || exit 1
    mkdir -p target || exit 1
    maus_log=$(mktemp -d target/tooltip-mausvergleich-XXXXXX) || exit 1
    git rev-parse HEAD > "$maus_log/commit.txt"
    ./mvnw -B test '-Dtest=KachelTooltipJavaFxTest#physischeUndRobotMausImSelbenFensterVergleichen' \
        -Dframevault.javafxTests=true -Dframevault.tooltipMausdiagnose=true -DreuseForks=false \
        > "$maus_log/diagnose.log" 2>&1
    maus_status=$?
    cat "$maus_log/diagnose.log"
    printf 'Diagnose-Exit: %s; Ausgabe: %s\n' "$maus_status" "$maus_log"
    exit "$maus_status"
)
```

Es werden nur die bisherigen 1.000 künstlichen Metadatensätze der Tooltip-Testklasse im Speicher
verwendet, kein eigener FrameVault-Bestand oder persönliche Bilder. Die zusätzliche Eigenschaft
aktiviert ausschließlich diese **separate manuell unterstützte Diagnose**, nie den normalen
nativen Test. Im Standard-Verify bleibt sie deaktiviert; der native Test bleibt mit JavaFX-Opt-in aktiv.

## Kurze Bewegungsfolge im einen Testfenster

Alle vier Phasen verwenden **dasselbe** Fenster, dieselbe Szene und dieselbe erste Fotokachel.
Blaue Markierung = Start, orange Markierung = Ziel. Die Ringe sind nicht am Layout beteiligt und
für Mausereignisse transparent. Start/Ziel: Kachelmitte und Mitte des vertikalen Scrollbalkens bei
40 % seiner Höhe; keine manuelle Änderung des Scrollstands. Menschliche Zieltoleranz 8 logische
Pixel, auch für den Robotvergleich; die engere Toleranz des nativen Abnahmetests bleibt unverändert.

1. **PHYSISCH KACHEL_ZU_BALKEN:** Physisch zur blauen Marke bewegen, Maus loslassen, **Enter**.
   Erst wenn der Fenstertitel „jetzt physisch“ anzeigt, ohne Klick zur orangen Marke bewegen und
   dort stehen lassen.
2. **ROBOT KACHEL_ZU_BALKEN:** Wieder physisch zur neuen blauen Startmarke, loslassen, **Enter**.
   Während „Robot bewegt“ keinerlei Maus-/Tastatureingabe. Robot fährt denselben Zielbereich an.
3. **ROBOT BALKEN_ZU_KACHEL:** Nun physisch zur blauen Balkenmarke, loslassen, **Enter**;
   die Rückbewegung zur orangen Kachelmarke allein dem Robot überlassen.
4. **PHYSISCH BALKEN_ZU_KACHEL:** Wieder zur blauen Balkenmarke, loslassen, **Enter**, nach dem
   Titelwechsel selbst zur orangen Kachelmarke bewegen und dort stehen lassen.

Zum Vorbereiten jeweils höchstens 90 Sekunden. Physische Zielbewegung höchstens 30 Sekunden,
Robot-Zielposition höchstens sechs Sekunden. Nach erreichter Zielposition bis zum passenden
Szenenereignis warten, spätestens nach sechs Sekunden mit fehlender Zustellung protokollieren.
Keine festen Sleeps; JUnit wartet, FX verarbeitet kurze Zustandsprüfungen/Pulse/Queue-Marker.
Fehlende Ereignisse werden als **Diagnoseergebnis** erfasst und nicht als bestandene native
Abnahme gewertet. Fehlende Vorbereitung/geschlossene Fenster führen zu einem unvollständigen Lauf.

## Benötigte Ausgabe und Bewertung

Bitte `commit.txt`, vollständige `diagnose.log` und die Maven-JDK-Ausgabe übergeben, außerdem
Angabe des Terminal-/IDE-Startkontexts und ob macOS die Eingabefreigabe für diesen Kontext hat.
Keine Freigabe-/Systemeinstellungen auf Verdacht ändern. Die Ausgabe enthält:

- JVM-/OS-/JavaFX-Version/PID und je Phase Soll-/Istposition, Fokus, Szenenfokus, Skalierung,
  Kachel-/Balkengeometrie, Hover/Tooltip und unmittelbar nach Robot gelesene Position.
- `MAUSVERGLEICH ERGEBNIS` für alle vier Phasen: getrennte `MOVED`-Zahlen für Szene/Kachel/Balken,
  Zustellung am richtigen Ziel, Fokusverlust/Geometriestabilität und Gültigkeit des Vergleichs,
  FX-Pulszahl/Queue-Antworten/maximaler Pulsabstand.
- `MAUSVERGLEICH EVENT`: monotone Nanosekunden seit Phasenbeginn, Ebene, Bildschirmposition,
  tatsächliches Ziel/Pick und Zuordnung zur Kachel/Balkenhierarchie. Höchstens letzte 128 Zeilen je
  Phase, Gesamtzähler bleiben vollständig, verworfene Trace-Zeilen werden gezählt. Ausgabe nach
  Phasenende, damit Konsolen-I/O die beobachtete Bewegung nicht blockiert.

Vergleich nur bei gültigem Start, Fokus ohne Unterbrechung und stabiler Geometrie bewerten.
Physisch Ereignisse, Robot keine: native Einspeisung/Fensterkontext vor Szene weiter untersuchen.
Beide keine: Fenster-/Eingabekontext prüfen; kein Tooltip-Fix daraus ableiten. Szene hat Ereignisse,
aber falsches Ziel: Geometrie/Picking prüfen. Szene am richtigen Ziel, dort keine Ereignisse:
Zustellung zum Zielknoten untersuchen. Kachelereignisse/Hover vorhanden, Tooltip fehlt: erst dann
Tooltipaktivierung prüfen. **Manuelle Vorbereitung/Enter können Aktivierung oder Tracking verändern**;
ein danach funktionierender Robot erklärt den ursprünglichen unbeaufsichtigten Fehler noch nicht.

Erst aus diesen Daten eine gezielte Korrektur ableiten. Danach sind **fünf frische native Mac-JVMs**
und der **vollständige JavaFX-Verify ohne manuelle Mithilfe/Diagnose-Opt-in** auf dem endgültigen
Commit erforderlich. [Native Befehle](../ENTWICKLUNG.md#native-maus--und-getrennte-tooltip-logikprüfung).
Standard-CI führt diese native Probe nicht aus. Der Mac-Reviewthread bleibt bis zur erfolgreichen
Gegenprobe offen; diese Anleitung behauptet keine bereits ausgeführte physische Mac-Prüfung.
