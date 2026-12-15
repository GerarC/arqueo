package io.github.gerarc.arqueo.example.theme;

import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.DUSK_COLOURS;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.THEME_CSS_RESOURCE;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.THEME_ID;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.THEME_LABEL;

/** A dark theme: a palette, plus a stylesheet bundled in the JAR that rounds the controls. */
public final class ExampleThemes {

    private ExampleThemes() {
    }

    public static ThemeContribution dusk() {
        return new ThemeContribution(THEME_ID, THEME_LABEL, true, DUSK_COLOURS, Optional.of(css()));
    }

    private static String css() {
        try (InputStream in = ExampleThemes.class.getResourceAsStream(THEME_CSS_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("The theme stylesheet is missing from the plugin: " + THEME_CSS_RESOURCE);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
