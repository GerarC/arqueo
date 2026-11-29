package io.github.gerarc.arqueo.uikit.component.template;

import javafx.scene.Node;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;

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
        if (navigation instanceof Region panel && panel.getPrefWidth() > 0) {
            // A navigation panel with a preferred width gets that width once the window is laid out.
            boolean[] placed = {false};
            split.widthProperty().addListener((observable, previous, width) -> {
                if (!placed[0] && width.doubleValue() > 0) {
                    placed[0] = true;
                    split.setDividerPositions(panel.getPrefWidth() / width.doubleValue());
                }
            });
        }
    }
}
