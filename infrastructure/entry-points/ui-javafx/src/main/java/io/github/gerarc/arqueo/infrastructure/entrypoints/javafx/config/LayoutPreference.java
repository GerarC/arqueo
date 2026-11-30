package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.LEFT_KEY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.RIGHT_KEY;

import java.util.Optional;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Remembers which side panels of the window the user left open, with {@link Preferences} (a UI preference, not
 * application data). A value that was never saved is empty, so the window can pick a default for its size.
 */
public final class LayoutPreference {

    private final Preferences node;

    public LayoutPreference() {
        this(Preferences.userNodeForPackage(LayoutPreference.class));
    }

    /** For tests: the store to use. */
    public LayoutPreference(Preferences node) {
        this.node = node;
    }

    public Optional<Boolean> leftExpanded() {
        return read(LEFT_KEY);
    }

    public Optional<Boolean> rightExpanded() {
        return read(RIGHT_KEY);
    }

    public void saveLeftExpanded(boolean expanded) {
        write(LEFT_KEY, expanded);
    }

    public void saveRightExpanded(boolean expanded) {
        write(RIGHT_KEY, expanded);
    }

    private Optional<Boolean> read(String key) {
        try {
            String value = node.get(key, null);
            return value == null ? Optional.empty() : Optional.of(Boolean.parseBoolean(value));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    /** A failure to write is ignored: the layout is only a convenience. */
    private void write(String key, boolean value) {
        try {
            node.put(key, Boolean.toString(value));
            node.flush();
        } catch (BackingStoreException | RuntimeException ignored) {
            // The choice just is not remembered.
        }
    }
}
