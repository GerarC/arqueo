package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import org.junit.jupiter.api.Test;

import java.util.MissingResourceException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MessagesTest {

    @Test
    void findReturnsEmptyForAKeyThatIsNotDefined() {
        Messages messages = new Messages(SupportedLanguage.ENGLISH);

        assertThat(messages.find("made.up.key.that.does.not.exist")).isEmpty();
    }

    @Test
    void findReturnsTheTextForAKeyThatIsDefined() {
        Messages messages = new Messages(SupportedLanguage.ENGLISH);

        assertThat(messages.find("nav.title")).contains(messages.get("nav.title"));
    }

    @Test
    void getThrowsForAKeyThatIsNotDefined() {
        Messages messages = new Messages(SupportedLanguage.ENGLISH);

        assertThatThrownBy(() -> messages.get("made.up.key.that.does.not.exist"))
                .isInstanceOf(MissingResourceException.class);
    }

    @Test
    void argumentsFillTheNumberedPlaceholders() {
        Messages messages = new Messages(SupportedLanguage.ENGLISH);

        assertThat(messages.get("nav.account", "Savings", "Bank", "1234")).isEqualTo("Savings Bank ****1234");
    }

    @Test
    void theLanguageReportsTheOneItWasCreatedFor() {
        assertThat(new Messages(SupportedLanguage.SPANISH).language()).isEqualTo(SupportedLanguage.SPANISH);
    }

    @Test
    void spanishAndEnglishTextsDifferForTheSameKey() {
        assertThat(new Messages(SupportedLanguage.SPANISH).get("nav.title"))
                .isNotBlank()
                .isNotEqualTo(new Messages(SupportedLanguage.ENGLISH).get("nav.title"));
    }

    @Test
    void supportedLanguageResolvesByLanguageAndFallsBackToEnglish() {
        assertThat(SupportedLanguage.resolve(java.util.Locale.forLanguageTag("es-MX")))
                .isEqualTo(SupportedLanguage.SPANISH);
        assertThat(SupportedLanguage.resolve(java.util.Locale.GERMANY)).isEqualTo(SupportedLanguage.ENGLISH);
    }
}
