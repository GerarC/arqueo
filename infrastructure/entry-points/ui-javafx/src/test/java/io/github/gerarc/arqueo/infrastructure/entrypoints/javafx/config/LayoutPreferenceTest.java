package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.prefs.Preferences;

import static org.assertj.core.api.Assertions.assertThat;

class LayoutPreferenceTest {

    private Preferences node;
    private LayoutPreference preference;

    @BeforeEach
    void openThrowawayNode() {
        // A node of its own under the user preferences, removed afterwards, so no real setting is touched.
        node = Preferences.userRoot().node("arqueo-test-" + UUID.randomUUID());
        preference = new LayoutPreference(node);
    }

    @AfterEach
    void removeNode() throws Exception {
        node.removeNode();
    }

    @Test
    void nothingSavedMeansNoOpinion() {
        assertThat(preference.leftExpanded()).isEmpty();
        assertThat(preference.rightExpanded()).isEmpty();
    }

    @Test
    void remembersEachPanelOnItsOwn() {
        preference.saveLeftExpanded(false);
        preference.saveRightExpanded(true);

        assertThat(preference.leftExpanded()).contains(false);
        assertThat(preference.rightExpanded()).contains(true);
    }

    @Test
    void aLaterChoiceReplacesTheEarlierOne() {
        preference.saveRightExpanded(true);
        preference.saveRightExpanded(false);

        assertThat(preference.rightExpanded()).contains(false);
    }
}
