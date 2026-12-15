package io.github.gerarc.arqueo.uikit.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * The generator must write exactly what the hand-made stylesheets of the built-in themes say, so a plugin theme is
 * built the same way and looks consistent with them.
 */
class ThemeStylesheetTest {

    private static final Pattern DECLARATION = Pattern.compile("(-[a-z0-9-]+):\\s*([^;]+);");

    private static String resource(String name) throws IOException {
        try (InputStream in = ThemeStylesheetTest.class.getResourceAsStream("/io/github/gerarc/arqueo/uikit/theme/" + name)) {
            assertThat(in).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> declarations(String css) {
        Map<String, String> result = new LinkedHashMap<>();
        Matcher matcher = DECLARATION.matcher(css.replaceAll("/\\*.*?\\*/", ""));
        while (matcher.find()) {
            result.put(matcher.group(1), matcher.group(2).trim());
        }
        return result;
    }

    private static String named(String css, String name) {
        Matcher matcher = Pattern.compile("-" + name + ":\\s*(#[0-9a-fA-F]{6})").matcher(css);
        assertThat(matcher.find()).as(name).isTrue();
        return matcher.group(1);
    }

    /** The palette written in the header comment of a built-in stylesheet, plus the role colours it picked. */
    private static ThemePalette paletteOf(String css) {
        Matcher header = Pattern.compile("base (#\\w+), surface (#\\w+), overlay (#\\w+), muted (#\\w+), subtle (#\\w+), "
                + "text (#\\w+), love (#\\w+), gold (#\\w+), rose (#\\w+), pine (#\\w+), foam (#\\w+), iris (#\\w+), "
                + "highlight (#\\w+)/(#\\w+)/(#\\w+)").matcher(css);
        assertThat(header.find()).isTrue();
        List<String> chart = new ArrayList<>();
        for (int index = 1; index <= 6; index++) {
            chart.add(named(css, "color-chart-" + index));
        }
        return new ThemePalette(header.group(1), header.group(2), header.group(3), header.group(13), header.group(14),
                header.group(15), header.group(4), header.group(5), header.group(6), named(css, "color-accent-4"),
                named(css, "color-success-4"), named(css, "color-warning-4"), named(css, "color-danger-4"), chart);
    }

    @ParameterizedTest
    @ValueSource(strings = {"rose-pine.css", "rose-pine-moon.css", "rose-pine-dawn.css"})
    void theGeneratorReproducesTheBuiltInStylesheets(String name) throws IOException {
        String css = resource(name);
        boolean dark = !name.contains("dawn");

        Map<String, String> generated = declarations(ThemeStylesheet.generate(paletteOf(css), dark));

        assertThat(generated).containsExactlyInAnyOrderEntriesOf(declarations(css));
    }

    @Test
    void aPaletteWithAnInvalidColourOrNoChartColoursIsRejected() throws IOException {
        ThemePalette good = paletteOf(resource("rose-pine.css"));

        assertThatThrownBy(() -> new ThemePalette("red", good.surface(), good.overlay(), good.highlightLow(),
                good.highlightMed(), good.highlightHigh(), good.muted(), good.subtle(), good.text(), good.accent(),
                good.success(), good.warning(), good.danger(), good.chart())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new ThemePalette(good.background(), good.surface(), good.overlay(),
                good.highlightLow(), good.highlightMed(), good.highlightHigh(), good.muted(), good.subtle(),
                good.text(), good.accent(), good.success(), good.warning(), good.danger(), List.of()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
