package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.INVALID;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.LABEL_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.MESSAGE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.MESSAGE_HEIGHT;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.REQUIRED_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.REQUIRED_MARK;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.FormRowConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * One form field with its label above (a click on it focuses the field and screen readers read it with the field), a
 * hint below and room for an error message. The message line always keeps its height, so showing an error does not
 * move the rest of the form. {@link #setError(String)} marks the row {@code :invalid} (the stylesheet draws the field
 * border and the message in the danger colour); a null or empty message clears it. {@link #setRequired(boolean)} adds a
 * mark after the label. The texts are translated by the caller.
 */
public final class FormRow extends VBox {

    private final Label label;
    private final Label requiredMark = new Label(REQUIRED_MARK);
    private final MutedLabel message = new MutedLabel(null, true);
    private final Node field;
    private final String labelText;
    private String hint;

    public FormRow(String labelText, Node field, String hintText) {
        super(XS);
        this.field = field;
        this.labelText = labelText;
        this.hint = hintText == null ? "" : hintText;
        getStyleClass().add(STYLE_CLASS);
        label = new Label(labelText);
        label.getStyleClass().add(LABEL_CLASS);
        label.setLabelFor(field);
        label.setOnMouseClicked(event -> field.requestFocus());
        requiredMark.getStyleClass().addAll(REQUIRED_CLASS, LABEL_CLASS);
        requiredMark.setVisible(false);
        requiredMark.setManaged(false);
        message.getStyleClass().addAll(MESSAGE_CLASS, "uk-text-caption");
        message.setMinHeight(MESSAGE_HEIGHT);
        getChildren().addAll(new HBox(XS, label, requiredMark), field, message);
        field.setAccessibleText(labelText);
        showHint();
    }

    public FormRow(String labelText, Node field) {
        this(labelText, field, null);
    }

    /** Changes the hint shown under the field while there is no error. */
    public void setHint(String hintText) {
        this.hint = hintText == null ? "" : hintText;
        if (!isInvalid()) {
            showHint();
        }
    }

    /** Marks the field as required with a mark after the label (and tells screen readers). */
    public void setRequired(boolean required) {
        requiredMark.setVisible(required);
        requiredMark.setManaged(required);
        field.setAccessibleText(required ? labelText + ", " + KitTexts.get(KitText.REQUIRED) : labelText);
    }

    /** Shows the error in place of the hint and marks the row invalid; null or empty goes back to the hint. */
    public void setError(String error) {
        boolean failed = error != null && !error.isEmpty();
        pseudoClassStateChanged(INVALID, failed);
        if (failed) {
            message.setText(error);
            field.setAccessibleHelp(error);
        } else {
            showHint();
        }
    }

    private boolean isInvalid() {
        return getPseudoClassStates().contains(INVALID);
    }

    private void showHint() {
        message.setText(hint);
        field.setAccessibleHelp(hint.isEmpty() ? null : hint);
    }
}
