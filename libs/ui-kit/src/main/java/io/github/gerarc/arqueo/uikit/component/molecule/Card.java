package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** A bordered surface with a title and any content; an optional {@link Tone} adds a coloured left edge. */
public final class Card extends VBox {

    private final Label title = new Label();
    private final ObjectProperty<Tone> accent = new SimpleObjectProperty<>(this, "accent");

    public Card(String titleText, Node content, Tone accentTone) {
        getStyleClass().add("uk-card");
        title.getStyleClass().add("uk-card-title");
        title.setText(titleText);
        title.setWrapText(true);
        getChildren().add(title);
        if (content != null) {
            getChildren().add(content);
        }
        accent.addListener((observable, previous, current) -> {
            Tone.applyTo(this, current);
            getStyleClass().remove("uk-accented");
            if (current != null) {
                getStyleClass().add("uk-accented");
            }
        });
        accent.set(accentTone);
    }

    public Card(String titleText, Node content) {
        this(titleText, content, null);
    }

    public StringProperty titleProperty() {
        return title.textProperty();
    }

    public ObjectProperty<Tone> accentProperty() {
        return accent;
    }
}
