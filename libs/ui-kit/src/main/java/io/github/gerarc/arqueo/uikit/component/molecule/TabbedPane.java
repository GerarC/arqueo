package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.StackPane;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.TabbedPaneConstants.BADGE_SEPARATOR;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.TabbedPaneConstants.CONTENT_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.TabbedPaneConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.TabbedPaneConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.TabbedPaneConstants.TITLE_KEY;

/**
 * A tab pane whose tabs cannot be closed and whose content keeps a gap below the tab header. A tab can carry an icon
 * and a count after its title.
 */
public final class TabbedPane extends TabPane {

    public TabbedPane() {
        getStyleClass().add(STYLE_CLASS);
        setTabClosingPolicy(TabClosingPolicy.UNAVAILABLE);
    }

    /** Adds a tab with the given title and content. */
    public Tab tab(String title, Node content) {
        return tab(title, content, null);
    }

    /** Adds a tab with a small icon before its title. */
    public Tab tab(String title, Node content, Icon icon) {
        StackPane padded = new StackPane(content);
        padded.getStyleClass().add(CONTENT_CLASS);
        Tab tab = new Tab(title, padded);
        tab.getProperties().put(TITLE_KEY, title);
        if (icon != null) {
            tab.setGraphic(icon.node(ICON_SIZE));
        }
        getTabs().add(tab);
        return tab;
    }

    /** Shows a count (or any short text) after the tab's title; null or blank removes it. */
    public void setBadge(Tab tab, String badge) {
        Object title = tab.getProperties().get(TITLE_KEY);
        if (title == null) {
            return;
        }
        boolean shown = badge != null && !badge.isBlank();
        tab.setText(shown ? title + BADGE_SEPARATOR + badge : (String) title);
    }
}
