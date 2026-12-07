package de.dhbw.framevault.ui;

import de.dhbw.framevault.application.AenderungsErgebnis;
import de.dhbw.framevault.application.SpeicherFehler;
import de.dhbw.framevault.domain.FotoBeschreibung;
import de.dhbw.framevault.domain.FotoTitel;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.concurrent.Task;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** Bearbeitet genau ein Fotofeld. Die Regeln und den Schreibzugriff übernimmt der Dienst. */
final class FotoTextFormular {
    enum Feld {
        TITEL("Titel", FotoTitel.MAX_LAENGE),
        BESCHREIBUNG("Beschreibung", FotoBeschreibung.MAX_LAENGE);

        private final String name;
        private final int grenze;

        Feld(String name, int grenze) {
            this.name = name;
            this.grenze = grenze;
        }
    }

    private FotoTextFormular() { }

    static Optional<AenderungsErgebnis<Photo>> zeigen(Window besitzer, Feld feld,
            String startwert, Executor worker, Function<String, AenderungsErgebnis<Photo>> speichern,
            ReadOnlyBooleanProperty schreibsperre, Runnable wiederherstellungSperren) {
        Dialog<AenderungsErgebnis<Photo>> dialog = new Dialog<>();
        dialog.setTitle(feld.name + " bearbeiten");
        FrameVaultStil.dialog(dialog, besitzer);
        TextInputControl eingabe = eingabefeld(feld, startwert);
        eingabe.setId("foto-text-eingabe");
        eingabe.setAccessibleText(feld.name);
        Label beschriftung = new Label(feld.name);
        beschriftung.setLabelFor(eingabe);

        Label laenge = new Label("Maximal " + feld.grenze + " Zeichen");
        laenge.getStyleClass().add("leiser-text");

        Label hinweis = new Label();
        hinweis.getStyleClass().add("formular-meldung");
        hinweis.setId("foto-text-hinweis");
        hinweis.setWrapText(true);
        hinweis.setMaxWidth(400);
        if (feld == Feld.TITEL && !startwert.equals(eingabe.getText())) {
            hinweis.setText("Beim Speichern werden Zeilenumbrüche und Tabulatoren im bisherigen Titel durch Leerzeichen ersetzt.");
        }
        hinweis.visibleProperty().bind(hinweis.textProperty().isNotEmpty());
        hinweis.managedProperty().bind(hinweis.visibleProperty());
        dialog.getDialogPane().setContent(new VBox(8, beschriftung, eingabe, laenge, hinweis));
        ButtonType speichernTyp = new ButtonType("Speichern", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().setAll(speichernTyp, ButtonType.CANCEL);
        Button speichernKnopf = (Button) dialog.getDialogPane().lookupButton(speichernTyp);
        speichernKnopf.setId("foto-text-speichern");
        speichernKnopf.getStyleClass().add("aktion-primaer");
        Node abbrechen = dialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        abbrechen.setId("foto-text-abbrechen");
        BooleanProperty speichert = new SimpleBooleanProperty(false);
        PseudoClass beschaeftigt = PseudoClass.getPseudoClass("beschaeftigt");
        speichert.addListener((q, alt, neu) -> hinweis.pseudoClassStateChanged(beschaeftigt, neu));
        speichernKnopf.disableProperty().bind(speichert.or(schreibsperre));
        eingabe.disableProperty().bind(speichernKnopf.disableProperty());
        abbrechen.disableProperty().bind(speichert);
        dialog.setResultConverter(typ -> null);
        dialog.setOnCloseRequest(ereignis -> {
            if (speichert.get()) {
                ereignis.consume();
            }
        });
        speichernKnopf.addEventFilter(ActionEvent.ACTION, ereignis -> {
            ereignis.consume();
            if (speichernKnopf.isDisabled()) {
                return;
            }
            String text = eingabe.getText();
            speichere(dialog, speichert, hinweis, worker, () -> speichern.apply(text), wiederherstellungSperren);
        });
        if (eingabe instanceof TextField titel) {
            titel.setOnAction(ereignis -> {
                ereignis.consume();
                speichernKnopf.fire();
            });
        }
        dialog.setOnShown(ereignis -> Platform.runLater(eingabe::requestFocus));
        return dialog.showAndWait();
    }

    private static TextInputControl eingabefeld(Feld feld, String startwert) {
        if (feld == Feld.TITEL) {
            TextField titel = new TextField(einzeilig(startwert));
            titel.setPrefColumnCount(32);
            titel.setTextFormatter(new TextFormatter<>(aenderung -> {
                String text = einzeilig(aenderung.getText());
                if (!text.equals(aenderung.getText())) {
                    aenderung.setText(text);
                    int position = aenderung.getRangeStart() + text.length();
                    aenderung.selectRange(position, position);
                }
                return aenderung;
            }));
            return titel;
        }
        TextArea beschreibung = new TextArea(startwert);
        beschreibung.setPrefColumnCount(32);
        beschreibung.setPrefRowCount(5);
        beschreibung.setWrapText(true);
        return beschreibung;
    }

    private static String einzeilig(String titel) {
        return titel.replaceAll("\\R|\\t", " ");
    }

    private static void speichere(Dialog<AenderungsErgebnis<Photo>> dialog, BooleanProperty speichert,
            Label hinweis, Executor worker, Supplier<AenderungsErgebnis<Photo>> auftrag,
            Runnable wiederherstellungSperren) {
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
            speichert.set(false);
            var ergebnis = task.getValue();
            if (ergebnis.uebernommen() || ergebnis instanceof AenderungsErgebnis.WiederherstellungErforderlich<?>) {
                dialog.setResult(ergebnis);
                dialog.close();
            } else if (ergebnis instanceof AenderungsErgebnis.NichtUebernommen<?> nein
                    && nein.grund() == AenderungsErgebnis.Grund.GESPERRT) {
                hinweis.setText(AenderungsMeldungen.VORUEBERGEHEND_GESPERRT);
            } else {
                hinweis.setText(AenderungsMeldungen.fehler(ergebnis, "Der Fototext wurde nicht gespeichert."));
            }
        });
        task.setOnFailed(ereignis -> {
            if (dialog.isShowing()) {
                fehlgeschlagen(speichert, hinweis, task.getException(), wiederherstellungSperren);
            }
        });
        speichert.set(true);
        hinweis.setText("Wird gespeichert …");
        try {
            worker.execute(task);
        } catch (RuntimeException fehler) {
            fehlgeschlagen(speichert, hinweis, fehler, wiederherstellungSperren);
        }
    }

    private static void fehlgeschlagen(BooleanProperty speichert, Label hinweis, Throwable fehler,
                                      Runnable wiederherstellungSperren) {
        if (fehler instanceof SpeicherFehler speicherfehler
                && speicherfehler.art() == SpeicherFehler.Art.UNKLARER_ZUSTAND) {
            wiederherstellungSperren.run();
            hinweis.setText(AenderungsMeldungen.WIEDERHERSTELLUNG);
        } else {
            hinweis.setText(meldung(fehler));
        }
        speichert.set(false);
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
