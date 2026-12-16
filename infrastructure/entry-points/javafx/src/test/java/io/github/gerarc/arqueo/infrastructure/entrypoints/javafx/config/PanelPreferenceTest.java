package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.prefs.AbstractPreferences;
import java.util.prefs.Preferences;

import static org.assertj.core.api.Assertions.assertThat;

class PanelPreferenceTest {

    private static Preferences memory() {
        return new AbstractPreferences(null, "") {
            private final java.util.Map<String, String> values = new java.util.HashMap<>();

            @Override
            protected void putSpi(String key, String value) {
                values.put(key, value);
            }

            @Override
            protected String getSpi(String key) {
                return values.get(key);
            }

            @Override
            protected void removeSpi(String key) {
                values.remove(key);
            }

            @Override
            protected void removeNodeSpi() {
            }

            @Override
            protected String[] keysSpi() {
                return values.keySet().toArray(String[]::new);
            }

            @Override
            protected String[] childrenNamesSpi() {
                return new String[0];
            }

            @Override
            protected AbstractPreferences childSpi(String name) {
                return null;
            }

            @Override
            protected void syncSpi() {
            }

            @Override
            protected void flushSpi() {
            }
        };
    }

    @Test
    void thePanelIsOffAndShowsTheFallbackUntilTheUserChooses() {
        PanelPreference preference = new PanelPreference(memory());

        assertThat(preference.enabled()).isFalse();
        assertThat(preference.shown(List.of("a", "b"))).containsExactly("a", "b");
    }

    @Test
    void theChosenWidgetsComeBackInTheSavedOrderAndAnEmptyChoiceStaysEmpty() {
        PanelPreference preference = new PanelPreference(memory());

        preference.setEnabled(true);
        preference.saveShown(List.of("c", "a"));
        assertThat(preference.enabled()).isTrue();
        assertThat(preference.shown(List.of("a", "b"))).containsExactly("c", "a");

        preference.saveShown(List.of());
        assertThat(preference.shown(List.of("a", "b"))).isEmpty();
    }
}
