package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Bearbeitet genau ein Fotofeld. Die Regeln und den Schreibzugriff übernimmt der Dienst. */
final class FotoTextFormular {
    private FotoTextFormular() { }

    static Optional<AenderungsErgebnis<Photo>> zeigen(Window besitzer, String feld, int grenze,
            int zeilen, String startwert, Executor worker, Function<String, AenderungsErgebnis<Photo>> speichern) {
        Dialog<AenderungsErgebnis<Photo>> dialog = new Dialog<>();
        dialog.setTitle(feld + " bearbeiten");
        if (besitzer != null) {
            dialog.initOwner(besitzer);
        }
        TextArea eingabe = new TextArea(startwert);
        eingabe.setId("foto-text-eingabe");
        eingabe.setAccessibleText(feld);
        eingabe.setPrefColumnCount(32);
        eingabe.setPrefRowCount(zeilen);
        eingabe.setWrapText(true);
        Label beschriftung = new Label(feld + " (optional, höchstens " + grenze + " Zeichen)");
        beschriftung.setLabelFor(eingabe);

        Label hinweis = new Label();
        hinweis.setId("foto-text-hinweis");
        hinweis.setWrapText(true);
        hinweis.setMaxWidth(400);
        hinweis.visibleProperty().bind(hinweis.textProperty().isNotEmpty());
        hinweis.managedProperty().bind(hinweis.visibleProperty());
        dialog.getDialogPane().setContent(new VBox(8, beschriftung, eingabe, hinweis));
        ButtonType speichernTyp = new ButtonType("Speichern", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().setAll(speichernTyp, ButtonType.CANCEL);
        Node speichernKnopf = dialog.getDialogPane().lookupButton(speichernTyp);
        speichernKnopf.setId("foto-text-speichern");
        Node abbrechen = dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        abbrechen.setId("foto-text-abbrechen");
        eingabe.disableProperty().bind(speichernKnopf.disableProperty());
        abbrechen.disableProperty().bind(speichernKnopf.disableProperty());
        dialog.setResultConverter(typ -> null);
        dialog.setOnCloseRequest(ereignis -> {
            if (speichernKnopf.isDisabled()) {
                ereignis.consume();
            }
        });
        speichernKnopf.addEventFilter(ActionEvent.ACTION, ereignis -> {
            ereignis.consume();
            if (speichernKnopf.isDisabled()) {
                return;
            }
            String text = eingabe.getText();
            speichere(dialog, speichernKnopf, hinweis, worker, () -> speichern.apply(text));
        });
        dialog.setOnShown(ereignis -> Platform.runLater(eingabe::requestFocus));
        return dialog.showAndWait();
    }

    private static void speichere(Dialog<AenderungsErgebnis<Photo>> dialog, Node speichern,
            Label hinweis, Executor worker, Supplier<AenderungsErgebnis<Photo>> auftrag) {
        Task<AenderungsErgebnis<Photo>> task = new Task<>() {
            @Override
            protected AenderungsErgebnis<Photo> call() {
                return auftrag.get();
            }
        };
        task.setOnSucceeded(ereignis -> {
            if (!dialog.isShowing()) {
                return;
            }
            speichern.setDisable(false);
            var ergebnis = task.getValue();
            if (ergebnis.uebernommen() || ergebnis instanceof AenderungsErgebnis.WiederherstellungErforderlich<?>) {
                dialog.setResult(ergebnis);
                dialog.close();
            } else if (ergebnis instanceof AenderungsErgebnis.NichtUebernommen<?> nein
                    && nein.grund() == AenderungsErgebnis.Grund.GESPERRT) {
                hinweis.setText("Die Daten sind gerade gesperrt. Bitte versuche es erneut. "
                        + "Falls die Sperre bleibt, starte FrameVault neu.");
            } else {
                hinweis.setText(AenderungsMeldungen.fehler(ergebnis, "Der Fototext wurde nicht gespeichert."));
            }
        });
        task.setOnFailed(ereignis -> {
            if (dialog.isShowing()) {
                speichern.setDisable(false);
                hinweis.setText(meldung(task.getException()));
            }
        });
        speichern.setDisable(true);
        hinweis.setText("Wird gespeichert …");
        try {
            worker.execute(task);
        } catch (RuntimeException fehler) {
            speichern.setDisable(false);
            hinweis.setText(meldung(fehler));
        }
    }

    private static String meldung(Throwable fehler) {
        if (fehler instanceof RegelVerletzung regel) {
            return switch (regel.art()) {
                case TITEL_ZU_LANG, BESCHREIBUNG_ZU_LANG -> regel.getMessage();
                case FOTO_NICHT_GEFUNDEN -> "Das Foto ist nicht mehr vorhanden. Bitte schließe das Formular "
                        + "und lade das Album erneut.";
                default -> "Der Fototext wurde nicht gespeichert. Bitte prüfe die Eingabe.";
            };
        }
        if (fehler instanceof SpeicherFehler speicherfehler) {
            return AlbumNavigationModell.grund(speicherfehler);
        }
        return "Der Fototext konnte nicht gespeichert werden. Bitte versuche es erneut.";
    }
}
