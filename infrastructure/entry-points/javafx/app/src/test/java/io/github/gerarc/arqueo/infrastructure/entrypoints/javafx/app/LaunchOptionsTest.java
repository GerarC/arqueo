package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.InvalidOptionsException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LaunchOptionsTest {

    @Test
    void noArgumentsMeansTheDefaultDatabaseAndNoOtherChoice() {
        LaunchOptions options = LaunchOptions.parse(List.of());

        assertThat(options.database()).isEmpty();
        assertThat(options.demo()).isFalse();
        assertThat(options.language()).isEmpty();
        assertThat(options.checkStartup()).isFalse();
    }

    @Test
    void dbOptionTakesTheFileToUse() {
        LaunchOptions options = LaunchOptions.parse(List.of("--db", "synthetic-folder/arqueo-test.db"));

        assertThat(options.database()).contains(Path.of("synthetic-folder", "arqueo-test.db"));
        assertThat(options.demo()).isFalse();
    }

    @Test
    void demoOptionSwitchesToTheDemoDatabase() {
        LaunchOptions options = LaunchOptions.parse(List.of("--demo"));

        assertThat(options.demo()).isTrue();
        assertThat(options.database()).isEmpty();
    }

    @Test
    void langOptionAcceptsEnglishAndSpanishInAnyCase() {
        assertThat(LaunchOptions.parse(List.of("--lang", "en")).language()).contains(SupportedLanguage.ENGLISH);
        assertThat(LaunchOptions.parse(List.of("--lang", "ES")).language()).contains(SupportedLanguage.SPANISH);
    }

    @Test
    void checkStartupOptionIsRecorded() {
        assertThat(LaunchOptions.parse(List.of("--check-startup")).checkStartup()).isTrue();
    }

    @Test
    void optionsCanBeCombinedInAnyOrder() {
        LaunchOptions options = LaunchOptions.parse(List.of("--lang", "es", "--check-startup", "--demo"));

        assertThat(options).isEqualTo(new LaunchOptions(Optional.empty(), true,
                Optional.of(SupportedLanguage.SPANISH), true, Optional.empty()));
    }

    @Test
    void pluginDevTakesAFolderAndImpliesDemoData() {
        LaunchOptions options = LaunchOptions.parse(List.of("--plugin-dev", "my-plugin"));

        assertThat(options.pluginDev()).contains(java.nio.file.Path.of("my-plugin"));
        assertThat(options.demo()).isTrue();
    }

    @Test
    void pluginDevCannotBeCombinedWithAnExplicitDatabase() {
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--plugin-dev", "my-plugin", "--db", "synthetic.db")))
                .isInstanceOf(InvalidOptionsException.class);
    }

    @Test
    void demoCannotBeCombinedWithAnExplicitDatabase() {
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--db", "synthetic.db", "--demo")))
                .isInstanceOf(InvalidOptionsException.class)
                .hasMessageContaining("--demo and --db cannot be used together");
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--demo", "--db", "synthetic.db")))
                .isInstanceOf(InvalidOptionsException.class);
    }

    @Test
    void unknownOptionIsRejectedWithTheListOfKnownOnes() {
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--made-up")))
                .isInstanceOf(InvalidOptionsException.class)
                .hasMessageContaining("Unknown option: --made-up")
                .hasMessageContaining("--check-startup");
    }

    @Test
    void dbWithoutAValueIsRejected() {
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--db")))
                .isInstanceOf(InvalidOptionsException.class)
                .hasMessageContaining("--db needs a value");
    }

    @Test
    void langWithoutAValueIsRejected() {
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--demo", "--lang")))
                .isInstanceOf(InvalidOptionsException.class)
                .hasMessageContaining("--lang needs a value");
    }

    @Test
    void unsupportedLanguageIsRejectedWithTheAcceptedValues() {
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--lang", "fr")))
                .isInstanceOf(InvalidOptionsException.class)
                .hasMessageContaining("Unsupported language for --lang: fr")
                .hasMessageContaining("en or es");
    }

    @Test
    void invalidPathCharactersAreRejectedAsAPathError() {
        // NUL is never allowed in a file name on any platform.
        assertThatThrownBy(() -> LaunchOptions.parse(List.of("--db", "bad\u0000name.db")))
                .isInstanceOf(InvalidOptionsException.class)
                .hasMessageContaining("Not a valid path for --db");
    }
}
