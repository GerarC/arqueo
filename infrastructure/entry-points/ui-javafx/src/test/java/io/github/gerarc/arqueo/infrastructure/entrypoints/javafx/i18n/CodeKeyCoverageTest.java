package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every code the code base can report must have a {@code code.*} text in both bundles. Codes that come from enums
 * are read from the enums; the parser reasons and the literal codes are strings in their classes, so they are
 * listed here and must be kept in step with those classes.
 */
class CodeKeyCoverageTest {

    /** Reasons passed to {@code StatementParseException} by the statement parsers (string literals). */
    private static final List<String> PARSE_REASONS = List.of(
            "accountNumberNotFound", "contentAfterEnd", "duplicateBalance", "duplicateValue",
            "endOfMovementsMissing", "endOfStatementMissing", "headerValuesMissing", "invalidAccountNumber",
            "invalidAmount", "invalidDate", "invalidPeriod", "missingAmount", "missingDescription",
            "movementsNotFound", "orphanSubLine", "periodNotFound", "summaryAmountMissing", "summaryFieldMissing",
            "summaryNotFound", "unexpectedSign", "unexpectedWordInAmountZone", "unexpectedWordInBranchZone",
            "unknownMonth", "unrecognizedLine", "unsupportedWithdrawalCosts");

    /** Literal codes of the use cases, domain and value objects (the constants are private to their classes). */
    private static final List<String> LITERAL_CODES = List.of(
            "import.shaMismatch", "import.unexpectedError", "import.notReconciled", "import.notAPdf",
            "statement.unsupported", "statement.ambiguous", "OVERLAP_MISMATCH",
            "account.notFound", "account.alias.tooLong", "account.alias.invalid",
            "parse.invalidAmount", "parse.dateAmbiguous", "parse.dateOutsidePeriod");

    private static List<String> allCodes() {
        List<String> codes = new ArrayList<>();
        Stream.of(PdfExtractionException.Reason.values())
                .forEach(reason -> codes.add("pdf.extraction." + reason.name()));
        Stream.of(StatementReconciliationException.Check.values())
                .forEach(check -> codes.add("statement.reconciliation." + check.name()));
        PARSE_REASONS.forEach(reason -> codes.add("statement.parse." + reason));
        codes.addAll(LITERAL_CODES);
        codes.add(ErrorMapper.UNEXPECTED_CODE);
        return codes;
    }

    @Test
    void theCodeListCoversEveryEnumValueAndEveryParserReason() {
        assertThat(allCodes())
                .contains("pdf.extraction.WRONG_PASSWORD", "statement.reconciliation.RUNNING_BALANCE",
                        "statement.parse.invalidDate")
                .hasSize(PdfExtractionException.Reason.values().length
                        + StatementReconciliationException.Check.values().length
                        + PARSE_REASONS.size() + LITERAL_CODES.size() + 1);
    }

    @Test
    void everyKnownCodeHasATextInTheEnglishBundle() {
        assertThat(missingKeys(Locale.ENGLISH)).isEmpty();
    }

    @Test
    void everyKnownCodeHasATextInTheSpanishBundle() {
        assertThat(missingKeys(Locale.forLanguageTag("es"))).isEmpty();
    }

    @Test
    void theFallbackTextExistsInBothBundles() {
        assertThat(missingKeys(Locale.ENGLISH)).doesNotContain(CodeMessages.keyOf("unknown"));
        assertThat(bundle(Locale.ENGLISH).containsKey("code.unknown")).isTrue();
        assertThat(bundle(Locale.forLanguageTag("es")).containsKey("code.unknown")).isTrue();
    }

    private static List<String> missingKeys(Locale locale) {
        ResourceBundle bundle = bundle(locale);
        return allCodes().stream()
                .map(CodeMessages::keyOf)
                .filter(key -> !bundle.containsKey(key))
                .toList();
    }

    private static ResourceBundle bundle(Locale locale) {
        return ResourceBundle.getBundle(Messages.BUNDLE_BASE_NAME, locale);
    }
}
