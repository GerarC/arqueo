package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.NavMenu;
import java.util.List;
import java.util.function.Function;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

/**
 * Which view the centre shows. The accounts content (year overview or one account) is the default; the other views
 * replace it, and the accounts content is remembered while they are on screen.
 */
public final class ViewSwitcher {

    private final StackPane centerHost;
    private final Function<ViewMode, Node> roots;
    private final Runnable onModeChanged;
    private final Runnable reloadViews;
    private final NavMenu<ViewMode> menu;
    private ViewMode mode = ViewMode.ACCOUNTS;
    private List<Node> accountsCenter = List.of();

    /**
     * @param roots maps every mode but ACCOUNTS to the root of its view
     * @param onModeChanged runs after the mode changed, before the view is reloaded
     * @param reloadViews asks the views that obey the global filter to load
     */
    public ViewSwitcher(Messages messages, StackPane centerHost, Function<ViewMode, Node> roots,
            Runnable onModeChanged, Runnable reloadViews) {
        this.centerHost = centerHost;
        this.roots = roots;
        this.onModeChanged = onModeChanged;
        this.reloadViews = reloadViews;
        this.menu = new NavMenu<>(List.of(ViewMode.values()), viewMode -> ViewModeLabels.view(messages, viewMode));
        menu.selectedProperty().addListener((observable, previous, chosen) -> chosen(chosen));
    }

    public NavMenu<ViewMode> menu() {
        return menu;
    }

    public ViewMode mode() {
        return mode;
    }

    public void select(ViewMode viewMode) {
        menu.select(viewMode);
    }

    /** What is on screen: the whole centre for the accounts content, the root of the view otherwise. */
    public Node current() {
        return mode == ViewMode.ACCOUNTS ? centerHost : roots.apply(mode);
    }

    /**
     * The selection of the tree changed what the accounts content is. It updates that content, but when another view
     * is on screen the centre keeps showing it.
     */
    public void showAccountsContent(Node content) {
        centerHost.getChildren().setAll(content);
        if (mode != ViewMode.ACCOUNTS) {
            accountsCenter = List.copyOf(centerHost.getChildren());
            centerHost.getChildren().setAll(roots.apply(mode));
        }
    }

    /** Swaps the centre between the accounts content and a view, keeping what the accounts content was. */
    private void chosen(ViewMode chosen) {
        if (chosen == null || chosen == mode) {
            return;
        }
        boolean leavingAccounts = mode == ViewMode.ACCOUNTS;
        mode = chosen;
        onModeChanged.run();
        if (mode == ViewMode.ACCOUNTS) {
            centerHost.getChildren().setAll(accountsCenter);
            return;
        }
        if (leavingAccounts) {
            accountsCenter = List.copyOf(centerHost.getChildren());
        }
        centerHost.getChildren().setAll(roots.apply(mode));
        reloadViews.run();
    }
}
