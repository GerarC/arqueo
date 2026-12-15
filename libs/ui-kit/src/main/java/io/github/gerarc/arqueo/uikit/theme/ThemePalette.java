package io.github.gerarc.arqueo.uikit.theme;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * The colours a theme is built from; every other colour of the look is derived from them (see
 * {@link ThemeStylesheet}). All values are {@code #rrggbb}.
 *
 * @param background    the window background
 * @param surface       panels and cards
 * @param overlay       menus and dialogs
 * @param highlightLow  hover and inset areas
 * @param highlightMed  borders and selection
 * @param highlightHigh strong borders
 * @param muted         the weakest text
 * @param subtle        secondary text
 * @param text          the main text
 * @param accent        the accent colour
 * @param success       positive
 * @param warning       caution
 * @param danger        negative
 * @param chart         up to six chart colours, in order
 */
public record ThemePalette(String background, String surface, String overlay, String highlightLow,
        String highlightMed, String highlightHigh, String muted, String subtle, String text, String accent,
        String success, String warning, String danger, List<String> chart) {

    private static final Pattern HEX = Pattern.compile("#[0-9a-fA-F]{6}");

    public ThemePalette {
        for (String colour : List.of(background, surface, overlay, highlightLow, highlightMed, highlightHigh, muted,
                subtle, text, accent, success, warning, danger)) {
            requireColour(colour);
        }
        Objects.requireNonNull(chart, "chart");
        if (chart.isEmpty() || chart.size() > 6) {
            throw new IllegalArgumentException("A theme has between one and six chart colours");
        }
        chart.forEach(ThemePalette::requireColour);
        chart = List.copyOf(chart);
    }

    private static void requireColour(String colour) {
        if (colour == null || !HEX.matcher(colour).matches()) {
            throw new IllegalArgumentException("Not a #rrggbb colour: " + colour);
        }
    }
}
