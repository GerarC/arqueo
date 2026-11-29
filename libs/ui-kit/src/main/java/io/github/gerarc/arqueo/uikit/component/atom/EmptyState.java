package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** A centred message for "nothing to show here", with an optional smaller hint under it. */
public final class EmptyState extends VBox {

    public EmptyState(String message, String hint) {
        getStyleClass().add("uk-empty-state");
        Label title = new Label(message);
        title.getStyleClass().add("uk-empty-title");
        title.setWrapText(true);
        getChildren().add(title);
        if (hint != null && !hint.isBlank()) {
            Label hintLabel = new Label(hint);
            hintLabel.getStyleClass().add("uk-empty-hint");
            hintLabel.setWrapText(true);
            getChildren().add(hintLabel);
        }
    }

    public EmptyState(String message) {
        this(message, null);
    }
}
