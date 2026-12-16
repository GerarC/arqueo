package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.pluginapi.domain.action.model.ActionContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Registers the actions plugins contribute with the shortcut registry, after removing the ones registered before. A
 * default shortcut another action already has is dropped, so a plugin never takes a key from the application or from
 * another plugin.
 */
public final class ActionContributionHandler implements ContributionHandler {

    private final KeybindingRegistry registry;
    private final Map<String, Runnable> handlers = new ConcurrentHashMap<>();
    private final List<String> registered = new ArrayList<>();

    public ActionContributionHandler(KeybindingRegistry registry) {
        this.registry = registry;
    }

    @Override
    public String kind() {
        return PluginApiConstants.KIND_ACTION;
    }

    @Override
    public Set<String> reservedIds() {
        return registry.actions().stream().map(KeybindingAction::id).collect(Collectors.toSet());
    }

    @Override
    public synchronized void apply(List<Contribution> contributions) {
        registered.forEach(registry::unregister);
        registered.clear();
        handlers.clear();
        for (Contribution contribution : contributions) {
            ActionContribution action = (ActionContribution) contribution;
            // The shortcut text was validated when the plugin loaded.
            Optional<Shortcut> wanted = action.defaultShortcut().map(Shortcut::parse);
            boolean taken = wanted.isPresent() && registry.actions().stream()
                    .anyMatch(other -> other.defaultShortcut().equals(wanted));
            registry.register(new KeybindingAction(action.id(), Optional.of(action.title()),
                    taken ? Optional.empty() : wanted));
            registered.add(action.id());
            handlers.put(action.id(), action.handler());
        }
    }

    /** What the plugin actions do now, by action id (a live view). */
    public Map<String, Runnable> handlers() {
        return Collections.unmodifiableMap(handlers);
    }
}
