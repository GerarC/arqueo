package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * One form field with its label above, a hint below and room for an error message. {@link #setError(String)}
 * marks the row {@code :invalid} (the stylesheet draws the field border and the message in the danger colour);
 * a null or empty message clears it. The texts are translated by the caller.
 */
public final class FormRow extends VBox {

    private static final PseudoClass INVALID = PseudoClass.getPseudoClass("invalid");

    private final Label message = new Label();
    private final String hint;

    public FormRow(String labelText, Node field, String hintText) {
        super(XS);
        getStyleClass().add("uk-form-row");
        Label label = new Label(labelText);
        label.getStyleClass().add("uk-text-label");
        this.hint = hintText == null ? "" : hintText;
        message.getStyleClass().addAll("uk-muted", "uk-text-caption");
        message.setWrapText(true);
        getChildren().addAll(label, field, message);
        showHint();
    }

    public FormRow(String labelText, Node field) {
        this(labelText, field, null);
    }

    /** Shows the error in place of the hint and marks the row invalid; null or empty goes back to the hint. */
    public void setError(String error) {
        boolean failed = error != null && !error.isEmpty();
        pseudoClassStateChanged(INVALID, failed);
        if (failed) {
            message.setText(error);
            message.setVisible(true);
            message.setManaged(true);
        } else {
            showHint();
        }
    }

    private void showHint() {
        message.setText(hint);
        message.setVisible(!hint.isEmpty());
        message.setManaged(!hint.isEmpty());
    }
}
