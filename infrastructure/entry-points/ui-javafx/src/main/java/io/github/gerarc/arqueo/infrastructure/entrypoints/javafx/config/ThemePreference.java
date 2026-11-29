package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import java.util.prefs.Preferences;

/** Remembers the colour theme the user chose, with {@link Preferences} (a UI preference, not application data). */
public final class ThemePreference {

    private static final String KEY = "theme";

    private final Preferences node = Preferences.userNodeForPackage(ThemePreference.class);

    /** The saved theme; the default one when nothing valid is saved or the store is unavailable. */
    public ThemeVariant load() {
        try {
            return ThemeVariant.fromId(node.get(KEY, null));
        } catch (RuntimeException e) {
            return ThemeVariant.ROSE_PINE;
        }
    }

    /** Saves the choice; a failure to write is ignored because the theme is only a convenience. */
    public void save(ThemeVariant variant) {
        try {
            node.put(KEY, variant.id());
            node.flush();
        } catch (java.util.prefs.BackingStoreException | RuntimeException ignored) {
            // The choice just is not remembered.
        }
    }
}
