package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.Node;
import javafx.scene.control.ScrollPane;

/** A scroll pane with no background of its own, so the page it scrolls shows through; it follows the width. */
public final class PageScroll extends ScrollPane {

    public PageScroll() {
        setFitToWidth(true);
        getStyleClass().add("uk-page-scroll");
    }

    public PageScroll(Node content) {
        this();
        setContent(content);
    }
}
