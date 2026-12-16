package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.StackPane;

/** A tab pane whose tabs cannot be closed and whose content keeps a gap below the tab header. */
public final class TabbedPane extends TabPane {
    private static final double TOP_GAP = 12;

    public TabbedPane() {
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
    }

    /** Adds a tab with the given title and content. */
    public Tab tab(String title, Node content) {
        StackPane padded = new StackPane(content);
        padded.setPadding(new Insets(TOP_GAP, 0, 0, 0));
        Tab tab = new Tab(title, padded);
        getTabs().add(tab);
        return tab;
    }
}
