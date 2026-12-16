package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CodeMessagesTest {

    private final Messages english = new Messages(SupportedLanguage.ENGLISH);
    private final CodeMessages codes = new CodeMessages(english);

    @Test
    void dottedCodeKeepsItsSegmentsUnderTheCodePrefix() {
        assertThat(CodeMessages.keyOf("import.notReconciled")).isEqualTo("code.import.notReconciled");
    }

    @Test
    void upperCaseWordsWithUnderscoresBecomeLowerCamelCase() {
        assertThat(CodeMessages.keyOf("OVERLAP_MISMATCH")).isEqualTo("code.overlapMismatch");
    }

    @Test
    void mixedCodeConvertsOnlyTheUpperCaseSegment() {
        assertThat(CodeMessages.keyOf("pdf.extraction.WRONG_PASSWORD"))
                .isEqualTo("code.pdf.extraction.wrongPassword");
    }

    @Test
    void segmentsThatAreAlreadyCamelCaseAreKept() {
        assertThat(CodeMessages.keyOf("statement.parse.unexpectedWordInAmountZone"))
                .isEqualTo("code.statement.parse.unexpectedWordInAmountZone");
    }

    @Test
    void knownCodeIsDescribedWithItsTranslatedText() {
        String text = codes.describe("import.notReconciled", Map.of());

        assertThat(text).isEqualTo(english.get("code.import.notReconciled"));
    }

    @Test
    void upperCaseCodeIsDescribedWithItsTranslatedText() {
        assertThat(codes.describe("OVERLAP_MISMATCH", Map.of()))
                .isEqualTo(english.get("code.overlapMismatch"));
    }

    @Test
    void unknownCodeFallsBackToTheUnknownTextWithTheRawCode() {
        String text = codes.describe("made.up.SOMETHING_NEW", Map.of());

        assertThat(text).isEqualTo(english.get("code.unknown", "made.up.SOMETHING_NEW"));
        assertThat(text).contains("made.up.SOMETHING_NEW");
    }

    @Test
    void maximumLengthParameterFillsTheAliasTooLongText() {
        String text = codes.describe("account.alias.tooLong", Map.of("max", "40"));

        assertThat(text).contains("40");
        assertThat(text).isEqualTo(english.get("code.account.alias.tooLong", "", "", "40"));
    }

    @Test
    void spanishBundleAlsoFillsTheMaximumLengthParameter() {
        CodeMessages spanish = new CodeMessages(new Messages(SupportedLanguage.SPANISH));

        assertThat(spanish.describe("account.alias.tooLong", Map.of("max", "25"))).contains("25");
    }
}
