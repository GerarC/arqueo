package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import java.util.Arrays;
import java.util.List;
import java.util.prefs.Preferences;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.PanelPreferenceConstants.KEY_ENABLED;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.PanelPreferenceConstants.KEY_SHOWN;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.PanelPreferenceConstants.SEPARATOR;

/**
 * Whether the "My panel" view exists (off until the user turns it on in Settings) and which widgets it shows, in
 * order (a UI preference, kept with {@link Preferences}). Nothing stored means the widgets the panel starts with.
 */
public final class PanelPreference {

    private final Preferences node;

    public PanelPreference() {
        this(Preferences.userNodeForPackage(PanelPreference.class));
    }

    /** For tests: the store to use. */
    public PanelPreference(Preferences node) {
        this.node = node;
    }

    public boolean enabled() {
        return node.getBoolean(KEY_ENABLED, false);
    }

    public void setEnabled(boolean enabled) {
        node.putBoolean(KEY_ENABLED, enabled);
    }

    /** The ids of the widgets to show, in order; {@code fallback} while the user has not chosen. */
    public List<String> shown(List<String> fallback) {
        String stored = node.get(KEY_SHOWN, null);
        if (stored == null) {
            return fallback;
        }
        return stored.isBlank() ? List.of() : Arrays.asList(stored.split(SEPARATOR));
    }

    public void saveShown(List<String> ids) {
        node.put(KEY_SHOWN, String.join(SEPARATOR, ids));
    }
}
