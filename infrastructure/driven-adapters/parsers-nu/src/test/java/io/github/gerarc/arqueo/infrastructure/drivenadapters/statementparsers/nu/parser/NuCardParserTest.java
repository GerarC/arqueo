package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants;
import io.github.gerarc.arqueo.tools.fixtures.FixtureJson;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the Nu credit card parser on a SYNTHETIC statement (invented holder, card digits, amounts and dates, same
 * layout as the real format) and checks it against the expected result stored next to it. Every negative case
 * is built by mutating the loaded fixture in code, at a line that is found from the expected result or by its label.
 */
class NuCardParserTest {

    // --- shape of the expected-result JSON ---
    record ExpectedPeriod(String from, String to) {
    }

    record ExpectedAccount(String institution, String kind, String last4, String numberHash) {
    }

    record ExpectedFigure(String amount, int page, int line) {
    }

    record ExpectedTransaction(String date, String amount, String type, String description, int page, int line) {
    }

    record Expected(ExpectedPeriod period, ExpectedAccount account, String openingBalance, String closingBalance,
            Map<String, ExpectedFigure> figures, ExpectedFigure tableMinimumPayment,
            List<ExpectedTransaction> transactions) {
    }

    private static final String FIXTURE = "/fixtures/nu-card-synthetic.json";
    private static final String EXPECTED = "/fixtures/nu-card-synthetic.expected.json";
    private static final String NU_ACCOUNT_FIXTURE = "/fixtures/nu-account-synthetic.json";
    private static final String BANCOLOMBIA_FIXTURE = "/fixtures/bancolombia-savings-synthetic.json";

    /** Width of one character in the synthetic fixture (points). */
    private static final double CHAR = 5.0;
    private static final double HEIGHT = 8.0;
    private static final String HOLDER = "Usuario Ejemplo";
    private static final String STREET = "Calle Ejemplo";

    private static ExtractedDocument fixture;
    private static Expected expected;

    private final NuCardParser parser = new NuCardParser();

    @BeforeAll
    static void load() throws IOException {
        try (InputStream in = NuCardParserTest.class.getResourceAsStream(FIXTURE)) {
            fixture = FixtureJson.read(in);
        }
        try (InputStream in = NuCardParserTest.class.getResourceAsStream(EXPECTED)) {
            expected = JsonMapper.builder().build().readValue(in, Expected.class);
        }
    }

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static ExpectedFigure figure(String name) {
        return expected.figures().get(name);
    }

    private static ExpectedTransaction transaction(int index) {
        return expected.transactions().get(index);
    }

    // ------------------------------------------------------------------ happy path

    @Test
    void parsesTheSyntheticCardStatementIntoTheExpectedModel() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.account().institution().code()).isEqualTo(expected.account().institution());
        assertThat(statement.account().kind().name()).isEqualTo(expected.account().kind());
        assertThat(statement.account().last4()).isEqualTo(expected.account().last4());
        assertThat(statement.account().numberHash()).isEqualTo(expected.account().numberHash());
        assertThat(statement.period().from()).isEqualTo(LocalDate.parse(expected.period().from()));
        assertThat(statement.period().to()).isEqualTo(LocalDate.parse(expected.period().to()));
        assertThat(statement.closingBalance().money()).isEqualTo(cop(expected.closingBalance()));
        assertThat(statement.openingBalance().money()).isEqualTo(cop(expected.openingBalance()));
    }

    @Test
    void readsEveryPrintedFigureWithItsSignAndItsSourceLine() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.figures().size() + statement.facts().size()).isEqualTo(expected.figures().size());
        for (Map.Entry<String, ExpectedFigure> want : expected.figures().entrySet()) {
            CardFigure name = CardFigure.valueOf(want.getKey());
            var got = printed(statement, name);
            assertThat(got.money()).as("amount of %s", name).isEqualTo(cop(want.getValue().amount()));
            assertThat(got.source().page()).as("page of %s", name).isEqualTo(want.getValue().page());
            assertThat(got.source().line()).as("line of %s", name).isEqualTo(want.getValue().line());
        }
    }

    @Test
    void figuresAreExposedThroughAnUnmodifiableMap() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThatThrownBy(() -> statement.figures().put(CardFigure.PREVIOUS_BALANCE, null))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void reportsTheStatementAsReconciledAndTheInstitutionAsNu() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(statement.institution().code()).isEqualTo("nu");
        assertThat(statement.fileSha256()).isEqualTo(fixture.sha256());
    }

    @Test
    void parsesEveryMovementInDocumentOrderWithTheSignsOfTheAdr0024() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.transactions()).hasSameSizeAs(expected.transactions());
        for (int i = 0; i < expected.transactions().size(); i++) {
            ExpectedTransaction want = transaction(i);
            Transaction got = statement.transactions().get(i);
            assertThat(got.date()).as("date of #%d", i).isEqualTo(LocalDate.parse(want.date()));
            assertThat(got.amount()).as("amount of #%d", i).isEqualTo(cop(want.amount()));
            assertThat(got.type()).as("type of #%d", i).isEqualTo(TransactionType.valueOf(want.type()));
            assertThat(got.description()).as("description of #%d", i).isEqualTo(want.description());
            assertThat(got.balanceAfter()).isEmpty();
            assertThat(got.category()).isEmpty();
            assertThat(got.source()).isEqualTo(new SourceRef(fixture.sha256(), want.page(), want.line()));
        }
    }

    @Test
    void purchasesAndFeesAreNegativeAndPaymentsArePositive() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.transactions().get(0).amount().signum()).isNegative();
        assertThat(statement.transactions().get(1).amount().signum()).isPositive();
        assertThat(statement.transactions().get(2).amount().signum()).isNegative();
    }

    @Test
    void derivesTheOpeningBalanceFromTheClosingBalanceAndTheMovementsAndCarriesTheClosingSource() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        Money sum = cop("0.00");
        for (Transaction tx : statement.transactions()) {
            sum = sum.plus(tx.amount());
        }
        assertThat(statement.openingBalance().money()).isEqualTo(statement.closingBalance().money().minus(sum));
        assertThat(statement.openingBalance().source()).isEqualTo(statement.closingBalance().source());
        assertThat(statement.openingBalance().source().line()).isEqualTo(figure("TOTAL_DEBT").line());
    }

    @Test
    void everySourceLineCanBeFoundAgainAndContainsTheDescription() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));
        List<TextLine> page2 = LineGrouper.group(fixture.pages().get(1).words());

        for (Transaction tx : statement.transactions()) {
            String lineText = page2.get(tx.source().line() - 1).words().stream().map(TextWord::text)
                    .reduce("", (a, b) -> a + " " + b);
            assertThat(lineText).as("line %d of page 2", tx.source().line()).contains(tx.description().split(" ")[0]);
        }
    }

    @Test
    void readsTheCreditLineFromTheLeftBlockOfTheSummary() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(printed(statement, CardFigure.CREDIT_LIMIT).money()).isEqualTo(cop("2500000.00"));
        assertThat(statement.figures().get(CardFigure.USED_CREDIT).money()).isEqualTo(cop("47250.00"));
        assertThat(printed(statement, CardFigure.AVAILABLE_CREDIT).money()).isEqualTo(cop("2452750.00"));
    }

    @Test
    void identifiesTheCardByItsLastFourDigitsWithoutKeepingTheHolderOrTheAddress() {
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.account().last4()).isEqualTo("1234");
        assertThat(statement.toString()).doesNotContain(HOLDER).doesNotContain(STREET).doesNotContain("5678");
    }

    // ------------------------------------------------------------------ supports and id

    @Test
    void supportsTheNuCardStatementAndHasTheNuCardId() {
        assertThat(parser.supports(fixture)).isTrue();
        assertThat(parser.id()).isEqualTo("nu-card");
        assertThat(parser.id()).isEqualTo(NuCardParserConstants.ID);
    }

    @Test
    void doesNotSupportTheNuAccountStatement() {
        assertThat(parser.supports(loadFixture(NU_ACCOUNT_FIXTURE))).isFalse();
    }

    @Test
    void doesNotSupportTheBancolombiaSavingsStatement() {
        assertThat(parser.supports(loadFixture(BANCOLOMBIA_FIXTURE))).isFalse();
    }

    @Test
    void doesNotSupportAnUnrelatedDocumentOrAnEmptyOne() {
        ExtractedDocument unrelated = new ExtractedDocument(fixture.sha256(), List.of(new PageContent(1, 595, 842,
                List.of(word("Hello", 10, 10), word("world", 40, 10)))));

        assertThat(parser.supports(unrelated)).isFalse();
        assertThat(parser.supports(new ExtractedDocument(fixture.sha256(), List.of()))).isFalse();
    }

    @Test
    void doesNotSupportTheCardStatementWithoutTheCompanyFooter() {
        ExtractedDocument withoutFooter = replaceWord(fixture, 1, lineContaining(fixture, 1, "Nu"), "Nu", "Xu");

        assertThat(parser.supports(withoutFooter)).isFalse();
    }

    // ------------------------------------------------------------------ reconciliation failures

    @Test
    void failsWhenAPurchaseTotalIsNotItsValueOfTheMonthPlusItsInterest() {
        int line = expected.transactions().get(2).line();
        ExtractedDocument broken = replaceAtX(fixture, 2, line, 422.0, "$73.950,00");

        assertReconciliationFailure(broken, Check.ROW_TOTAL, 2, line, "73800.00", "73950.00");
    }

    @Test
    void failsWhenAPurchaseRemainingAmountDoesNotCloseTheInstallmentArithmetic() {
        int line = expected.transactions().get(2).line();
        ExtractedDocument broken = replaceAtX(fixture, 2, line, 504.0, "$5,00");

        assertReconciliationFailure(broken, Check.INSTALLMENTS, 2, line, "73805.00", "73800.00");
    }

    @Test
    void failsWhenThePaymentSubLinesDoNotAddUpToThePaymentValue() {
        int line = expected.transactions().get(1).line();
        ExtractedDocument broken = replaceLast(fixture, 2, lineContaining(fixture, 2, "capital"), "$65.000,00");

        assertReconciliationFailure(broken, Check.PAYMENT_SPLIT, 2, line, "65000.00", "73800.00");
    }

    @Test
    void failsWhenThePaymentTotalIsNotTheCapitalPaid() {
        int line = expected.transactions().get(1).line();
        ExtractedDocument broken = replaceAtX(fixture, 2, line, 422.0, "-$65.000,00");

        assertReconciliationFailure(broken, Check.PAYMENT_SPLIT, 2, line, "-73800.00", "-65000.00");
    }

    @Test
    void failsWhenTheTableTotalIsNotTheMinimumPaymentPrinted() {
        ExpectedFigure where = expected.tableMinimumPayment();
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$9.700,00");

        assertReconciliationFailure(broken, Check.MINIMUM_PAYMENT, where.page(), where.line(), "9500.00", "9700.00");
    }

    @Test
    void failsWhenThePrintedMinimumPaymentIsNotTheTableTotal() {
        ExpectedFigure where = figure("MINIMUM_PAYMENT");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$9.700,00");

        assertReconciliationFailure(broken, Check.MINIMUM_PAYMENT, where.page(), where.line(), "9500.00", "9700.00");
    }

    @Test
    void failsWhenTheRemainingDebtIsNotTheSumOfTheRemainingColumn() {
        ExpectedFigure where = figure("REMAINING_DEBT");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$5,00");

        assertReconciliationFailure(broken, Check.REMAINING_DEBT, where.page(), where.line(), "0.00", "5.00");
    }

    @Test
    void failsWhenTheNewChargesAreNotTheSumOfThePurchaseValuesOfTheMonth() {
        ExpectedFigure where = figure("NEW_CHARGES");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$73.950,00");

        assertReconciliationFailure(broken, Check.TOTAL_DEBITS, where.page(), where.line(), "73800.00", "73950.00");
    }

    @Test
    void failsWhenTheInterestIsNotTheSumOfTheRowInterests() {
        ExpectedFigure where = figure("INTEREST");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$7,00");

        assertReconciliationFailure(broken, Check.INTEREST, where.page(), where.line(), "0.00", "7.00");
    }

    @Test
    void failsWhenTheManagementFeeIsNotTheSumOfTheFeeRows() {
        ExpectedFigure where = figure("MANAGEMENT_FEE");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$9.800,00");

        assertReconciliationFailure(broken, Check.FEES, where.page(), where.line(), "9500.00", "9800.00");
    }

    @Test
    void failsWhenThePaymentsAreNotTheSumOfTheCapitalPaid() {
        ExpectedFigure where = figure("PAYMENTS");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$65.000,00");

        assertReconciliationFailure(broken, Check.TOTAL_CREDITS, where.page(), where.line(), "73800.00", "65000.00");
    }

    @Test
    void failsWhenTheTotalDebtIsNotTheMinimumPaymentPlusTheRemainingDebt() {
        ExpectedFigure where = figure("TOTAL_DEBT");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$9.600,00");

        assertReconciliationFailure(broken, Check.TOTAL_DEBT, where.page(), where.line(), "9500.00", "9600.00");
    }

    @Test
    void failsWhenTheCreditLimitIsNotTheUsedPlusTheAvailableCredit() {
        ExpectedFigure where = figure("CREDIT_LIMIT");
        ExtractedDocument broken = replaceLast(fixture, where.page(), where.line(), "$2.500.100,00");

        assertReconciliationFailure(broken, Check.CREDIT_LINE, where.page(), where.line(), "2500000.00",
                "2500100.00");
    }

    // ------------------------------------------------------------------ layout failures (never dropped silently)

    @Test
    void failsWhenTheMovementsTableHeaderIsMissing() {
        ExtractedDocument broken = removeWord(fixture, 2, "Descripción");

        assertLayoutFailure(broken, "statement.parse.movementsHeaderNotFound");
    }

    @Test
    void failsWhenThePaymentMinimumLineAndTheRestOfThePageAreMissing() {
        // Without the minimum payment line the table never ends: the rest of the page must not be read as rows.
        ExtractedDocument broken = removeWordsBetweenY(fixture, 2, 205.0, 840.0);

        assertLayoutFailure(broken, "statement.parse.endOfMovementsMissing", 2);
    }

    @Test
    void failsWhenASummaryLabelIsNotOneOfTheKnownLabels() {
        int line = expected.figures().get("INTEREST").line();
        ExtractedDocument broken = replaceAtX(fixture, 1, line, 292.0, "Rendimientos");

        assertLayoutFailure(broken, "statement.parse.unrecognizedSummaryLine", 1, line);
    }

    @Test
    void failsOnAStrayLineInsideTheMovementsTable() {
        int afterFeeYear = lineContaining(fixture, 2, "manejo") + 1;
        ExtractedDocument broken = addLine(fixture, 2, List.of(word("TEXTO", 80, 100.0)));

        assertLayoutFailure(broken, "statement.parse.unrecognizedLine", 2, afterFeeYear);
    }

    @Test
    void failsWhenARowHasNoYearLine() {
        int purchase = expected.transactions().get(2).line();
        ExtractedDocument broken = removeLine(fixture, 2, lineContaining(fixture, 2, "TIENDA") + 1);

        assertLayoutFailure(broken, "statement.parse.invalidDate", 2, purchase);
    }

    @Test
    void failsWhenARowDateIsOutsideTheBilledPeriod() {
        int purchase = expected.transactions().get(2).line();
        ExtractedDocument broken = replaceAtX(fixture, 2, purchase, 30.0, "30");

        assertLayoutFailure(broken, "statement.parse.dateOutsidePeriod", 2, purchase);
    }

    @ParameterizedTest
    @ValueSource(strings = {"avances", "servicio", "conversión"})
    void failsWhenACashAdvanceServiceOrConversionChargeIsNotZero(String label) {
        int line = lineContaining(fixture, 1, label);
        ExtractedDocument broken = replaceLast(fixture, 1, line, "$5,00");

        assertLayoutFailure(broken, "statement.parse.unsupportedCharge", 1, line);
    }

    @Test
    void failsWhenARefundIsNotZero() {
        int line = expected.figures().get("REFUNDS_AND_ADJUSTMENTS").line();
        ExtractedDocument broken = replaceLast(fixture, 1, line, "$3,00");

        assertLayoutFailure(broken, "statement.parse.unsupportedRefund", 1, line);
    }

    @Test
    void failsWhenAnInstallmentPlanIsPrintedInsteadOfADash() {
        int purchase = expected.transactions().get(2).line();
        ExtractedDocument broken = replaceAtX(fixture, 2, purchase, 210.0, "1/6");

        assertLayoutFailure(broken, "statement.parse.unsupportedInstallment", 2, purchase);
    }

    @Test
    void failsWhenAPaymentIsMissingOneOfItsSubLines() {
        int payment = expected.transactions().get(1).line();
        ExtractedDocument broken = removeLine(fixture, 2, lineContaining(fixture, 2, "intereses"));

        assertLayoutFailure(broken, "statement.parse.incompletePayment", 2, payment);
    }

    @Test
    void failsWhenASummaryOutflowIsPrintedWithAPlusSign() {
        int line = expected.figures().get("PAYMENTS").line();
        ExtractedDocument broken = replaceFromEnd(fixture, 1, line, 1, "+");

        assertLayoutFailure(broken, "statement.parse.unexpectedSign", 1, line);
    }

    @Test
    void failsWhenTheTotalDebtDateIsNotTheEndOfThePeriod() {
        int line = expected.figures().get("TOTAL_DEBT").line();
        ExtractedDocument broken = replaceWord(fixture, 1, line, "28", "29");

        assertLayoutFailure(broken, "statement.parse.invalidDate", 1, line);
    }

    @Test
    void failsWhenTheDueDateIsBeforeTheCutDate() {
        int values = lineContaining(fixture, 1, "NOV");
        ExtractedDocument broken = replaceWord(fixture, 1, values, "NOV", "SEP");

        assertLayoutFailure(broken, "statement.parse.invalidPeriod", 1, values);
    }

    @Test
    void failsWhenTheCardDigitsAreMissing() {
        int digits = lineContaining(fixture, 1, STREET.split(" ")[0]);
        ExtractedDocument broken = removeWord(fixture, 1, "1234");

        assertLayoutFailure(broken, "statement.parse.cardNumberNotFound", 1, digits);
    }

    // ------------------------------------------------------------------ year rollover

    /**
     * A statement billed from 29 DIC 2026 to 27 ENE 2027: the end month is before the start month, so the end year
     * is the next one. Rows dated in both years must land on their own year.
     */
    @Test
    void readsAPeriodThatCrossesTheNewYearAndDatesEachRowInItsOwnYear() {
        ExtractedDocument rollover = rolloverFixture();

        CardStatement statement = (CardStatement) single(parser.parse(rollover));

        assertThat(statement.period().from()).isEqualTo(LocalDate.of(2026, 12, 29));
        assertThat(statement.period().to()).isEqualTo(LocalDate.of(2027, 1, 27));
        assertThat(statement.transactions()).extracting(Transaction::date).containsExactly(
                LocalDate.of(2027, 1, 3), LocalDate.of(2027, 1, 2), LocalDate.of(2026, 12, 30));
        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
    }

    private ExtractedDocument rolloverFixture() {
        int values = lineContaining(fixture, 1, "AGO");
        int cut = values;
        int feeYear = lineContaining(fixture, 2, "manejo");
        int paymentYear = lineContaining(fixture, 2, "capital") + 1;
        int fee = expected.transactions().get(0).line();
        int payment = expected.transactions().get(1).line();
        int purchase = expected.transactions().get(2).line();

        ExtractedDocument doc = fixture;
        // Billed period: 29 DIC 2026 - 27 ENE (the end year is not printed).
        doc = replaceAtX(doc, 1, values, 425.0, "29");
        doc = replaceAtX(doc, 1, values, 437.8, "DIC");
        doc = replaceAtX(doc, 1, values, 489.9, "27");
        doc = replaceAtX(doc, 1, values, 502.7, "ENE");
        // Cut date 28 ENE 2027 and due date 18 FEB 2027, both after the period.
        doc = replaceAtX(doc, 1, cut, 282.0, "28");
        doc = replaceAtX(doc, 1, cut, 295.0, "ENE");
        doc = replaceAtX(doc, 1, cut, 316.3, "2027");
        doc = replaceAtX(doc, 1, cut, 160.4, "FEB");
        doc = replaceAtX(doc, 1, cut, 182.5, "2027");
        // The total debt line names the period end as a day and a full month name: 27 ENERO.
        int totalDebt = lineContaining(fixture, 1, "HASTA");
        doc = replaceWord(doc, 1, totalDebt, "28", "27");
        doc = replaceWord(doc, 1, totalDebt, "OCTUBRE", "ENERO");
        // Rows: purchase 30 DIC 2026, payment 2 ENE 2027, fee 3 ENE 2027.
        doc = replaceAtX(doc, 2, purchase, 30.0, "30");
        doc = replaceAtX(doc, 2, purchase, 39.4, "DIC");
        doc = replaceAtX(doc, 2, payment, 30.0, "02");
        doc = replaceAtX(doc, 2, payment, 39.4, "ENE");
        doc = replaceAtX(doc, 2, paymentYear, 30.0, "2027");
        doc = replaceAtX(doc, 2, fee, 30.0, "03");
        doc = replaceAtX(doc, 2, fee, 39.4, "ENE");
        doc = replaceAtX(doc, 2, feeYear, 30.0, "2027");
        return doc;
    }

    // ------------------------------------------------------------------ helpers: assertions

    private void assertReconciliationFailure(ExtractedDocument broken, Check check, int page, int line,
            String expectedAmount, String actualAmount) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class, e -> {
                    assertThat(e.check()).isEqualTo(check);
                    assertThat(e.params()).containsEntry("check", check.name())
                            .containsEntry("page", String.valueOf(page))
                            .containsEntry("line", String.valueOf(line))
                            .containsEntry("expected", expectedAmount)
                            .containsEntry("actual", actualAmount);
                });
    }

    private void assertLayoutFailure(ExtractedDocument broken, String code) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class,
                        e -> assertThat(e.code()).isEqualTo(code));
    }

    private void assertLayoutFailure(ExtractedDocument broken, String code, int page) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class, e -> {
                    assertThat(e.code()).isEqualTo(code);
                    assertThat(e.params()).containsEntry("page", String.valueOf(page));
                });
    }

    private void assertLayoutFailure(ExtractedDocument broken, String code, int page, int line) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class, e -> {
                    assertThat(e.code()).isEqualTo(code);
                    assertThat(e.params()).containsEntry("page", String.valueOf(page))
                            .containsEntry("line", String.valueOf(line));
                });
    }

    // ------------------------------------------------------------------ helpers: fixture surgery (copies, never the file)

    private static ExtractedDocument loadFixture(String resource) {
        try (InputStream in = NuCardParserTest.class.getResourceAsStream(resource)) {
            return FixtureJson.read(in);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static TextWord word(String text, double x, double y) {
        return new TextWord(text, x, y, CHAR * text.length(), HEIGHT);
    }

    /** The same word at the same place with another text: the left edge is kept. */
    private static TextWord retext(TextWord original, String text) {
        return new TextWord(text, original.x(), original.y(), CHAR * text.length(), original.height());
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

    /** Line {@code number} (1-based) of a page, grouped exactly as the parsers group it. */
    private static TextLine line(ExtractedDocument document, int page, int number) {
        return LineGrouper.group(document.pages().get(page - 1).words()).get(number - 1);
    }

    /** The number of the one line of the page that has a word with exactly this text. */
    private static int lineContaining(ExtractedDocument document, int page, String text) {
        List<TextLine> lines = LineGrouper.group(document.pages().get(page - 1).words());
        List<Integer> hits = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).words().stream().anyMatch(w -> w.text().equals(text))) {
                hits.add(i + 1);
            }
        }
        if (hits.size() != 1) {
            throw new AssertionError("expected one line with \"" + text + "\" on page " + page + ", found " + hits);
        }
        return hits.get(0);
    }

    private static TextWord wordAtX(ExtractedDocument document, int page, int lineNumber, double x) {
        return line(document, page, lineNumber).words().stream()
                .filter(w -> Math.abs(w.x() - x) < 0.01).findFirst().orElseThrow();
    }

    private static ExtractedDocument replaceAtX(ExtractedDocument document, int page, int lineNumber, double x,
            String newText) {
        TextWord target = wordAtX(document, page, lineNumber, x);
        return mapPage(document, page, words -> {
            words.set(words.indexOf(target), retext(target, newText));
            return words;
        });
    }

    private static ExtractedDocument replaceLast(ExtractedDocument document, int page, int lineNumber,
            String newText) {
        return replaceFromEnd(document, page, lineNumber, 0, newText);
    }

    /** Replaces the word that is {@code fromEnd} places before the last word of the line (0 = the last one). */
    private static ExtractedDocument replaceFromEnd(ExtractedDocument document, int page, int lineNumber,
            int fromEnd, String newText) {
        List<TextWord> words = line(document, page, lineNumber).words();
        TextWord target = words.get(words.size() - 1 - fromEnd);
        return mapPage(document, page, current -> {
            current.set(current.indexOf(target), retext(target, newText));
            return current;
        });
    }

    private static ExtractedDocument replaceWord(ExtractedDocument document, int page, int lineNumber,
            String oldText, String newText) {
        TextWord target = line(document, page, lineNumber).words().stream()
                .filter(w -> w.text().equals(oldText)).findFirst().orElseThrow();
        return mapPage(document, page, words -> {
            words.set(words.indexOf(target), retext(target, newText));
            return words;
        });
    }

    private static ExtractedDocument removeWord(ExtractedDocument document, int page, String text) {
        return mapPage(document, page, words -> {
            words.removeIf(w -> w.text().equals(text));
            return words;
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
        CardStatement statement = (CardStatement) single(parser.parse(fixture));

        assertThat(statement.facts()).extracting(fact -> fact.kind().name())
                .containsExactly("INTEREST_CHARGED", "FEE_CHARGED", "FEE_CHARGED", "FEE_CHARGED", "FEE_CHARGED", "CREDIT_LIMIT",
                        "CREDIT_AVAILABLE", "MINIMUM_PAYMENT");
        assertThat(statement.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(statement.fileSha256()));
    }

    /** The figure as the document prints it, whether it kept its own name or became a common fact. */
    private static SourcedMoney printed(CardStatement statement, CardFigure name) {
        FactMapping mapping = NuCardParserConstants.FACTS.get(name);
        if (mapping == null) {
            return statement.figures().get(name);
        }
        SourcedMoney value = statement.facts().stream()
                .filter(fact -> fact.kind() == mapping.kind() && fact.detail().equals(mapping.detail()))
                .findFirst().orElseThrow().value();
        return mapping.sign() == FactSign.NEGATED
                ? new SourcedMoney(value.money().negate(), value.source()) : value;
    }
}
