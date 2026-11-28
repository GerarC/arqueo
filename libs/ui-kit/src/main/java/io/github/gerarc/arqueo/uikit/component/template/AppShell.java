package io.github.gerarc.arqueo.uikit.component.template;

import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;

/**
 * The frame of a window: a top bar, a navigation panel on the left (resizable through a divider), the main
 * content in the centre and a bottom panel. Any of the four may be null.
 */
public final class AppShell extends BorderPane {

    private static final double DEFAULT_NAV_RATIO = 0.24;

    public AppShell(Node top, Node navigation, Node center, Node bottom) {
        setTop(top);
        setBottom(bottom);
        if (navigation == null) {
            setCenter(center);
            return;
        }
        SplitPane split = new SplitPane(navigation, center);
        SplitPane.setResizableWithParent(navigation, false);
        split.setDividerPositions(DEFAULT_NAV_RATIO);
        setCenter(split);
    }
}
