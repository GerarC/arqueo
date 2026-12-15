package io.github.gerarc.arqueo.pluginapi.domain.action.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Platform;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_ACTION;

/**
 * Adds an action the user can bind to a keyboard shortcut in Settings. The window runs {@code handler} on its UI thread
 * when the shortcut is pressed, so it must return quickly; an exception it throws is reported, not fatal.
 *
 * @param id              identifier, unique among actions and not one of the application's own
 * @param title           what the action does, as the Settings list shows it
 * @param defaultShortcut the shortcut it starts with as text (for example {@code ctrl+alt+KeyD}: modifiers, then the key
 *                        named as the browser's {@code KeyboardEvent.code}), or empty for none; a malformed text fails the
 *                        plugin, and a shortcut another action already has is dropped
 * @param handler         what the action does
 */
public record ActionContribution(String id, String title, Optional<String> defaultShortcut, Runnable handler)
        implements Contribution {

    public ActionContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(defaultShortcut, "defaultShortcut");
        Objects.requireNonNull(handler, "handler");
    }

    @Override
    public String kind() {
        return KIND_ACTION;
    }

    /** Shortcuts exist on the desktop; a web frontend has no equivalent yet. */
    @Override
    public Set<Platform> platforms() {
        return Set.of(Platform.DESKTOP);
    }
}
