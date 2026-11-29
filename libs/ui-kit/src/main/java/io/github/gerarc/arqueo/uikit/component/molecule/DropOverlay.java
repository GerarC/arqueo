package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/**
 * A translucent message that covers a content node while files are dragged over the window. It starts hidden,
 * does not take mouse events, and is shown or hidden by {@code FileDrop} (or by any caller).
 */
public final class DropOverlay extends StackPane {

    private final Label message = new Label();

    public DropOverlay(String text) {
        getStyleClass().add("uk-drop-overlay");
        message.setText(text);
        message.getStyleClass().add("uk-drop-overlay-message");
        setAlignment(Pos.CENTER);
        getChildren().add(message);
        setMouseTransparent(true);
        setVisible(false);
    }

    /** Stacks the overlay over the content and returns the stack, to be used instead of the content. */
    public StackPane over(Node content) {
        return new StackPane(content, this);
    }
}
