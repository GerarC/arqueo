package io.github.gerarc.arqueo.tools.fixtures;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.tools.fixtures.model.Replacement;
import io.github.gerarc.arqueo.tools.fixtures.model.Result;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Every name, number and e-mail below is made up. */
class FixtureAnonymizerTest {

    private static ExtractedDocument documentWith(String... texts) {
        List<TextWord> words = new java.util.ArrayList<>();
        double x = 10;
        for (String text : texts) {
            words.add(new TextWord(text, x, 100, 20, 8));
            x += 30;
        }
        return new ExtractedDocument("f".repeat(64), List.of(new PageContent(1, 612, 792, words)));
    }

    private static List<String> texts(Result result) {
        return result.document().pages().get(0).words().stream().map(TextWord::text).toList();
    }

    @Test
    void replacesLongDigitRunsWithDifferentDigitsOfTheSameLength() {
        Result result = new FixtureAnonymizer(List.of())
                .anonymize(documentWith("12345678901", "1234567890", "123456"));

        List<String> texts = texts(result);
        assertThat(texts.get(0)).hasSize(11).matches("\\d+").isNotEqualTo("12345678901");
        assertThat(texts.get(1)).hasSize(10).matches("\\d+").isNotEqualTo("1234567890");
        assertThat(texts.get(2)).isEqualTo("123456");
        assertThat(result.replacements()).extracting(Replacement::rule).containsOnly("digits");
    }

    @Test
    void keepsAmountsAndDatesReadable() {
        Result result = new FixtureAnonymizer(List.of())
                .anonymize(documentWith("7,654,321.09", "20251031", "31/12", "-.02"));

        assertThat(texts(result)).containsExactly("7,654,321.09", "20251031", "31/12", "-.02");
        assertThat(result.replacements()).isEmpty();
    }

    @Test
    void replacesEmailAddresses() {
        Result result = new FixtureAnonymizer(List.of())
                .anonymize(documentWith("jane.doe@example.org"));

        assertThat(texts(result)).containsExactly("user@example.com");
        assertThat(result.replacements().get(0).rule()).isEqualTo("email");
    }

    @Test
    void replacesTermsIgnoringCaseInsideWordsAndKeepingLengthAndCase() {
        Result result = new FixtureAnonymizer(List.of("fulano", "Avenida Imaginaria", "  "))
                .anonymize(documentWith("FULANO", "Fulano", "FULANODETAL", "Avenida"));

        List<String> texts = texts(result);
        assertThat(texts.get(0)).hasSize(6).isUpperCase().isNotEqualToIgnoringCase("fulano");
        assertThat(texts.get(1)).hasSize(6).isNotEqualToIgnoringCase("fulano");
        assertThat(Character.isUpperCase(texts.get(1).charAt(0))).isTrue();
        assertThat(texts.get(2)).hasSize(11).endsWith("DETAL").doesNotContainIgnoringCase("fulano");
        assertThat(texts.get(3)).isEqualTo("Avenida"); // only the full term "Avenida Imaginaria" would match
    }

    @Test
    void sameInputGivesSameOutputSoTheFixtureIsStable() {
        FixtureAnonymizer anonymizer = new FixtureAnonymizer(List.of("fulano"));
        ExtractedDocument document = documentWith("FULANO", "12345678901");

        assertThat(anonymizer.anonymize(document).document()).isEqualTo(anonymizer.anonymize(document).document());
    }

    @Test
    void replacesTheFileHashAndKeepsLayout() {
        ExtractedDocument document = documentWith("hello");

        ExtractedDocument anonymized = new FixtureAnonymizer(List.of()).anonymize(document).document();

        assertThat(anonymized.sha256()).hasSize(64).isNotEqualTo(document.sha256());
        TextWord before = document.pages().get(0).words().get(0);
        TextWord after = anonymized.pages().get(0).words().get(0);
        assertThat(after.x()).isEqualTo(before.x());
        assertThat(after.y()).isEqualTo(before.y());
        assertThat(after.width()).isEqualTo(before.width());
    }
}
