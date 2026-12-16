package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/** A form laid out in two columns: the label of each field on the left and the field on the right. */
public final class FormGrid extends GridPane {
    private static final double H_GAP = 12;
    private static final double V_GAP = 8;

    public FormGrid() {
        setHgap(H_GAP);
        setVgap(V_GAP);
    }

    /** Adds a row with a label and its field. */
    public FormGrid row(String label, Node field) {
        addRow(getRowCount(), new Label(label), field);
        return this;
    }

    /** Adds a node that spans both columns (a note or a message). */
    public FormGrid wide(Node node) {
        add(node, 0, getRowCount(), 2, 1);
        return this;
    }
}
