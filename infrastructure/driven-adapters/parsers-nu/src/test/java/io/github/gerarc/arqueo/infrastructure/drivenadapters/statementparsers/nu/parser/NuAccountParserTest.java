package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.extraction.model.*;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants;
import io.github.gerarc.arqueo.tools.fixtures.FixtureJson;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the Nu parser on a SYNTHETIC statement (invented person, account number, plate and amounts, same layout
 * as the real format) and checks it against the expected result stored next to it. Negative cases are built by
 * mutating the loaded fixture in code.
 */
class NuAccountParserTest {

    // --- shape of the expected-result JSON ---
    record ExpectedPeriod(String from, String to) {
    }

    record ExpectedAccount(String institution, String kind, String last4, String numberHash) {
    }

    record ExpectedRef(int page, int line) {
    }

    record ExpectedTransaction(String date, String amount, String description, int page, int line) {
    }

    record Expected(ExpectedPeriod period, ExpectedAccount account, String openingBalance, String closingBalance,
            String totalCredits, String totalDebits, String financialTransactionTax, String withdrawalCosts,
            String interestPaid, Map<String, ExpectedRef> sources, List<ExpectedTransaction> transactions) {
    }

    private static final String FIXTURE = "/fixtures/nu-account-synthetic.json";
    private static final String EXPECTED = "/fixtures/nu-account-synthetic.expected.json";

    /** Width of one character in the synthetic fixture (points). */
    private static final double CHAR = 5.0;
    private static final double HEIGHT = 8.0;
    private static final String ACCOUNT_NUMBER = "70318264";
    private static final String PLATE = "ABC123";
    private static final String TAX_LABEL = "Impuesto del 4x1000";
    private static final String YIELD_LABEL = "Rendimiento total de tu cuenta";

    private static ExtractedDocument fixture;
    private static Expected expected;

    private final NuAccountParser parser = new NuAccountParser();

    @BeforeAll
    static void load() throws IOException {
        try (InputStream in = NuAccountParserTest.class.getResourceAsStream(FIXTURE)) {
            fixture = FixtureJson.read(in);
        }
        try (InputStream in = NuAccountParserTest.class.getResourceAsStream(EXPECTED)) {
            expected = JsonMapper.builder().build().readValue(in, Expected.class);
        }
    }

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static ExpectedRef ref(String key) {
        return expected.sources().get(key);
    }

    // ------------------------------------------------------------------ happy path

    @Test
    void parsesTheSyntheticStatementIntoTheExpectedModel() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.account().institution().code()).isEqualTo(expected.account().institution());
        assertThat(statement.account().kind().name()).isEqualTo(expected.account().kind());
        assertThat(statement.account().last4()).isEqualTo(expected.account().last4());
        assertThat(statement.account().numberHash()).isEqualTo(expected.account().numberHash());
        assertThat(statement.period().from()).isEqualTo(LocalDate.parse(expected.period().from()));
        assertThat(statement.period().to()).isEqualTo(LocalDate.parse(expected.period().to()));
        assertThat(statement.openingBalance().money()).isEqualTo(cop(expected.openingBalance()));
        assertThat(statement.closingBalance().money()).isEqualTo(cop(expected.closingBalance()));
        assertThat(statement.summary().totalCredits().money()).isEqualTo(cop(expected.totalCredits()));
        assertThat(statement.summary().totalDebits().money()).isEqualTo(cop(expected.totalDebits()));
        assertThat(printed(statement, FactKind.TAX).money().negate())
                .isEqualTo(cop(expected.financialTransactionTax()));
        assertThat(printed(statement, FactKind.FEE_CHARGED).money().negate())
                .isEqualTo(cop(expected.withdrawalCosts()));
        assertThat(printed(statement, FactKind.INTEREST_EARNED).money()).isEqualTo(cop(expected.interestPaid()));
    }

    @Test
    void reportsTheStatementAsReconciledAndTheInstitutionAsNu() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(statement.institution().code()).isEqualTo("nu");
        assertThat(statement.fileSha256()).isEqualTo(fixture.sha256());
    }

    @Test
    void parsesEveryMovementInDocumentOrderWithoutRunningBalanceOrCategory() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.transactions()).hasSameSizeAs(expected.transactions());
        for (int i = 0; i < expected.transactions().size(); i++) {
            ExpectedTransaction want = expected.transactions().get(i);
            Transaction got = statement.transactions().get(i);
            assertThat(got.date()).as("date of #%d", i).isEqualTo(LocalDate.parse(want.date()));
            assertThat(got.amount()).as("amount of #%d", i).isEqualTo(cop(want.amount()));
            assertThat(got.description()).as("description of #%d", i).isEqualTo(want.description());
            assertThat(got.balanceAfter()).as("balance of #%d", i).isEmpty();
            assertThat(got.type()).isEqualTo(TransactionType.UNCLASSIFIED);
            assertThat(got.category()).isEmpty();
        }
    }

    @Test
    void everyFigureCarriesTheFilePageAndLineItWasReadFrom() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        for (int i = 0; i < expected.transactions().size(); i++) {
            var ref = statement.transactions().get(i).source();
            assertThat(ref.fileSha256()).isEqualTo(fixture.sha256());
            assertThat(ref.page()).as("page of #%d", i).isEqualTo(expected.transactions().get(i).page());
            assertThat(ref.line()).as("line of #%d", i).isEqualTo(expected.transactions().get(i).line());
        }
        assertSource(statement.openingBalance().source(), ref("openingBalance"));
        assertSource(statement.closingBalance().source(), ref("closingBalance"));
        assertSource(statement.summary().totalCredits().source(), ref("totalCredits"));
        assertSource(statement.summary().totalDebits().source(), ref("totalDebits"));
        assertSource(printed(statement, FactKind.TAX).source(), ref("financialTransactionTax"));
        assertSource(printed(statement, FactKind.FEE_CHARGED).source(), ref("withdrawalCosts"));
        assertSource(printed(statement, FactKind.INTEREST_EARNED).source(), ref("interestPaid"));
    }

    private static void assertSource(SourceRef actual, ExpectedRef want) {
        assertThat(actual.page()).isEqualTo(want.page());
        assertThat(actual.line()).isEqualTo(want.line());
    }

    @Test
    void everySourceLineCanBeFoundAgainWithDocumentLinesAndContainsTheDescription() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));
        List<NumberedLine> lines = DocumentLines.of(fixture);

        for (Transaction tx : statement.transactions()) {
            NumberedLine found = lines.stream()
                    .filter(line -> line.page() == tx.source().page() && line.number() == tx.source().line())
                    .findFirst().orElseThrow();
            assertThat(DocumentLines.key(found.text()))
                    .as("line %d of page %d", tx.source().line(), tx.source().page())
                    .contains(TextNormalizer.key(tx.description()));
        }
    }

    @Test
    void taxSubLinesInheritTheDateOfThePreviousDatedRowEvenAcrossThePageBreak() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        LocalDate previousDatedRow = null;
        int taxLines = 0;
        for (Transaction tx : statement.transactions()) {
            if (tx.description().equals(TAX_LABEL)) {
                assertThat(tx.date()).as("tax line on page %d", tx.source().page()).isEqualTo(previousDatedRow);
                taxLines++;
            } else if (!tx.description().equals(YIELD_LABEL)) {
                previousDatedRow = tx.date();
            }
        }
        assertThat(taxLines).isEqualTo(
                (int) expected.transactions().stream().filter(t -> t.description().equals(TAX_LABEL)).count());

        int firstTaxOnPageThree = indexOfFirst(statement, tx -> tx.source().page() == 3);
        Transaction taxAfterBreak = statement.transactions().get(firstTaxOnPageThree);
        Transaction lastRowOfPageTwo = statement.transactions().get(firstTaxOnPageThree - 1);
        assertThat(taxAfterBreak.description()).isEqualTo(TAX_LABEL);
        assertThat(taxAfterBreak.date()).isEqualTo(LocalDate.of(2025, 9, 26));
        assertThat(lastRowOfPageTwo.description()).isEqualTo("Pagaste servicio Demo");
        assertThat(lastRowOfPageTwo.date()).isEqualTo(LocalDate.of(2025, 9, 26));
    }

    private static int indexOfFirst(AccountStatement statement, Predicate<Transaction> predicate) {
        for (int i = 0; i < statement.transactions().size(); i++) {
            if (predicate.test(statement.transactions().get(i))) {
                return i;
            }
        }
        throw new AssertionError("no transaction matches");
    }

    @Test
    void yieldIsDatedTheLastDayOfThePeriodAndSitsOnPageThree() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        Transaction yield = statement.transactions().get(statement.transactions().size() - 1);
        assertThat(yield.description()).isEqualTo(YIELD_LABEL);
        assertThat(yield.date()).isEqualTo(LocalDate.of(2025, 9, 30));
        assertThat(yield.amount()).isEqualTo(cop(expected.interestPaid()));
        assertThat(yield.source().page()).isEqualTo(3);
    }

    @Test
    void movementsAddUpToTheDifferenceBetweenClosingAndOpeningBalance() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        Money total = cop("0.00");
        for (Transaction tx : statement.transactions()) {
            total = total.plus(tx.amount());
        }
        assertThat(total).isEqualTo(statement.closingBalance().money().minus(statement.openingBalance().money()));
    }

    @Test
    void identifiesTheAccountWithoutKeepingItsFullNumberOrThePlateOrTheName() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.account().last4()).isEqualTo("8264");
        assertThat(statement.account().toString()).doesNotContain(ACCOUNT_NUMBER).doesNotContain(PLATE);
        assertThat(statement.toString())
                .doesNotContain(ACCOUNT_NUMBER)
                .doesNotContain(PLATE)
                .doesNotContain("Persona Ficticia")
                .doesNotContain("CC-");
    }

    // ------------------------------------------------------------------ supports and id

    @Test
    void supportsTheNuStatementAndHasTheNuAccountId() {
        assertThat(parser.supports(fixture)).isTrue();
        assertThat(parser.id()).isEqualTo("nu-account");
        assertThat(parser.id()).isEqualTo(NuAccountParserConstants.ID);
    }

    @Test
    void doesNotSupportAnUnrelatedDocument() {
        ExtractedDocument unrelated = new ExtractedDocument(fixture.sha256(), List.of(new PageContent(1, 595, 842,
                List.of(word("Hello", 10, 10), word("world", 40, 10)))));

        assertThat(parser.supports(unrelated)).isFalse();
    }

    @Test
    void doesNotSupportAnEmptyDocument() {
        assertThat(parser.supports(new ExtractedDocument(fixture.sha256(), List.of()))).isFalse();
    }

    @Test
    void doesNotSupportTheStatementWhenTheSummaryTitleSaysMovimientoInstead() {
        ExtractedDocument renamed = renameWord(fixture, 1, "movimientos", "movimiento");

        assertThat(parser.supports(renamed)).isFalse();
    }

    // ------------------------------------------------------------------ reconciliation failures

    @Test
    void failsWhenTheTotalOfCreditsIsNotTheSumOfTheMovementsThatCameIn() {
        ExpectedRef where = ref("totalCredits");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "+$9.999.999,99");

        assertReconciliationFailure(broken, Check.TOTAL_CREDITS, where, expected.totalCredits(), "9999999.99");
    }

    @Test
    void failsWhenTheTotalOfDebitsIsNotTheSumOfTheMovementsThatWentOut() {
        ExpectedRef where = ref("totalDebits");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "-$9.999.999,99");

        assertReconciliationFailure(broken, Check.TOTAL_DEBITS, where, expected.totalDebits(), "9999999.99");
    }

    @Test
    void failsWhenATaxSubLineDoesNotAddUpToThePrintedTaxTotal() {
        ExpectedTransaction firstTax = firstTaxTransaction();
        ExtractedDocument broken = replaceLastWordOf(fixture, firstTax.page(), firstTax.line(), "-$999,99");
        String rowsTax = new BigDecimal(expected.financialTransactionTax())
                .subtract(new BigDecimal(firstTax.amount().replace("-", "")))
                .add(new BigDecimal("999.99")).toPlainString();

        assertReconciliationFailure(broken, Check.FINANCIAL_TRANSACTION_TAX, ref("financialTransactionTax"),
                rowsTax, expected.financialTransactionTax());
    }

    @Test
    void failsWhenThePrintedTaxTotalDoesNotMatchTheTaxSubLines() {
        ExpectedRef where = ref("financialTransactionTax");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "-$9.999,99");

        assertReconciliationFailure(broken, Check.FINANCIAL_TRANSACTION_TAX, where, expected.financialTransactionTax(),
                "9999.99");
    }

    @Test
    void failsWhenThePrintedYieldDoesNotMatchTheYieldLineOnPageThree() {
        ExpectedTransaction yieldRow = expected.transactions().get(expected.transactions().size() - 1);
        ExpectedRef where = ref("interestPaid");
        ExtractedDocument broken = replaceLastWordOf(fixture, yieldRow.page(), yieldRow.line(), "+$9.999,99");

        assertReconciliationFailure(broken, Check.INTEREST, where, "9999.99", expected.interestPaid());
    }

    @Test
    void failsWhenTheYieldLineIsRemovedButTheNoteAboutYieldsRemains() {
        ExpectedTransaction yieldRow = expected.transactions().get(expected.transactions().size() - 1);
        ExtractedDocument broken = removeLine(fixture, yieldRow.page(), yieldRow.line());

        assertReconciliationFailure(broken, Check.INTEREST, ref("interestPaid"), "0.00", expected.interestPaid());
    }

    @Test
    void failsWhenTheOpeningBalanceDoesNotFitTheRowsAndTheClosingBalance() {
        ExpectedRef where = ref("openingBalance");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "$1.000.000,00");
        String equation = new BigDecimal(expected.closingBalance())
                .subtract(new BigDecimal(expected.openingBalance()).subtract(new BigDecimal("1000000.00")))
                .toPlainString();

        assertReconciliationFailure(broken, Check.BALANCE_EQUATION, ref("closingBalance"), equation,
                expected.closingBalance());
    }

    @Test
    void failsWhenTheClosingBalanceIsNotTheBalanceTheFiguresImply() {
        ExpectedRef where = ref("closingBalance");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "$1.000.000,00");

        assertReconciliationFailure(broken, Check.BALANCE_EQUATION, where, expected.closingBalance(), "1000000.00");
    }

    private ExpectedTransaction firstTaxTransaction() {
        return expected.transactions().stream().filter(t -> t.description().equals(TAX_LABEL)).findFirst()
                .orElseThrow();
    }

    private void assertReconciliationFailure(ExtractedDocument broken, Check check, ExpectedRef where,
            String expectedAmount, String actualAmount) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class, e -> {
                    assertThat(e.check()).isEqualTo(check);
                    assertThat(e.params()).containsEntry("check", check.name())
                            .containsEntry("page", String.valueOf(where.page()))
                            .containsEntry("line", String.valueOf(where.line()))
                            .containsEntry("expected", expectedAmount)
                            .containsEntry("actual", actualAmount);
                });
    }

    // ------------------------------------------------------------------ layout failures (never dropped silently)

    @Test
    void failsWhenTheMonthOfARowIsNotAKnownAbbreviation() {
        ExtractedDocument broken = replaceWordAt(fixture, 2, 3, 1, "xyz");

        assertLayoutFailure(broken, "statement.parse.unknownMonth", 2, 3);
    }

    @Test
    void failsWhenARowDayIsOutsideTheSeptemberPeriod() {
        ExtractedDocument broken = replaceWordAt(fixture, 2, 3, 0, "31");

        assertLayoutFailure(broken, "statement.parse.invalidDate", 2, 3);
    }

    @Test
    void failsOnAStrayLineBetweenTwoRows() {
        ExtractedDocument broken = addLine(fixture, 2, List.of(word("TEXTO", 121, 188.4)));

        assertLayoutFailure(broken, "statement.parse.unrecognizedLine", 2, 4);
    }

    @Test
    void failsOnAWrappedDescriptionLineWithoutAnAmount() {
        ExtractedDocument broken = addLine(fixture, 2, List.of(word("continuacion", 121, 188.4)));

        assertLayoutFailure(broken, "statement.parse.unrecognizedLine", 2, 4);
    }

    @Test
    void failsWhenTheMovementsTitleIsMissing() {
        ExtractedDocument broken = removeWord(fixture, 2, "Movimientos");

        assertLayoutFailure(broken, "statement.parse.movementsNotFound");
    }

    @Test
    void failsWhenTheYieldLineAndTheNoteAreBothMissing() {
        ExpectedTransaction yieldRow = expected.transactions().get(expected.transactions().size() - 1);
        // Yield line, then the note that moves up into its place.
        ExtractedDocument broken = removeLine(removeLine(fixture, 3, yieldRow.line()), 3, yieldRow.line());
        // Page 4 holds customer-service text (not movements): remove it so that nothing after the movements is read.
        broken = removeWordsBetweenY(broken, 4, 100.0, 200.0);

        assertLayoutFailure(broken, "statement.parse.endOfMovementsMissing", 3);
    }

    @Test
    void failsToReconcileWhenTheYieldLineAndItsNoteAreMissing() {
        // The customer-service heading now closes the movements, so the missing yield shows up as a mismatch.
        ExpectedTransaction yieldRow = expected.transactions().get(expected.transactions().size() - 1);
        ExtractedDocument broken = removeLine(removeLine(fixture, 3, yieldRow.line()), 3, yieldRow.line());

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class,
                        e -> assertThat(e.check()).isEqualTo(Check.INTEREST));
    }

    @Test
    void failsWhenASummaryLabelIsMissing() {
        ExtractedDocument broken = renameWord(fixture, 1, "inicio", "comienzo");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class, e -> {
                    assertThat(e.code()).isEqualTo("statement.parse.summaryFieldMissing");
                    assertThat(e.params()).containsEntry("field", "Tu dinero al inicio del mes");
                });
    }

    @Test
    void failsWhenTheSummaryTitleIsNotFound() {
        ExtractedDocument broken = renameWord(fixture, 1, "movimientos", "movimiento");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class,
                        e -> assertThat(e.code()).isEqualTo("statement.parse.summaryNotFound"));
    }

    @Test
    void failsWhenARowAmountHasNoDollarSign() {
        ExtractedDocument broken = replaceLastWordOf(fixture, 2, 3, "1.850.000,00");

        assertLayoutFailure(broken, "statement.parse.invalidAmount", 2, 3);
    }

    @Test
    void failsWhenARowAmountHasADollarSignButNoSign() {
        ExtractedDocument broken = replaceLastWordOf(fixture, 2, 3, "$1.850.000,00");

        assertLayoutFailure(broken, "statement.parse.invalidAmount", 2, 3);
    }

    @Test
    void failsWhenASummaryOutflowIsPrintedWithAPlusSign() {
        ExpectedRef where = ref("totalDebits");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "+$1.906.310,00");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class, e -> {
                    assertThat(e.code()).isEqualTo("statement.parse.unexpectedSign");
                    assertThat(e.params()).containsEntry("page", "1")
                            .containsEntry("line", String.valueOf(where.line()));
                });
    }

    @Test
    void failsWhenATaxSubLineIsPrintedWithAPlusSign() {
        ExpectedTransaction firstTax = firstTaxTransaction();
        ExtractedDocument broken = replaceLastWordOf(fixture, firstTax.page(), firstTax.line(), "+$345,80");

        assertLayoutFailure(broken, "statement.parse.unexpectedSign", firstTax.page(), firstTax.line());
    }

    @Test
    void failsOnATaxSubLineThatComesBeforeAnyDatedRow() {
        ExtractedDocument broken = addLine(fixture, 2, List.of(
                word("Impuesto", 121, 150.0), word("del", 166, 150.0), word("4x1000", 186, 150.0),
                word("-$12,00", 531 - CHAR * 7, 150.0)));

        assertLayoutFailure(broken, "statement.parse.orphanSubLine", 2, 3);
    }

    @Test
    void failsWhenARowHasNoDescription() {
        ExtractedDocument broken = removeWordsOnLine(fixture, 2, 3, w -> w.x() > 110 && w.x() < 300);

        assertLayoutFailure(broken, "statement.parse.missingDescription", 2, 3);
    }

    @Test
    void failsWhenARowHasNoAmount() {
        ExtractedDocument broken = removeLastWordOf(fixture, 2, 3);

        assertLayoutFailure(broken, "statement.parse.missingAmount", 2, 3);
    }

    @Test
    void failsWhenThePeriodStartsInOctoberAndEndsInTheCalendarMonthOfSeptember() {
        ExtractedDocument broken = renameWord(renameWord(renameWord(
                fixture, 1, "01", "15"), 1, "30", "14"), 1, "SEP", "OCT");

        assertLayoutFailure(broken, "statement.parse.invalidPeriod", 1, 8);
    }

    @Test
    void failsWhenThePeriodEndsOnADayThatSeptemberDoesNotHave() {
        ExtractedDocument broken = renameWord(fixture, 1, "30", "31");

        assertLayoutFailure(broken, "statement.parse.invalidPeriod", 1, 8);
    }

    @Test
    void failsWhenTheAccountNumberLabelIsMissing() {
        ExtractedDocument broken = removeWord(fixture, 1, "Período");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class,
                        e -> assertThat(e.code()).isEqualTo("statement.parse.accountNumberNotFound"));
    }

    @Test
    void failsWhenTheAccountNumberIsNotDigits() {
        ExtractedDocument broken = renameWord(fixture, 1, ACCOUNT_NUMBER, "1234ABCD");

        assertLayoutFailure(broken, "statement.parse.invalidAccountNumber", 1, 8);
    }

    @Test
    void failsWhenTheWithdrawalCostsAreNotZero() {
        ExpectedRef where = ref("withdrawalCosts");
        ExtractedDocument broken = replaceLastWordOf(fixture, where.page(), where.line(), "$1.000,00");

        assertLayoutFailure(broken, "statement.parse.unsupportedWithdrawalCosts", where.page(), where.line());
    }

    @Test
    void failsOnAMovementLikeLineAfterTheEndOfMovementsOnTheSamePage() {
        ExtractedDocument broken = addLine(fixture, 3, List.of(
                word("05", 68.0, 320.0), word("sep", 83.5, 320.0), word("Compra", 121.0, 320.0),
                word("Extra", 156.0, 320.0), word("-$10,00", 531 - CHAR * 7, 320.0)));

        assertLayoutFailure(broken, "statement.parse.contentAfterEnd", 3, 10);
    }

    /**
     * Regression: statements of some months have only two pages, so the customer-service block comes on the same
     * page right after the yield note. Text that does not look like a movement row must be ignored there.
     */
    @Test
    void ignoresCustomerServiceTextAfterTheYieldNoteOnTheSamePage() {
        ExtractedDocument withBlock = addLine(fixture, 3, List.of(
                word("Preguntas", 48.0, 320.0), word("sobre", 100.0, 320.0), word("tu", 140.0, 320.0)));
        withBlock = addLine(withBlock, 3, List.of(
                word("63", 48.0, 332.0), word("Oficina", 62.9, 332.0), word("601", 99.3, 332.0),
                word("Horarios", 124.1, 332.0)));

        AccountStatement statement = (AccountStatement) single(parser.parse(withBlock));

        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
    }

    @Test
    void failsOnAMovementLikeLineAfterTheEndOfMovementsOnAnotherPage() {
        ExtractedDocument broken = addLine(fixture, 4, List.of(
                word("05", 68.0, 210.0), word("sep", 83.5, 210.0), word("Compra", 121.0, 210.0),
                word("Extra", 156.0, 210.0), word("-$10,00", 531 - CHAR * 7, 210.0)));

        assertLayoutFailure(broken, "statement.parse.contentAfterEnd", 4, 5);
    }

    @Test
    void acceptsTheMovementsTitleRepeatedAtTheTopOfPageThree() {
        ExtractedDocument repeated = addLine(fixture, 3, List.of(word("Movimientos", 116.0, 60.0)));

        AccountStatement statement = (AccountStatement) single(parser.parse(repeated));

        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(statement.transactions()).hasSameSizeAs(expected.transactions());
    }

    // ------------------------------------------------------------------ assertions on layout failures

    private void assertLayoutFailure(ExtractedDocument broken, String code) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class,
                        e -> assertThat(e.code()).isEqualTo(code));
    }

    private void assertLayoutFailure(ExtractedDocument broken, String code, int page, int line) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class, e -> {
                    assertThat(e.code()).isEqualTo(code);
                    assertThat(e.params()).containsEntry("page", String.valueOf(page))
                            .containsEntry("line", String.valueOf(line));
                });
    }

    private void assertLayoutFailure(ExtractedDocument broken, String code, int page) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class, e -> {
                    assertThat(e.code()).isEqualTo(code);
                    assertThat(e.params()).containsEntry("page", String.valueOf(page));
                });
    }

    // ------------------------------------------------------------------ fixture surgery (copies, never the file)

    private static TextWord word(String text, double x, double y) {
        return new TextWord(text, x, y, CHAR * text.length(), HEIGHT);
    }

    /** The same word with another text, keeping its right edge so that right-aligned amounts stay aligned. */
    private static TextWord withText(TextWord original, String text) {
        double width = CHAR * text.length();
        return new TextWord(text, original.right() - width, original.y(), width, original.height());
    }

    private static ExtractedDocument mapPage(ExtractedDocument document, int pageNumber,
            UnaryOperator<List<TextWord>> change) {
        List<PageContent> pages = new ArrayList<>();
        for (PageContent page : document.pages()) {
            List<TextWord> words = page.pageNumber() == pageNumber
                    ? change.apply(new ArrayList<>(page.words()))
                    : page.words();
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        return new ExtractedDocument(document.sha256(), pages);
    }

    private static TextLine line(ExtractedDocument document, int page, int number) {
        return LineGrouper.group(document.pages().get(page - 1).words()).get(number - 1);
    }

    private static int indexOfText(List<TextWord> words, String text) {
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).text().equals(text)) {
                return i;
            }
        }
        throw new AssertionError("word not found: " + text);
    }

    private static ExtractedDocument renameWord(ExtractedDocument document, int page, String oldText, String newText) {
        return mapPage(document, page, words -> {
            int i = indexOfText(words, oldText);
            words.set(i, withText(words.get(i), newText));
            return words;
        });
    }

    private static ExtractedDocument removeWord(ExtractedDocument document, int page, String text) {
        return mapPage(document, page, words -> {
            words.remove(indexOfText(words, text));
            return words;
        });
    }

    private static ExtractedDocument replaceWordAt(ExtractedDocument document, int page, int lineNumber, int index,
            String newText) {
        TextWord target = line(document, page, lineNumber).words().get(index);
        return mapPage(document, page, words -> {
            int i = words.indexOf(target);
            words.set(i, withText(target, newText));
            return words;
        });
    }

    private static ExtractedDocument replaceLastWordOf(ExtractedDocument document, int page, int lineNumber,
            String newText) {
        List<TextWord> words = line(document, page, lineNumber).words();
        return replaceWordAt(document, page, lineNumber, words.size() - 1, newText);
    }

    private static ExtractedDocument removeLastWordOf(ExtractedDocument document, int page, int lineNumber) {
        List<TextWord> words = line(document, page, lineNumber).words();
        TextWord target = words.get(words.size() - 1);
        return mapPage(document, page, current -> {
            current.remove(current.indexOf(target));
            return current;
        });
    }

    /** Removes every word of the page whose baseline lies strictly between the two y values. */
    private static ExtractedDocument removeWordsBetweenY(ExtractedDocument document, int page, double minY,
            double maxY) {
        return mapPage(document, page, words -> {
            words.removeIf(w -> w.y() > minY && w.y() < maxY);
            return words;
        });
    }

    private static ExtractedDocument removeWordsOnLine(ExtractedDocument document, int page, int lineNumber,
            Predicate<TextWord> which) {
        Set<TextWord> targets = new HashSet<>();
        for (TextWord word : line(document, page, lineNumber).words()) {
            if (which.test(word)) {
                targets.add(word);
            }
        }
        return mapPage(document, page, words -> {
            words.removeIf(targets::contains);
            return words;
        });
    }

    private static ExtractedDocument removeLine(ExtractedDocument document, int page, int lineNumber) {
        Set<TextWord> targets = new HashSet<>(line(document, page, lineNumber).words());
        return mapPage(document, page, words -> {
            words.removeIf(targets::contains);
            return words;
        });
    }

    private static ExtractedDocument addLine(ExtractedDocument document, int page, List<TextWord> extra) {
        return mapPage(document, page, words -> {
            words.addAll(extra);
            return words;
        });
    }

    /** Every parser of a single-currency document returns exactly one statement. */
    private static Statement single(List<Statement> statements) {
        assertThat(statements).hasSize(1);
        return statements.get(0);
    }
    @Test
    void translatesItsFiguresToTheCommonFacts() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.facts()).extracting(fact -> fact.kind().name())
                .containsExactly("INTEREST_EARNED", "FEE_CHARGED", "TAX");
        assertThat(statement.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(statement.fileSha256()));
    }

    private static SourcedMoney printed(AccountStatement statement, FactKind kind) {
        return statement.facts().stream().filter(fact -> fact.kind() == kind).findFirst().orElseThrow().value();
    }
}
