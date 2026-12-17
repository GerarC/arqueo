package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.control.TitledPane;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CollapsiblePanelConstants.STYLE_CLASS;

/**
 * A titled panel that folds its content; collapsed by default. It is styled like the other titled parts of a page
 * (a flat title over a hairline, no box). Its state is {@code expandedProperty()}: a caller that wants it remembered
 * stores and restores that value.
 */
public final class CollapsiblePanel extends TitledPane {

    public CollapsiblePanel(String title, Node content, boolean expanded) {
        super(title, content);
        getStyleClass().add(STYLE_CLASS);
        setExpanded(expanded);
    }

    public CollapsiblePanel(String title, Node content) {
        this(title, content, false);
    }

    public StringProperty titleProperty() {
        return textProperty();
    }
}
