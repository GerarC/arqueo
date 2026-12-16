package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;

import java.util.prefs.Preferences;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants.ThemePreferenceConstants.KEY;

/** Remembers the colour theme the user chose, with {@link Preferences} (a UI preference, not application data). */
public final class ThemePreference {

    private final Preferences node = Preferences.userNodeForPackage(ThemePreference.class);

    /** The saved theme; the default one when nothing valid is saved or the store is unavailable. */
    public ThemeVariant load() {
        try {
            return ThemeVariant.fromId(node.get(KEY, null));
        } catch (RuntimeException _) {
            return ThemeVariant.ROSE_PINE;
        }
    }

    /** Saves the choice; a failure to write is ignored because the theme is only a convenience. */
    public void save(ThemeVariant variant) {
        try {
            node.put(KEY, variant.id());
            node.flush();
        } catch (java.util.prefs.BackingStoreException | RuntimeException _) {
            // The choice just is not remembered.
        }
    }
}
