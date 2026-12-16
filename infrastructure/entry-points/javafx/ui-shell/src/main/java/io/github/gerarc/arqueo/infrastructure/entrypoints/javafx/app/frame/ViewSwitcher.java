package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.BuiltInTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.PluginTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.PluginViewHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.NavMenu;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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
    private final NavMenu<ViewTarget> menu;
    private final Map<ViewMode, BuiltInTarget> builtIns = new EnumMap<>(ViewMode.class);
    private final List<PluginTarget> plugins = new ArrayList<>();
    private final List<Runnable> pluginListeners = new ArrayList<>();
    private ViewTarget target;
    private ViewMode mode = ViewMode.ACCOUNTS;
    private List<Node> accountsCenter = List.of();

    /**
     * @param roots maps every built-in mode but ACCOUNTS to the root of its view
     * @param pluginViews the views plugins contributed, listed after the built-in ones
     * @param onModeChanged runs after the mode changed, before the view is reloaded
     * @param reloadViews asks the views that obey the global filter to load
     */
    public ViewSwitcher(Messages messages, StackPane centerHost, Function<ViewMode, Node> roots,
            Runnable onModeChanged, Runnable reloadViews, List<PluginViewHost> pluginViews) {
        this.centerHost = centerHost;
        this.roots = roots;
        this.onModeChanged = onModeChanged;
        this.reloadViews = reloadViews;
        List<ViewTarget> items = new ArrayList<>();
        for (ViewMode viewMode : ViewMode.builtIn()) {
            BuiltInTarget built = new BuiltInTarget(viewMode);
            builtIns.put(viewMode, built);
            items.add(built);
        }
        pluginViews.stream().map(PluginTarget::new).forEach(plugins::add);
        items.addAll(plugins);
        this.target = builtIns.get(ViewMode.ACCOUNTS);
        this.menu = new NavMenu<>(items, item -> switch (item) {
            case BuiltInTarget built -> ViewModeLabels.view(messages, built.mode());
            case PluginTarget plugin -> plugin.view().title();
        });
        menu.selectedProperty().addListener((observable, previous, chosen) -> chosen(chosen));
    }

    public NavMenu<ViewTarget> menu() {
        return menu;
    }

    /** The views plugins contributed. */
    public List<PluginTarget> plugins() {
        return List.copyOf(plugins);
    }

    /**
     * Lists exactly these plugin views: the ones that went away leave the menu (when one is on screen the accounts
     * view comes back) and the new ones are added at the end. Then the plugin listeners run.
     */
    public void setPlugins(List<PluginViewHost> views) {
        for (PluginTarget plugin : List.copyOf(plugins)) {
            if (views.stream().noneMatch(view -> view == plugin.view())) {
                plugins.remove(plugin);
                menu.remove(plugin);
            }
        }
        for (PluginViewHost view : views) {
            if (plugins.stream().noneMatch(plugin -> plugin.view() == view)) {
                PluginTarget plugin = new PluginTarget(view);
                plugins.add(plugin);
                menu.add(plugin);
            }
        }
        pluginListeners.forEach(Runnable::run);
    }

    /** Runs after the plugin views changed. */
    public void addPluginListener(Runnable listener) {
        pluginListeners.add(listener);
    }

    /** The plugin view on screen, if the mode is {@link ViewMode#PLUGIN}. */
    public Optional<PluginViewHost> plugin() {
        return target instanceof PluginTarget plugin ? Optional.of(plugin.view()) : Optional.empty();
    }

    public void setBadge(ViewMode viewMode, String text) {
        BuiltInTarget built = builtIns.get(viewMode);
        if (built != null) {
            menu.setBadge(built, text);
        }
    }

    public ViewMode mode() {
        return mode;
    }

    public void select(ViewMode viewMode) {
        BuiltInTarget built = builtIns.get(viewMode);
        if (built != null) {
            menu.select(built);
        }
    }

    public void select(PluginViewHost view) {
        plugins.stream().filter(plugin -> plugin.view() == view).findFirst().ifPresent(menu::select);
    }

    /** What is on screen: the whole centre for the accounts content, the root of the view otherwise. */
    public Node current() {
        return mode == ViewMode.ACCOUNTS ? centerHost : rootOfCurrent();
    }

    /**
     * The selection of the tree changed what the accounts content is. It updates that content, but when another view
     * is on screen the centre keeps showing it.
     */
    public void showAccountsContent(Node content) {
        centerHost.getChildren().setAll(content);
        if (mode != ViewMode.ACCOUNTS) {
            accountsCenter = List.copyOf(centerHost.getChildren());
            centerHost.getChildren().setAll(rootOfCurrent());
        }
    }

    private Node rootOfCurrent() {
        return target instanceof PluginTarget plugin ? plugin.view().node() : roots.apply(mode);
    }

    /** Swaps the centre between the accounts content and a view, keeping what the accounts content was. */
    private void chosen(ViewTarget chosen) {
        if (chosen == null || chosen.equals(target)) {
            return;
        }
        boolean leavingAccounts = mode == ViewMode.ACCOUNTS;
        target = chosen;
        mode = switch (chosen) {
            case BuiltInTarget built -> built.mode();
            case PluginTarget ignored -> ViewMode.PLUGIN;
        };
        onModeChanged.run();
        if (mode == ViewMode.ACCOUNTS) {
            centerHost.getChildren().setAll(accountsCenter);
            return;
        }
        if (leavingAccounts) {
            accountsCenter = List.copyOf(centerHost.getChildren());
        }
        centerHost.getChildren().setAll(rootOfCurrent());
        reloadViews.run();
    }
}
