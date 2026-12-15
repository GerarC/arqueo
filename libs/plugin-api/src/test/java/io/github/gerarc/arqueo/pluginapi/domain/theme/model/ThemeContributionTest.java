package io.github.gerarc.arqueo.pluginapi.domain.theme.model;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A theme is only accepted with every required colour as #rrggbb and no unknown names. */
class ThemeContributionTest {

    private static Map<String, String> colours() {
        Map<String, String> colours = new HashMap<>();
        for (String name : new String[] {"background", "surface", "overlay", "highlightLow", "highlightMed",
                "highlightHigh", "muted", "subtle", "text", "accent", "success", "warning", "danger"}) {
            colours.put(name, "#102030");
        }
        return colours;
    }

    @Test
    void aCompletePaletteIsAccepted() {
        Map<String, String> colours = colours();
        colours.put("chart1", "#a1b2c3");

        assertThat(new ThemeContribution("night", "Night", true, colours).kind()).isEqualTo("theme");
    }

    @Test
    void aMissingMalformedOrUnknownColourIsRejected() {
        Map<String, String> missing = colours();
        missing.remove("text");
        Map<String, String> malformed = colours();
        malformed.put("accent", "purple");
        Map<String, String> unknown = colours();
        unknown.put("sparkle", "#000000");

        for (Map<String, String> bad : java.util.List.of(missing, malformed, unknown)) {
            assertThatThrownBy(() -> new ThemeContribution("night", "Night", true, bad))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }
}
