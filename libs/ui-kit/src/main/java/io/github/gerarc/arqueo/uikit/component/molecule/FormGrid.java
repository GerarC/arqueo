package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * The label-and-field grid of a long form: one row per field with the label on the left (a click on it focuses the
 * field and screen readers read it with the field) and the field filling the rest. {@link FormRow} puts the label above
 * the field and suits a narrow panel; this suits a dialog or a page with many fields.
 */
public final class FormGrid extends GridPane {

    private int rows;

    public FormGrid() {
        super(M, S);
        ColumnConstraints labels = new ColumnConstraints();
        labels.setHalignment(HPos.LEFT);
        // The longest label sets the column: a label is never cut to make room for its field.
        labels.setMinWidth(Region.USE_PREF_SIZE);
        ColumnConstraints fields = new ColumnConstraints();
        fields.setHgrow(Priority.ALWAYS);
        getColumnConstraints().addAll(labels, fields);
        getStyleClass().add("uk-form-grid");
    }

    /** Adds a field with its label; returns the label so a caller can mark it. */
    public Label addField(String labelText, Node field) {
        Label label = new Label(labelText);
        label.setLabelFor(field);
        label.setOnMouseClicked(_ -> field.requestFocus());
        field.setAccessibleText(labelText);
        add(label, 0, rows);
        add(field, 1, rows++);
        return label;
    }

    /** Adds a node under the labels' column, aligned with the fields (a check box, a note). */
    public void addUnderLabels(Node node) {
        add(node, 1, rows++);
    }

    /** Adds a node across both columns (an explanation above the fields). */
    public void addWide(Node node) {
        add(node, 0, rows++, 2, 1);
    }
}
