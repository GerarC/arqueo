package io.github.gerarc.arqueo.uikit.component.atom;

import javafx.beans.property.StringProperty;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.EmptyStateConstants.HINT_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.EmptyStateConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.atom.utils.constants.EmptyStateConstants.TITLE_CLASS;

/** A centred message for "nothing to show here", with an optional smaller hint under it. */
public final class EmptyState extends VBox {

    private final Label title = new Label();
    private final Label hint = new Label();

    public EmptyState(String message, String hint) {
        getStyleClass().add(STYLE_CLASS);
        title.getStyleClass().add(TITLE_CLASS);
        title.setWrapText(true);
        title.setText(message);
        this.hint.getStyleClass().add(HINT_CLASS);
        this.hint.setWrapText(true);
        // The hint takes no room while it is empty.
        this.hint.visibleProperty().bind(this.hint.textProperty().isNotEmpty());
        this.hint.managedProperty().bind(this.hint.visibleProperty());
        setHint(hint);
        getChildren().addAll(title, this.hint);
    }

    public EmptyState(String message) {
        this(message, null);
    }

    public StringProperty messageProperty() {
        return title.textProperty();
    }

    public void setMessage(String message) {
        title.setText(message);
    }

    public StringProperty hintProperty() {
        return hint.textProperty();
    }

    /** Sets the hint under the message; null or blank hides it. */
    public void setHint(String text) {
        hint.setText(text == null || text.isBlank() ? "" : text);
    }
}
