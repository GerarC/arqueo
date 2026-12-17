package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.scene.control.Button;

/**
 * A quiet button that is only text ("Clear all", "Show all"): no frame until it is pointed at, in the accent colour.
 * For the action that sits beside a title or a row of chips, where a framed button would weigh as much as the content.
 */
public final class TextButton extends Button {

    public TextButton(String text, Runnable action) {
        super(text);
        getStyleClass().add("uk-link-button");
        setOnAction(_ -> action.run());
    }
}
