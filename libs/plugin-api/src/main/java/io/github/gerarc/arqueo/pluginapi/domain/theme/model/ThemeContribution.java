package io.github.gerarc.arqueo.pluginapi.domain.theme.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_THEME;
import static io.github.gerarc.arqueo.pluginapi.domain.theme.utils.constants.ThemeConstants.THEME_CHART_COLOURS;
import static io.github.gerarc.arqueo.pluginapi.domain.theme.utils.constants.ThemeConstants.THEME_COLOUR;
import static io.github.gerarc.arqueo.pluginapi.domain.theme.utils.constants.ThemeConstants.THEME_REQUIRED_COLOURS;

/**
 * Adds a colour theme. A theme is data, a palette of named colours, not a stylesheet: every frontend turns the same
 * palette into its own look. The required colours are {@code background}, {@code surface}, {@code overlay},
 * {@code highlightLow}, {@code highlightMed}, {@code highlightHigh}, {@code muted}, {@code subtle}, {@code text},
 * {@code accent}, {@code success}, {@code warning} and {@code danger}; {@code chart1} to {@code chart6} are optional.
 * Every colour is {@code #rrggbb}.
 *
 * <p>A theme can go further than colours: {@code desktopCss} is a JavaFX stylesheet applied after the palette and the
 * application's own styles, so it can restyle any component (style classes such as {@code .button} or the
 * application's {@code .uk-*} classes, and any {@code -fx-} property or colour variable). It is ignored by frontends
 * that are not the desktop one. A rule the stylesheet gets wrong is ignored by JavaFX; it never stops the application.
 *
 * @param id     identifier, unique among themes and not one of the application's own
 * @param label  the name shown in the theme list
 * @param dark   whether the theme has light text on a dark background
 * @param colours the palette
 * @param desktopCss extra JavaFX CSS for the desktop frontend, or empty
 */
public record ThemeContribution(String id, String label, boolean dark, Map<String, String> colours,
        Optional<String> desktopCss) implements Contribution {

    /** The most CSS a theme may bring, in characters. */
    public static final int MAX_CSS_LENGTH = 512 * 1024;

    /** A theme that is only a palette. */
    public ThemeContribution(String id, String label, boolean dark, Map<String, String> colours) {
        this(id, label, dark, colours, Optional.empty());
    }

    public ThemeContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(colours, "colours");
        Objects.requireNonNull(desktopCss, "desktopCss");
        if (desktopCss.isPresent() && desktopCss.get().length() > MAX_CSS_LENGTH) {
            throw new IllegalArgumentException("The theme stylesheet is larger than " + MAX_CSS_LENGTH + " characters");
        }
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
