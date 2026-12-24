package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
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
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.tools.fixtures.FixtureJson;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs the parser on a SYNTHETIC fixture (invented names, account and amounts, same layout as the real
 * format) and checks it against the expected result stored next to it.
 */
class BancolombiaSavingsParserTest {

    // --- shape of the expected-result JSON ---
    record ExpectedPeriod(String from, String to) {
    }

    record ExpectedAccount(String institution, String kind, String last4, String numberHash) {
    }

    record ExpectedRef(int page, int line) {
    }

    record ExpectedTransaction(String date, String amount, String description, String balanceAfter, int page,
            int line) {
    }

    record Expected(ExpectedPeriod period, ExpectedAccount account, String openingBalance, String closingBalance,
            String totalCredits, String totalDebits, String interestPaid, String withholdingTax,
            Map<String, ExpectedRef> sources, List<ExpectedTransaction> transactions) {
    }

    private static final String FIXTURE = "/fixtures/bancolombia-savings-synthetic.json";
    private static final String EXPECTED = "/fixtures/bancolombia-savings-synthetic.expected.json";

    private static ExtractedDocument fixture;
    private static Expected expected;

    private final BancolombiaSavingsParser parser = new BancolombiaSavingsParser();

    @BeforeAll
    static void load() throws IOException {
        try (InputStream in = BancolombiaSavingsParserTest.class.getResourceAsStream(FIXTURE)) {
            fixture = FixtureJson.read(in);
        }
        try (InputStream in = BancolombiaSavingsParserTest.class.getResourceAsStream(EXPECTED)) {
            expected = JsonMapper.builder().build().readValue(in, Expected.class);
        }
    }

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    // ------------------------------------------------------------------ happy path

    @Test
    void parsesTheSyntheticStatementIntoTheExpectedModel() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(statement.fileSha256()).isEqualTo(fixture.sha256());
        assertThat(statement.institution().code()).isEqualTo(expected.account().institution());
        assertThat(statement.account().kind().name()).isEqualTo(expected.account().kind());
        assertThat(statement.account().last4()).isEqualTo(expected.account().last4());
        assertThat(statement.account().numberHash()).isEqualTo(expected.account().numberHash());
        assertThat(statement.period().from()).isEqualTo(LocalDate.parse(expected.period().from()));
        assertThat(statement.period().to()).isEqualTo(LocalDate.parse(expected.period().to()));
        assertThat(statement.openingBalance().money()).isEqualTo(cop(expected.openingBalance()));
        assertThat(statement.closingBalance().money()).isEqualTo(cop(expected.closingBalance()));
        assertThat(statement.summary().totalCredits().money()).isEqualTo(cop(expected.totalCredits()));
        assertThat(statement.summary().totalDebits().money()).isEqualTo(cop(expected.totalDebits()));
        assertThat(printed(statement, FactKind.INTEREST_EARNED).money()).isEqualTo(cop(expected.interestPaid()));
        assertThat(printed(statement, FactKind.TAX).money().negate()).isEqualTo(cop(expected.withholdingTax()));
    }

    @Test
    void parsesEveryMovementWithItsSignedAmountDescriptionBalanceAndYear() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.transactions()).hasSameSizeAs(expected.transactions());
        for (int i = 0; i < expected.transactions().size(); i++) {
            ExpectedTransaction want = expected.transactions().get(i);
            Transaction got = statement.transactions().get(i);
            assertThat(got.date()).as("date of #%d", i).isEqualTo(LocalDate.parse(want.date()));
            assertThat(got.amount()).as("amount of #%d", i).isEqualTo(cop(want.amount()));
            assertThat(got.description()).as("description of #%d", i).isEqualTo(want.description());
            assertThat(got.balanceAfter()).as("balance of #%d", i).contains(cop(want.balanceAfter()));
            assertThat(got.type()).isEqualTo(TransactionType.UNCLASSIFIED);
            assertThat(got.category()).isEmpty();
        }
    }

    @Test
    void givesDecemberTheOldYearAndJanuaryTheNewOneBecauseThePeriodCrossesTheNewYear() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.transactions().get(0).date()).isEqualTo(LocalDate.of(2025, 12, 31));
        assertThat(statement.transactions().get(2).date()).isEqualTo(LocalDate.of(2026, 1, 2));
        assertThat(statement.transactions().get(21).date()).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    void readsAmountsPrintedWithoutIntegerDigitsAndNegativeFractions() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        List<Money> amounts = statement.transactions().stream().map(Transaction::amount).toList();
        assertThat(amounts).contains(cop("0.07"), cop("-0.03"));
    }

    @Test
    void keepsNumbersThatAreInsideADescription() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.transactions()).extracting(Transaction::description)
                .contains("C MANEJO TARJ DEB 2000 01 01");
    }

    @Test
    void everyFigureCarriesTheFilePageAndLineItWasReadFrom() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        for (int i = 0; i < expected.transactions().size(); i++) {
            SourceRef ref = statement.transactions().get(i).source();
            assertThat(ref.fileSha256()).isEqualTo(fixture.sha256());
            assertThat(ref.page()).as("page of #%d", i).isEqualTo(expected.transactions().get(i).page());
            assertThat(ref.line()).as("line of #%d", i).isEqualTo(expected.transactions().get(i).line());
        }
        assertSource(statement.openingBalance().source(), expected.sources().get("openingBalance"));
        assertSource(statement.closingBalance().source(), expected.sources().get("closingBalance"));
        assertSource(statement.summary().totalCredits().source(), expected.sources().get("totalCredits"));
        assertSource(statement.summary().totalDebits().source(), expected.sources().get("totalDebits"));
        assertSource(printed(statement, FactKind.INTEREST_EARNED).source(), expected.sources().get("interestPaid"));
    }

    private static void assertSource(SourceRef actual, ExpectedRef want) {
        assertThat(actual.page()).isEqualTo(want.page());
        assertThat(actual.line()).isEqualTo(want.line());
    }

    @Test
    void theSourceLineCanBeFoundAgainWithTheSameGrouping() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));
        Transaction first = statement.transactions().get(0);

        PageContent page = fixture.pages().get(first.source().page() - 1);
        TextLine line = LineGrouper.group(page.words()).get(first.source().line() - 1);

        assertThat(line.words()).extracting(TextWord::text).contains("3.11", "ABONO", "INTERESES");
    }

    @Test
    void identifiesTheAccountWithoutKeepingItsFullNumber() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.account().last4()).isEqualTo("5678");
        assertThat(statement.account().toString()).doesNotContain("00012345678");
    }

    // ------------------------------------------------------------------ supports

    @Test
    void supportsTheBancolombiaSavingsStatementAndNothingElse() {
        assertThat(parser.supports(fixture)).isTrue();
        assertThat(parser.id()).isEqualTo("bancolombia-savings");

        ExtractedDocument unrelated = new ExtractedDocument(fixture.sha256(), List.of(new PageContent(1, 612, 792,
                List.of(new TextWord("Hello", 10, 10, 20, 8), new TextWord("world", 40, 10, 20, 8)))));
        assertThat(parser.supports(unrelated)).isFalse();
        assertThat(parser.supports(new ExtractedDocument(fixture.sha256(), List.of()))).isFalse();
    }

    @Test
    void doesNotSupportADocumentWithoutTheSavingsAccountHeader() {
        ExtractedDocument withoutProduct = mutate(fixture, word -> word.text().equals("AHORROS")
                && word.x() == 385.6, word -> new TextWord("CORRIENTE", word.x(), word.y(), word.width(), word.height()));

        assertThat(parser.supports(withoutProduct)).isFalse();
    }

    // ------------------------------------------------------------------ reconciliation failures

    @Test
    void failsAtTheRowWhosePrintedBalanceDoesNotFollowThePreviousOne() {
        ExpectedTransaction row = expected.transactions().get(5);
        ExtractedDocument broken = replaceLastWordOfLine(fixture, row.page(), row.line(), "9,999,999.99");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class, e -> {
                    assertThat(e.check()).isEqualTo(Check.RUNNING_BALANCE);
                    assertThat(e.params()).containsEntry("page", String.valueOf(row.page()))
                            .containsEntry("line", String.valueOf(row.line()))
                            .containsEntry("expected", row.balanceAfter())
                            .containsEntry("actual", "9999999.99");
                });
    }

    @Test
    void failsWhenTheClosingBalanceIsNotTheLastRunningBalance() {
        ExpectedRef ref = expected.sources().get("closingBalance");
        ExtractedDocument broken = replaceAmountOfLine(fixture, ref, "1,000.00");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class,
                        e -> assertThat(e.check()).isEqualTo(Check.CLOSING_BALANCE));
    }

    @Test
    void failsWhenTheTotalOfCreditsIsNotTheSumOfTheMovementsThatCameIn() {
        ExpectedRef ref = expected.sources().get("totalCredits");
        ExtractedDocument broken = replaceAmountOfLine(fixture, ref, "1,000.00");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class,
                        e -> assertThat(e.check()).isEqualTo(Check.TOTAL_CREDITS));
    }

    @Test
    void failsWhenTheTotalOfDebitsIsNotTheSumOfTheMovementsThatWentOut() {
        ExpectedRef ref = expected.sources().get("totalDebits");
        ExtractedDocument broken = replaceAmountOfLine(fixture, ref, "1,000.00");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class,
                        e -> assertThat(e.check()).isEqualTo(Check.TOTAL_DEBITS));
    }

    @Test
    void failsWhenTheOpeningBalanceMakesTheFirstRowImpossible() {
        ExpectedRef ref = expected.sources().get("openingBalance");
        ExtractedDocument broken = replaceAmountOfLine(fixture, ref, "1,000.00");

        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementReconciliationException.class, e -> {
                    assertThat(e.check()).isEqualTo(Check.RUNNING_BALANCE);
                    assertThat(e.params()).containsEntry("line", String.valueOf(expected.transactions().get(0).line()));
                });
    }

    // ------------------------------------------------------------------ layout failures (never dropped silently)

    @Test
    void failsOnALineInsideTheTableThatIsNotAMovement() {
        ExtractedDocument broken = addWord(fixture, 2, new TextWord("TEXTO", 79.0, 212.0, 24.0, 8.0));

        assertParseFailure(broken, "statement.parse.unrecognizedLine");
    }

    @Test
    void failsWhenARowHasAValueInTheBranchColumn() {
        ExpectedTransaction row = expected.transactions().get(3);
        double y = yOfLine(fixture, row.page(), row.line());
        ExtractedDocument broken = addWord(fixture, row.page(), new TextWord("123", 280.0, y, 14.4, 8.0));

        assertParseFailure(broken, "statement.parse.unexpectedWordInBranchZone");
    }

    @Test
    void acceptsADescriptionThatRunsOnIntoTheBranchColumn() {
        ExpectedTransaction row = expected.transactions().get(3);
        double y = yOfLine(fixture, row.page(), row.line());
        ExtractedDocument longer = fixture;
        for (double x : new double[] {200.0, 222.0, 244.0, 266.0}) {
            longer = addWord(longer, row.page(), new TextWord("RUNON", x, y, 18.0, 8.0));
        }

        AccountStatement statement = (AccountStatement) single(parser.parse(longer));

        assertThat(statement.transactions()).anySatisfy(transaction ->
                assertThat(transaction.description()).endsWith("RUNON RUNON RUNON RUNON"));
    }

    @Test
    void failsWhenARowHasNoBalance() {
        ExpectedTransaction row = expected.transactions().get(4);
        double y = yOfLine(fixture, row.page(), row.line());
        ExtractedDocument broken = removeWords(fixture, row.page(),
                word -> word.y() == y && word.x() + word.width() > 590.0);

        assertParseFailure(broken, "statement.parse.missingAmount");
    }

    @Test
    void failsWhenTheEndOfStatementMarkerIsMissing() {
        double endMarkerY = fixture.pages().get(1).words().stream()
                .filter(word -> word.text().equals("FIN")).findFirst().orElseThrow().y();
        ExtractedDocument broken = removeWords(fixture, 2, word -> word.y() == endMarkerY);

        assertParseFailure(broken, "statement.parse.endOfStatementMissing");
    }

    @Test
    void failsOnAPartialEndOfStatementMarker() {
        ExtractedDocument broken = removeWords(fixture, 2, word -> word.text().equals("FIN"));

        assertParseFailure(broken, "statement.parse.unrecognizedLine");
    }

    @Test
    void failsWhenContentFollowsTheEndOfStatementMarker() {
        ExtractedDocument broken = addWord(fixture, 2, new TextWord("EXTRA", 79.0, 600.0, 24.0, 8.0));

        assertParseFailure(broken, "statement.parse.contentAfterEnd");
    }

    @Test
    void failsWhenASummaryFigureIsMissing() {
        ExtractedDocument broken = mutate(fixture, word -> word.text().equals("ANTERIOR"),
                word -> new TextWord("PREVIO", word.x(), word.y(), word.width(), word.height()));

        assertParseFailure(broken, "statement.parse.summaryFieldMissing");
    }

    @Test
    void failsWhenARowDateIsOutsideThePeriod() {
        ExtractedDocument broken = mutate(fixture, word -> word.text().equals("10/01"),
                word -> new TextWord("10/05", word.x(), word.y(), word.width(), word.height()));

        assertParseFailure(broken, "statement.parse.invalidDate");
    }

    @Test
    void thePeriodStartsTheDayAfterThePrintedClosingDateWhenNoRowIsDatedOnIt() {
        ExtractedDocument noRowOnThePrintedStart = mutate(fixture, word -> word.text().equals("31/12"),
                word -> new TextWord("2/01", word.x(), word.y(), word.width(), word.height()));

        AccountStatement statement = (AccountStatement) single(parser.parse(noRowOnThePrintedStart));

        assertThat(statement.period().from()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(statement.period().to()).isEqualTo(LocalDate.of(2026, 3, 31));
    }

    @Test
    void thePeriodKeepsThePrintedStartWhenARowIsDatedOnIt() {
        AccountStatement statement = (AccountStatement) single(parser.parse(fixture));

        assertThat(statement.period().from()).isEqualTo(LocalDate.of(2025, 12, 31));
    }

    @Test
    void failsWhenThePeriodIsMissing() {
        ExtractedDocument broken = mutate(fixture, word -> word.text().equals("DESDE:"),
                word -> new TextWord("DE:", word.x(), word.y(), word.width(), word.height()));

        assertParseFailure(broken, "statement.parse.periodNotFound");
    }

    private void assertParseFailure(ExtractedDocument broken, String code) {
        assertThatThrownBy(() -> parser.parse(broken))
                .isInstanceOfSatisfying(StatementParseException.class,
                        e -> assertThat(e.code()).isEqualTo(code));
    }

    // ------------------------------------------------------------------ fixture surgery

    private static ExtractedDocument mutate(ExtractedDocument document, Predicate<TextWord> which,
            Function<TextWord, TextWord> change) {
        List<PageContent> pages = new ArrayList<>();
        for (PageContent page : document.pages()) {
            List<TextWord> words = new ArrayList<>();
            for (TextWord word : page.words()) {
                words.add(which.test(word) ? change.apply(word) : word);
            }
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        return new ExtractedDocument(document.sha256(), pages);
    }

    private static ExtractedDocument removeWords(ExtractedDocument document, int pageNumber, Predicate<TextWord> which) {
        List<PageContent> pages = new ArrayList<>();
        for (PageContent page : document.pages()) {
            List<TextWord> words = new ArrayList<>(page.words());
            if (page.pageNumber() == pageNumber) {
                words.removeIf(which);
            }
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        return new ExtractedDocument(document.sha256(), pages);
    }

    private static ExtractedDocument addWord(ExtractedDocument document, int pageNumber, TextWord extra) {
        List<PageContent> pages = new ArrayList<>();
        for (PageContent page : document.pages()) {
            List<TextWord> words = new ArrayList<>(page.words());
            if (page.pageNumber() == pageNumber) {
                words.add(extra);
            }
            pages.add(new PageContent(page.pageNumber(), page.width(), page.height(), words));
        }
        return new ExtractedDocument(document.sha256(), pages);
    }

    private static double yOfLine(ExtractedDocument document, int page, int line) {
        return LineGrouper.group(document.pages().get(page - 1).words()).get(line - 1).words().get(0).y();
    }

    /** Replaces the right-most word (the running balance) of a line. */
    private static ExtractedDocument replaceLastWordOfLine(ExtractedDocument document, int page, int line,
            String newText) {
        TextLine target = LineGrouper.group(document.pages().get(page - 1).words()).get(line - 1);
        TextWord last = target.words().get(target.words().size() - 1);
        return mutate(document, word -> word.equals(last) && onPage(document, page, word),
                word -> new TextWord(newText, word.x(), word.y(), word.width(), word.height()));
    }

    /** Replaces the first amount-looking word to the right of the label block of a summary line (left block). */
    private static ExtractedDocument replaceAmountOfLine(ExtractedDocument document, ExpectedRef ref, String newText) {
        TextLine target = LineGrouper.group(document.pages().get(ref.page() - 1).words()).get(ref.line() - 1);
        TextWord amount = target.words().stream()
                .filter(word -> word.x() < 325.0 && word.text().matches("-?[\\d,]*\\.\\d+"))
                .findFirst().orElseThrow();
        return mutate(document, word -> word.equals(amount) && onPage(document, ref.page(), word),
                word -> new TextWord(newText, word.x(), word.y(), word.width(), word.height()));
    }

    private static boolean onPage(ExtractedDocument document, int page, TextWord word) {
        return document.pages().get(page - 1).words().contains(word);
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
                .containsExactly("INTEREST_EARNED", "AVERAGE_BALANCE", "TAX");
        assertThat(statement.facts()).allSatisfy(fact -> assertThat(fact.value().source().fileSha256())
                .isEqualTo(statement.fileSha256()));
    }

    private static SourcedMoney printed(AccountStatement statement, FactKind kind) {
        return statement.facts().stream().filter(fact -> fact.kind() == kind).findFirst().orElseThrow().value();
    }
}
