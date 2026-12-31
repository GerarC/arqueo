package io.github.gerarc.arqueo.uikit.component.molecule.utils;

import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import javafx.scene.Node;
import javafx.scene.control.Button;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.FOLDED_MARK;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.HEADING_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.OPEN_MARK;

/** The heading of a group of menu entries: clicking it folds or unfolds them. */
public final class ToggleGroupHeading {

    private final String text;
    private final Button button = new Button();
    private final List<Node> entries = new ArrayList<>();
    private boolean open;

    public ToggleGroupHeading(String text) {
        this.text = text;
        button.getStyleClass().add(HEADING_CLASS);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> open(!open));
        open(false);
    }

    public Button button() {
        return button;
    }

    public void add(Node entry) {
        entries.add(entry);
        Nodes.show(entry, open);
    }

    public void open(boolean shown) {
        open = shown;
        button.setText((shown ? OPEN_MARK : FOLDED_MARK) + text);
        button.setAccessibleText(text);
        entries.forEach(entry -> Nodes.show(entry, shown));
    }
}
