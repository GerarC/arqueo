package io.github.gerarc.arqueo.uikit.component.organism.utils;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ChartLegendConstants.PALETTE_SIZE;

/**
 * Names the style classes that colour a chart series and its legend swatch, so the stylesheet is the only place that
 * knows the colours. A tone gives a meaningful colour (income green); otherwise the series takes a colour of the
 * palette by position, and once the palette is used up the next rounds repeat its colours with a dash pattern, so two
 * lines never look the same.
 */
public final class SeriesStyle {

    private SeriesStyle() {
    }

    public static String[] classes(Tone tone, int index) {
        if (tone != null) {
            return new String[] {"uk-series-" + tone.name().toLowerCase()};
        }
        String color = "uk-series-" + (index % PALETTE_SIZE);
        int round = index / PALETTE_SIZE;
        return round == 0 ? new String[] {color} : new String[] {color, "uk-dash-" + Math.min(round, 3)};
    }
}
