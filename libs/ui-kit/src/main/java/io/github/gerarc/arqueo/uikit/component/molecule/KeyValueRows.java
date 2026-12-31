package io.github.gerarc.arqueo.uikit.component.molecule;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.KeyValueRowsConstants.NAME_MIN_WIDTH;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.KeyValueRowsConstants.DIVIDED_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.KeyValueRowsConstants.ROW_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.KeyValueRowsConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.KeyValueRowsConstants.VALUE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A plain list of rows: the label on the left, the value on the right and an optional muted second value, with a
 * hairline between rows. It replaces the habit of giving every fact its own card or pill.
 */
public final class KeyValueRows extends VBox {

    public KeyValueRows() {
        getStyleClass().add(STYLE_CLASS);
    }

    /** Adds a row whose value is plain text. */
    public KeyValueRows add(String label, String value) {
        return add(label, valueLabel(value), null);
    }

    /** Adds a row with a value and a muted secondary text (a count, a date, a percentage). */
    public KeyValueRows add(String label, String value, String secondary) {
        return add(label, valueLabel(value), secondary);
    }

    /** Adds a row whose value is any node (an amount label, a status dot with text). */
    public KeyValueRows add(String label, Node value, String secondary) {
        Label name = new MutedLabel(label);
        // In a narrow panel the name takes a second line so the value is never cut.
        name.setWrapText(true);
        name.setMinWidth(NAME_MIN_WIDTH);
        if (value instanceof Region region) {
            region.setMinWidth(Region.USE_PREF_SIZE);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(S, name, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add(ROW_CLASS);
        if (secondary != null && !secondary.isBlank()) {
            Label second = new MutedLabel(secondary);
            second.getStyleClass().add("uk-text-caption");
            row.getChildren().add(second);
        }
        if (!getChildren().isEmpty()) {
            row.getStyleClass().add(DIVIDED_CLASS);
        }
        getChildren().add(row);
        return this;
    }

    public void clear() {
        getChildren().clear();
    }

    private static Label valueLabel(String value) {
        Label label = new Label(value);
        label.getStyleClass().add(VALUE_CLASS);
        return label;
    }
}
