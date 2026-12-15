package io.github.gerarc.arqueo.pluginapi.contribution;

import io.github.gerarc.arqueo.pluginapi.Contribution;

import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.utils.constants.PluginApiConstants.KIND_THEME;
import static io.github.gerarc.arqueo.pluginapi.utils.constants.PluginApiConstants.THEME_CHART_COLOURS;
import static io.github.gerarc.arqueo.pluginapi.utils.constants.PluginApiConstants.THEME_COLOUR;
import static io.github.gerarc.arqueo.pluginapi.utils.constants.PluginApiConstants.THEME_REQUIRED_COLOURS;

/**
 * Adds a colour theme. A theme is data, a palette of named colours, not a stylesheet: every frontend turns the same
 * palette into its own look. The required colours are {@code background}, {@code surface}, {@code overlay},
 * {@code highlightLow}, {@code highlightMed}, {@code highlightHigh}, {@code muted}, {@code subtle}, {@code text},
 * {@code accent}, {@code success}, {@code warning} and {@code danger}; {@code chart1} to {@code chart6} are optional.
 * Every colour is {@code #rrggbb}.
 *
 * @param id     identifier, unique among themes and not one of the application's own
 * @param label  the name shown in the theme list
 * @param dark   whether the theme has light text on a dark background
 * @param colours the palette
 */
public record ThemeContribution(String id, String label, boolean dark, Map<String, String> colours)
        implements Contribution {

    public ThemeContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(colours, "colours");
        colours = Map.copyOf(colours);
        for (String name : THEME_REQUIRED_COLOURS) {
            requireColour(colours, name, true);
        }
        for (String name : THEME_CHART_COLOURS) {
            requireColour(colours, name, false);
        }
        for (String name : colours.keySet()) {
            if (!THEME_REQUIRED_COLOURS.contains(name) && !THEME_CHART_COLOURS.contains(name)) {
                throw new IllegalArgumentException("Unknown theme colour: " + name);
            }
        }
    }

    private static void requireColour(Map<String, String> colours, String name, boolean required) {
        String value = colours.get(name);
        if (value == null ? required : !THEME_COLOUR.matcher(value).matches()) {
            throw new IllegalArgumentException("The theme colour " + name + " must be #rrggbb");
        }
    }

    @Override
    public String kind() {
        return KIND_THEME;
    }
}
