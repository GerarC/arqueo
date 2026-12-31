package io.github.gerarc.arqueo.uikit.theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeStylesheetConstants.ALPHA_MUTED;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeStylesheetConstants.ALPHA_SUBTLE;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeStylesheetConstants.CHART_ALPHA_STRONG;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeStylesheetConstants.CHART_ALPHA_WEAK;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.ThemeStylesheetConstants.SCALE;

/**
 * Writes the colour stylesheet of a theme from its {@link ThemePalette}: the AtlantaFX variables, the chart colours
 * and the kit tokens, in the same shape as the stylesheets of the built-in themes.
 */
public final class ThemeStylesheet {

    private ThemeStylesheet() {
    }

    public static String generate(ThemePalette p, boolean dark) {
        StringBuilder css = new StringBuilder(".root {\n");
        css.append("    -color-base-0: ").append(p.text()).append("; -color-base-1: ").append(p.text())
                .append("; -color-base-2: ").append(p.subtle()).append("; -color-base-3: ").append(p.subtle())
                .append("; -color-base-4: ").append(p.muted()).append(";\n");
        css.append("    -color-base-5: ").append(p.highlightHigh()).append("; -color-base-6: ").append(p.highlightMed())
                .append("; -color-base-7: ").append(p.highlightLow()).append("; -color-base-8: ").append(p.surface())
                .append("; -color-base-9: ").append(p.background()).append(";\n");
        scale(css, "accent", p.accent());
        scale(css, "success", p.success());
        scale(css, "warning", p.warning());
        scale(css, "danger", p.danger());
        decl(css, "-color-fg-default", p.text());
        decl(css, "-color-fg-muted", mutedText(p, dark));
        decl(css, "-color-fg-subtle", p.muted());
        decl(css, "-color-fg-emphasis", p.background());
        decl(css, "-color-bg-default", p.background());
        decl(css, "-color-bg-overlay", p.overlay());
        decl(css, "-color-bg-subtle", p.surface());
        decl(css, "-color-bg-inset", p.highlightLow());
        decl(css, "-color-border-default", p.highlightMed());
        decl(css, "-color-border-muted", p.highlightLow());
        decl(css, "-color-border-subtle", p.highlightLow());
        decl(css, "-color-shadow-default", dark ? "rgba(0, 0, 0, 0.5)" : rgba(p.highlightHigh(), 0.6));
        decl(css, "-color-neutral-emphasis-plus", p.subtle());
        decl(css, "-color-neutral-emphasis", p.muted());
        decl(css, "-color-neutral-muted", rgba(p.muted(), ALPHA_MUTED));
        decl(css, "-color-neutral-subtle", rgba(p.muted(), ALPHA_SUBTLE));
        for (String role : List.of("accent", "success", "warning", "danger")) {
            String colour = switch (role) {
                case "accent" -> p.accent();
                case "success" -> p.success();
                case "warning" -> p.warning();
                default -> p.danger();
            };
            decl(css, "-color-" + role + "-fg", colour);
            decl(css, "-color-" + role + "-emphasis", colour);
            decl(css, "-color-" + role + "-muted", rgba(colour, ALPHA_MUTED));
            decl(css, "-color-" + role + "-subtle", rgba(colour, ALPHA_SUBTLE));
        }
        List<String> chart = chartColours(p);
        for (int index = 0; index < chart.size(); index++) {
            decl(css, "-color-chart-" + (index + 1), chart.get(index));
        }
        for (int index = 0; index < chart.size(); index++) {
            css.append("    -color-chart-").append(index + 1).append("-alpha70: ")
                    .append(rgba(chart.get(index), CHART_ALPHA_STRONG)).append("; -color-chart-").append(index + 1)
                    .append("-alpha20: ").append(rgba(chart.get(index), CHART_ALPHA_WEAK)).append(";\n");
        }
        decl(css, "-uk-color-success", p.success());
        decl(css, "-uk-color-success-bg", rgba(p.success(), ALPHA_SUBTLE));
        decl(css, "-uk-color-warning", p.warning());
        decl(css, "-uk-color-warning-bg", rgba(p.warning(), ALPHA_SUBTLE));
        decl(css, "-uk-color-danger", p.danger());
        decl(css, "-uk-color-danger-bg", rgba(p.danger(), ALPHA_SUBTLE));
        decl(css, "-uk-color-info", p.accent());
        decl(css, "-uk-color-info-bg", rgba(p.accent(), ALPHA_SUBTLE));
        decl(css, "-uk-color-neutral", p.muted());
        decl(css, "-uk-color-neutral-bg", rgba(p.muted(), ALPHA_SUBTLE));
        decl(css, "-uk-color-text-muted", mutedText(p, dark));
        decl(css, "-uk-color-border", p.highlightMed());
        decl(css, "-uk-color-surface", p.surface());
        decl(css, "-uk-color-hover", p.highlightLow());
        decl(css, "-uk-color-chrome", p.surface());
        decl(css, "-uk-shadow", dark ? "rgba(0, 0, 0, 0.45)" : rgba(p.text(), 0.24));
        decl(css, "-uk-color-selection", p.highlightMed());
        return css.append("}\n").toString();
    }

    /**
     * Dark palettes read well with their subtle colour; on a light background it is too faint for small text, so it
     * is taken half way to the text colour.
     */
    private static String mutedText(ThemePalette p, boolean dark) {
        if (dark) {
            return p.subtle();
        }
        StringBuilder mixed = new StringBuilder("#");
        for (int at = 1; at < 7; at += 2) {
            int subtle = Integer.parseInt(p.subtle().substring(at, at + 2), 16);
            int text = Integer.parseInt(p.text().substring(at, at + 2), 16);
            mixed.append(String.format(Locale.ROOT, "%02x", (subtle + text) / 2));
        }
        return mixed.toString();
    }

    /** Six chart colours (a short list repeats), then the two neutrals. */
    private static List<String> chartColours(ThemePalette p) {
        List<String> chart = new ArrayList<>();
        for (int index = 0; index < 6; index++) {
            chart.add(p.chart().get(index % p.chart().size()));
        }
        chart.add(p.muted());
        chart.add(p.subtle());
        return chart;
    }

    private static void scale(StringBuilder css, String role, String colour) {
        for (int index = 0; index < SCALE.length; index++) {
            css.append("    -color-").append(role).append('-').append(index).append(": ")
                    .append(SCALE[index].isEmpty() ? colour : "derive(" + colour + ", " + SCALE[index] + ")")
                    .append(";\n");
        }
    }

    private static void decl(StringBuilder css, String name, String value) {
        css.append("    ").append(name).append(": ").append(value).append(";\n");
    }

    private static String rgba(String hex, double alpha) {
        int red = Integer.parseInt(hex.substring(1, 3), 16);
        int green = Integer.parseInt(hex.substring(3, 5), 16);
        int blue = Integer.parseInt(hex.substring(5, 7), 16);
        return String.format(Locale.ROOT, "rgba(%d, %d, %d, %s)", red, green, blue, alpha);
    }
}
