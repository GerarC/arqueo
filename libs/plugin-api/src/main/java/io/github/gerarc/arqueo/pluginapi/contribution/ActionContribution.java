package io.github.gerarc.arqueo.pluginapi.contribution;

import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.pluginapi.Contribution;
import io.github.gerarc.arqueo.pluginapi.Platform;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static io.github.gerarc.arqueo.pluginapi.utils.constants.PluginApiConstants.KIND_ACTION;

/**
 * Adds an action the user can bind to a keyboard shortcut in Settings. The window runs {@code handler} on its UI thread
 * when the shortcut is pressed, so it must return quickly; an exception it throws is reported, not fatal.
 *
 * @param id              identifier, unique among actions and not one of the application's own
 * @param title           what the action does, as the Settings list shows it
 * @param defaultShortcut the shortcut it starts with, or empty for none; dropped if another action already has it
 * @param handler         what the action does
 */
public record ActionContribution(String id, String title, Optional<Shortcut> defaultShortcut, Runnable handler)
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
