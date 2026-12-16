package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import java.util.Optional;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.LEFT_KEY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.LEFT_WIDTH_KEY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.MAX_SAVED_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.MIN_SAVED_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.RIGHT_WIDTH_KEY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.LayoutPreferenceConstants.RIGHT_KEY;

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

    public Optional<Double> leftWidth() {
        return readWidth(LEFT_WIDTH_KEY);
    }

    public Optional<Double> rightWidth() {
        return readWidth(RIGHT_WIDTH_KEY);
    }

    public void saveLeftWidth(double width) {
        writeWidth(LEFT_WIDTH_KEY, width);
    }

    public void saveRightWidth(double width) {
        writeWidth(RIGHT_WIDTH_KEY, width);
    }

    /** A saved width outside the sane range is ignored. */
    private Optional<Double> readWidth(String key) {
        try {
            String value = node.get(key, null);
            if (value == null) {
                return Optional.empty();
            }
            double width = Double.parseDouble(value);
            return width >= MIN_SAVED_WIDTH && width <= MAX_SAVED_WIDTH ? Optional.of(width) : Optional.empty();
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private void writeWidth(String key, double width) {
        try {
            node.put(key, Double.toString(width));
            node.flush();
        } catch (BackingStoreException | RuntimeException ignored) {
            // The width just is not remembered.
        }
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
