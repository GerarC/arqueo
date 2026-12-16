package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config;

import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemePalette;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Hands the themes plugins contribute to the theme manager. A theme that cannot be registered is logged and skipped. */
public final class PluginThemes {

    private static final System.Logger LOG = System.getLogger(PluginThemes.class.getName());

    private PluginThemes() {
    }

    /**
     * Makes the theme manager offer exactly these plugin themes: the ones of plugins that stopped are removed (the
     * default theme comes back if one was in use) and the new ones are added. Use from the JavaFX thread.
     */
    public static void sync(List<ThemeContribution> themes) {
        // Every added theme (one with its own label, unlike the built-in ones) came from a plugin.
        Set<String> registered = ThemeManager.instance().available().stream()
                .filter(variant -> variant.label().isPresent()).map(ThemeVariant::id)
                .collect(Collectors.toSet());
        Set<String> wanted = themes.stream().map(ThemeContribution::id).collect(Collectors.toSet());
        registered.stream().filter(id -> !wanted.contains(id)).forEach(ThemeManager.instance()::unregisterTheme);
        for (ThemeContribution theme : themes) {
            if (registered.contains(theme.id())) {
                continue;
            }
            try {
                ThemeManager.instance().registerTheme(theme.id(), theme.label(), theme.dark(), palette(theme),
                        theme.desktopCss());
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.WARNING, "Theme " + theme.id() + " was not registered", e);
            }
        }
    }

    private static ThemePalette palette(ThemeContribution theme) {
        var c = theme.colours();
        List<String> chart = new ArrayList<>();
        for (String name : List.of("chart1", "chart2", "chart3", "chart4", "chart5", "chart6")) {
            if (c.containsKey(name)) {
                chart.add(c.get(name));
            }
        }
        if (chart.isEmpty()) {
            chart.addAll(List.of(c.get("accent"), c.get("success"), c.get("warning"), c.get("danger")));
        }
        return new ThemePalette(c.get("background"), c.get("surface"), c.get("overlay"), c.get("highlightLow"),
                c.get("highlightMed"), c.get("highlightHigh"), c.get("muted"), c.get("subtle"), c.get("text"),
                c.get("accent"), c.get("success"), c.get("warning"), c.get("danger"), chart);
    }
}
