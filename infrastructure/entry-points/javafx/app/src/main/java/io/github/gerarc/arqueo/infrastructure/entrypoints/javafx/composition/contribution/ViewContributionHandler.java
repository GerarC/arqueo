package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Keeps the views plugins contribute for the window, and gives each one an action the user can bind a shortcut to
 * (the window gives that action its handler).
 */
public final class ViewContributionHandler implements ContributionHandler {

    private final KeybindingRegistry registry;
    private final List<String> registered = new ArrayList<>();
    private volatile List<ViewContribution> views = List.of();

    public ViewContributionHandler(KeybindingRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String kind() {
        return PluginApiConstants.KIND_VIEW;
    }

    @Override
    public Set<String> reservedIds() {
        return ViewMode.builtIn().stream().map(mode -> mode.name().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    @Override
    public synchronized void apply(List<Contribution> contributions) {
        registered.forEach(registry::unregister);
        registered.clear();
        views = contributions.stream().map(ViewContribution.class::cast).toList();
        for (ViewContribution view : views) {
            String id = KeybindingConstants.PLUGIN_VIEW_ACTION_PREFIX + view.id();
            registry.register(new KeybindingAction(id, Optional.of(view.title()), Optional.empty()));
            registered.add(id);
        }
    }

    /** The views of the running plugins. */
    public List<ViewContribution> views() {
        return views;
    }
}
