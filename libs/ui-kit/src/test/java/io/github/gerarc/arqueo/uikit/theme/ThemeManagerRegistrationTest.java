package io.github.gerarc.arqueo.uikit.theme;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** A registered theme is selectable by id, brings its own stylesheet after the generated colours, and ids are unique. */
class ThemeManagerRegistrationTest {

    private static ThemePalette palette() {
        return new ThemePalette("#101010", "#181818", "#202020", "#242424", "#303030", "#404040", "#707070",
                "#909090", "#eeeeee", "#ff8800", "#00cc88", "#ffcc00", "#ff3355", List.of("#ff8800"));
    }

    @Test
    void theExtraCssComesAfterTheGeneratedColoursAndTheThemeIsFoundById() throws IOException {
        ThemeVariant theme = ThemeManager.instance().registerTheme("test-extra-css", "Test", true, palette(),
                Optional.of(".button { -fx-background-radius: 20; }"));

        String css = Files.readString(Path.of(URI.create(theme.stylesheetUrl())));
        assertThat(css).contains("-color-bg-default: #101010").endsWith(".button { -fx-background-radius: 20; }");
        assertThat(ThemeManager.instance().find("test-extra-css")).contains(theme);
        assertThat(theme.label()).contains("Test");
    }

    @Test
    void aSecondThemeWithTheSameIdIsRejected() {
        ThemeManager.instance().registerTheme("test-duplicate", "One", false, palette());

        assertThatThrownBy(() -> ThemeManager.instance().registerTheme("test-duplicate", "Two", false, palette()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ThemeManager.instance().registerTheme("rose-pine", "Clash", true, palette()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
