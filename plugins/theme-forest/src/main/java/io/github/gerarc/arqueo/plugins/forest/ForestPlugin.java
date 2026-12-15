package io.github.gerarc.arqueo.plugins.forest;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;

import java.util.Map;

/** A dark green theme made only of a palette. */
public final class ForestPlugin implements ArqueoPlugin {

    private static final Map<String, String> COLOURS = Map.ofEntries(
            Map.entry("background", "#0f1a14"), Map.entry("surface", "#14231a"), Map.entry("overlay", "#1c3024"),
            Map.entry("highlightLow", "#172a1e"), Map.entry("highlightMed", "#2b4535"),
            Map.entry("highlightHigh", "#3b5d47"), Map.entry("muted", "#6f8f7b"), Map.entry("subtle", "#9db9a7"),
            Map.entry("text", "#e3efe7"), Map.entry("accent", "#8fcf8f"), Map.entry("success", "#6fd09a"),
            Map.entry("warning", "#e3c26b"), Map.entry("danger", "#e88a80"), Map.entry("chart1", "#8fcf8f"),
            Map.entry("chart2", "#6fb8c9"), Map.entry("chart3", "#e3c26b"), Map.entry("chart4", "#d98fb0"),
            Map.entry("chart5", "#b79fe0"), Map.entry("chart6", "#e8a070"));

    @Override
    public void register(PluginContext context) {
        context.contribute(new ThemeContribution("forest.dark", "Forest", true, COLOURS));
    }
}
