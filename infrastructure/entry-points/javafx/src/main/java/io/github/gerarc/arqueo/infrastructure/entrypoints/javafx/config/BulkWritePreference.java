package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import java.util.prefs.Preferences;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.BulkWritePreferenceConstants.DEFAULT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.BulkWritePreferenceConstants.KEY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.BulkWritePreferenceConstants.MAX;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.BulkWritePreferenceConstants.MIN;

/**
 * How many rows a plugin may change in one batch before Arqueo asks the user to confirm (a UI preference, kept with
 * {@link Preferences}). A value outside the range that was stored is read as the default.
 */
public final class BulkWritePreference {

    private final Preferences node;

    public BulkWritePreference() {
        this(Preferences.userNodeForPackage(BulkWritePreference.class));
    }

    /** For tests: the store to use. */
    public BulkWritePreference(Preferences node) {
        this.node = node;
    }

    public int threshold() {
        int value = node.getInt(KEY, DEFAULT);
        return value < MIN || value > MAX ? DEFAULT : value;
    }

    public void save(int threshold) {
        node.putInt(KEY, Math.max(MIN, Math.min(MAX, threshold)));
    }
}
