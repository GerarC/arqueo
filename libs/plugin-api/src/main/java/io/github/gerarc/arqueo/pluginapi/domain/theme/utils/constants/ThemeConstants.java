package io.github.gerarc.arqueo.pluginapi.domain.theme.utils.constants;

/** The rules of a theme palette. */
public final class ThemeConstants {

    private ThemeConstants() {
    }

    /** The colours every theme gives, as {@code #rrggbb}. */
    public static final java.util.List<String> THEME_REQUIRED_COLOURS = java.util.List.of("background", "surface",
            "overlay", "highlightLow", "highlightMed", "highlightHigh", "muted", "subtle", "text", "accent", "success",
            "warning", "danger");

    /** Up to six chart colours, {@code chart1} to {@code chart6}; without any the chart uses the role colours. */
    public static final java.util.List<String> THEME_CHART_COLOURS = java.util.List.of("chart1", "chart2", "chart3",
            "chart4", "chart5", "chart6");

    /** The format of a theme colour. */
    public static final java.util.regex.Pattern THEME_COLOUR = java.util.regex.Pattern.compile("#[0-9a-fA-F]{6}");
}
