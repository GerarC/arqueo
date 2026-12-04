package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.scene.layout.Priority;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import javafx.scene.layout.VBox;

/** A ruled panel: an optional title over a hairline, then the content (no box around it) and any content; an optional {@link Tone} adds a coloured left edge. */
public final class Card extends VBox {

    private final Label title = new Label();
    private final VBox body = new VBox();
    private final HBox header = new HBox(S);
    private final ObjectProperty<Tone> accent = new SimpleObjectProperty<>(this, "accent");

    public Card(String titleText, Node content, Tone accentTone) {
        getStyleClass().add("uk-card");
        title.getStyleClass().addAll("uk-card-title", "uk-panel-title");
        title.setText(titleText);
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        body.getStyleClass().add("uk-card-body");
        VBox.setVgrow(body, Priority.ALWAYS);
        header.getStyleClass().add("uk-panel-header");
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS);
        header.getChildren().add(title);
        if (titleText != null && !titleText.isBlank()) {
            getChildren().add(header);
        } else {
            getStyleClass().add("uk-card-plain");
        }
        if (content != null) {
            body.getChildren().add(content);
        }
        getChildren().add(body);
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

    /** Puts a control (a link-like button, a menu) at the end of the title line. */
    public Card action(Node node) {
        header.getChildren().add(node);
        return this;
    }

    public StringProperty titleProperty() {
        return title.textProperty();
    }

    public ObjectProperty<Tone> accentProperty() {
        return accent;
    }
}
