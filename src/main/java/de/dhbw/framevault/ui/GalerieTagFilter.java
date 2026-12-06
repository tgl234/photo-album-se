package de.dhbw.framevault.ui;

import de.dhbw.framevault.domain.AlbumId;
import de.dhbw.framevault.domain.Photo;
import de.dhbw.framevault.domain.RegelVerletzung;
import de.dhbw.framevault.domain.Tag;
import de.dhbw.framevault.domain.TagFilter;
import java.util.List;
import java.util.Objects;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Tagfilter auf dem bereits geladenen Album. Keine Datei- oder Bestandszugriffe. */
final class GalerieTagFilter extends VBox {
    private final TextField eingabe = new TextField();
    private final Label aktiv = new Label();
    private final Label fehler = new Label();
    private final HBox markierung;
    private TagFilter filter = TagFilter.keiner();
    private AlbumId album;

    GalerieTagFilter(Runnable neuAnzeigen) {
        super(4);
        eingabe.setId("tag-filter-eingabe");
        eingabe.setPromptText("Tag zum Filtern");
        eingabe.setAccessibleText("Album nach Tag filtern");
        eingabe.setPrefColumnCount(12);
        Button anwenden = new Button("Filtern");
        anwenden.setId("tag-filter-anwenden");
        Button aufheben = new Button("×");
        aufheben.setId("tag-filter-aufheben");
        aufheben.setAccessibleText("Tagfilter aufheben");
        markierung = new HBox(6, aktiv, aufheben);
        markierung.setAlignment(Pos.CENTER_LEFT);
        markierung.managedProperty().bind(markierung.visibleProperty());
        markierung.setVisible(false);

        fehler.setId("tag-filter-fehler");
        fehler.getStyleClass().add("warn-hinweis");
        fehler.setWrapText(true);
        fehler.visibleProperty().bind(fehler.textProperty().isNotEmpty());
        fehler.managedProperty().bind(fehler.visibleProperty());
        HBox bedienung = new HBox(8, eingabe, anwenden, markierung);
        bedienung.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(bedienung, fehler);

        anwenden.setOnAction(event -> {
            try {
                Tag tag = new Tag(eingabe.getText());
                filter = TagFilter.nach(tag);
                aktiv.setText(tag.wert());
                markierung.setVisible(true);
                fehler.setText("");
                neuAnzeigen.run();
            } catch (RegelVerletzung regel) {
                fehler.setText(regel.getMessage());
            }
            eingabe.requestFocus();
        });
        eingabe.setOnAction(event -> anwenden.fire());
        aufheben.setOnAction(event -> {
            aufheben();
            neuAnzeigen.run();
            eingabe.requestFocus();
        });
    }

    void albumWechseln(AlbumId neu) {
        if (!Objects.equals(album, neu)) {
            album = neu;
            aufheben();
        }
    }

    boolean istAktiv() {
        return filter.istAktiv();
    }

    List<Photo> fotosFiltern(List<Photo> fotos) {
        return filter.istAktiv() ? filter.anwenden(fotos, Photo::fotoTags) : fotos;
    }

    private void aufheben() {
        filter = filter.aufheben();
        markierung.setVisible(false);
        eingabe.clear();
        fehler.setText("");
    }
}
