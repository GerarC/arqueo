package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.control.TitledPane;

/** A titled panel that folds its content; collapsed by default. */
public final class CollapsiblePanel extends TitledPane {

    public CollapsiblePanel(String title, Node content) {
        super(title, content);
        setExpanded(false);
    }

    public StringProperty titleProperty() {
        return textProperty();
    }
}
