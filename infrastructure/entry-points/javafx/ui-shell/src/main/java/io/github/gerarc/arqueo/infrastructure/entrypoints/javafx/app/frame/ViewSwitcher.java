package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.ViewGroups;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ModuleTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.PluginTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewTarget;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.PluginViewHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.NavMenu;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.utils.constants.ViewGroupsConstants.HEADINGS;

/**
 * Which view the centre shows. The accounts content (year overview or one account) is the default; the other views
 * replace it, and the accounts content is remembered while they are on screen.
 */
public final class ViewSwitcher {

    private final StackPane centerHost;
    private final Runnable onModeChanged;
    private final Runnable reloadViews;
    private final NavMenu<ViewTarget> menu;
    private final Map<String, ModuleTarget> modules = new LinkedHashMap<>();
    private final List<PluginTarget> plugins = new ArrayList<>();
    private final List<Runnable> pluginListeners = new ArrayList<>();
    private ViewTarget target;
    private String viewId;

    /**
     * @param views what the UI plugins offer, with the accounts view among them (its root is not used: the accounts
     *              content is {@code centerHost})
     * @param pluginViews the views user plugins contributed, listed after the others
     * @param onModeChanged runs after the view changed, before it is reloaded
     * @param reloadViews asks the views that obey the global filter to load
     */
    public ViewSwitcher(Messages messages, StackPane centerHost, List<UiViewSlot> views, Runnable onModeChanged,
            Runnable reloadViews, List<PluginViewHost> pluginViews) {
        this.centerHost = centerHost;
        this.onModeChanged = onModeChanged;
        this.reloadViews = reloadViews;
        List<ViewTarget> items = new ArrayList<>();
        views.stream().sorted(java.util.Comparator.<UiViewSlot>comparingInt(slot -> ViewGroups.of(slot.id()))
                .thenComparingInt(UiViewSlot::order)).forEach(slot -> {
            ModuleTarget module = new ModuleTarget(slot);
            modules.put(slot.id(), module);
            items.add(module);
        });
        pluginViews.stream().map(PluginTarget::new).forEach(plugins::add);
        items.addAll(plugins);
        this.target = modules.containsKey(UiViewIds.ACCOUNTS) ? modules.get(UiViewIds.ACCOUNTS)
                : modules.values().stream().findFirst().orElse(null);
        this.menu = new NavMenu<>(List.of(), item -> switch (item) {
            case ModuleTarget module -> module.slot().title();
            case PluginTarget plugin -> plugin.view().title();
        });
        int group = -1;
        for (ViewTarget item : items) {
            if (item instanceof ModuleTarget module && ViewGroups.of(module.slot().id()) != group) {
                group = ViewGroups.of(module.slot().id());
                menu.addHeading(messages.get(HEADINGS.get(group)));
            }
            menu.add(item);
        }
        if (target != null) {
            viewId = ((ModuleTarget) target).slot().id();
            menu.select(target);
            centerHost.getChildren().setAll(rootOfCurrent());
        } else {
            viewId = UiViewIds.ACCOUNTS;
        }
        menu.selectedProperty().addListener((observable, previous, chosen) -> chosen(chosen));
    }

    /** The views the UI plugins offer, in menu order. */
    public List<UiViewSlot> views() {
        return modules.values().stream().map(ModuleTarget::slot).toList();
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

    /** The plugin view on screen, if a user plugin's view is the one shown. */
    public Optional<PluginViewHost> plugin() {
        return target instanceof PluginTarget plugin ? Optional.of(plugin.view()) : Optional.empty();
    }

    public void setBadge(String id, String text) {
        ModuleTarget module = modules.get(id);
        if (module != null) {
            menu.setBadge(module, text);
        }
    }

    /** The id of the view on screen (the id of the plugin view when a user plugin's view is). */
    public String viewId() {
        return viewId;
    }

    /** Runs each time the user chooses a view. */
    public void addViewListener(Runnable listener) {
        menu.selectedProperty().addListener((observable, previous, chosen) -> listener.run());
    }

    public void select(String id) {
        ModuleTarget module = modules.get(id);
        if (module != null) {
            menu.select(module);
        }
    }

    public void select(PluginViewHost view) {
        plugins.stream().filter(plugin -> plugin.view() == view).findFirst().ifPresent(menu::select);
    }

    /** What is on screen: the root of the view the menu has chosen. */
    public Node current() {
        return rootOfCurrent();
    }

    private Node rootOfCurrent() {
        return switch (target) {
            case PluginTarget plugin -> plugin.view().node();
            case ModuleTarget module -> module.slot().root().get();
        };
    }

    /** Shows the root of the chosen view in the centre. */
    private void chosen(ViewTarget chosen) {
        if (chosen == null || chosen.equals(target)) {
            return;
        }
        target = chosen;
        viewId = switch (chosen) {
            case ModuleTarget module -> module.slot().id();
            case PluginTarget plugin -> plugin.view().id();
        };
        onModeChanged.run();
        centerHost.getChildren().setAll(rootOfCurrent());
        if (!UiViewIds.ACCOUNTS.equals(viewId)) {
            reloadViews.run();
        }
    }
}
