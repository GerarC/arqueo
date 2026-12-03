package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.CLOSING_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.COLUMN_MARGIN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.COSTS_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.CREDITS_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.DEBITS_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.DIGITS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.ID;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.INTEREST_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_ACCOUNT_NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_COMPANY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_MOVEMENTS_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_OPENING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_PERIOD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_SUMMARY_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.OPENING_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.SUMMARY_RIGHT_BLOCK_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.TAX_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.YEAR;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.HeaderValues;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Movements;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.NuAccountSummary;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuAccountMovementsReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuAmounts;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuMonths;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Strategy for the monthly statement of a Nu Colombia savings account (ADR 0012).
 *
 * <p>Layout facts it relies on (found with the extraction diagnostic): a summary box on the first page
 * whose labels are in the right half; a period printed as {@code 01 - 31 OCT 2026} (always one calendar
 * month); a {@code Movimientos} list where every row has a day and a Spanish month abbreviation, a description
 * and a signed amount; undated {@code Impuesto del 4x1000} lines under the movements that pay the tax; no
 * running balance; and a closing {@code Rendimiento total de tu cuenta} line with the monthly yield.
 *
 * <p>The statement has no running balance, so reconciliation relates the summary box to the rows: credits,
 * debits, financial transaction tax, yield and the balance equation must all match before a statement is
 * returned. Anything outside the layout fails loudly instead of being dropped.
 */
public final class NuAccountParser implements StatementParser {

    private final System.Logger log = System.getLogger(NuAccountParser.class.getName());

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        boolean company = false;
        boolean summary = false;
        boolean opening = false;
        boolean movementsTitle = false;
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = DocumentLines.key(line.text());
            company |= key.contains(KEY_COMPANY);
            summary |= key.contains(KEY_SUMMARY_TITLE);
            opening |= key.contains(KEY_OPENING);
            movementsTitle |= key.equals(KEY_MOVEMENTS_TITLE);
        }
        return company && summary && opening && movementsTitle;
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "NuAccountParser", document.pages().size());
        List<Statement> result = List.of(parseStatement(document));
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished, {1} statements", "NuAccountParser", result.size());
        return result;
    }

    private Statement parseStatement(ExtractedDocument document) {
        String sha = document.sha256();
        List<NumberedLine> lines = DocumentLines.of(document);

        HeaderValues header = readHeader(lines);
        StatementPeriod period = header.period();
        Account account = Account.identify(INSTITUTION, AccountKind.SAVINGS, header.accountNumber());

        int summaryPage = summaryPage(lines);
        SourcedMoney opening = requiredFigure(lines, summaryPage, sha, OPENING_LABEL, Sign.NONE);
        SourcedMoney credits = requiredFigure(lines, summaryPage, sha, CREDITS_LABEL, Sign.PLUS);
        SourcedMoney debits = requiredFigure(lines, summaryPage, sha, DEBITS_LABEL, Sign.MINUS);
        SourcedMoney tax = requiredFigure(lines, summaryPage, sha, TAX_LABEL, Sign.MINUS);
        SourcedMoney interest = requiredFigure(lines, summaryPage, sha, INTEREST_LABEL, Sign.PLUS);
        SourcedMoney closing = requiredFigure(lines, summaryPage, sha, CLOSING_LABEL, Sign.NONE);
        Optional<SourcedMoney> costs = figure(lines, summaryPage, sha, COSTS_LABEL, Sign.NONE);
        if (costs.isPresent() && costs.get().money().signum() != 0) {
            throw new StatementParseException("unsupportedWithdrawalCosts", costs.get().source().page(),
                    costs.get().source().line());
        }

        Movements movements = readMovements(lines, period, sha);
        reconcile(new NuAccountSummary(opening, credits, debits, tax, interest, closing, costs), movements);

        return new AccountStatement(sha, account, period, opening, closing, movements.transactions(),
                new AccountStatementSummary(credits, debits, Optional.of(interest), Optional.empty(),
                        Optional.of(tax), costs),
                ReconciliationStatus.RECONCILED);
    }

    private static HeaderValues readHeader(List<NumberedLine> lines) {
        for (int i = 0; i < lines.size(); i++) {
            NumberedLine labels = lines.get(i);
            String key = DocumentLines.key(labels.text());
            if (!key.contains(KEY_ACCOUNT_NUMBER) || !key.contains(KEY_PERIOD)) {
                continue;
            }
            if (i + 1 >= lines.size() || lines.get(i + 1).page() != labels.page()) {
                throw new StatementParseException("headerValuesMissing", labels.page(), labels.number());
            }
            NumberedLine values = lines.get(i + 1);
            double numberX = labelX(labels, "NUMERO");
            double periodX = labelX(labels, KEY_PERIOD);

            List<String> numberWords = new ArrayList<>();
            List<String> periodWords = new ArrayList<>();
            for (TextWord word : values.text().words()) {
                if (word.x() >= periodX - COLUMN_MARGIN) {
                    periodWords.add(word.text());
                } else if (word.x() >= numberX - COLUMN_MARGIN) {
                    numberWords.add(word.text());
                }
            }
            return new HeaderValues(accountNumber(numberWords, values), period(periodWords, values));
        }
        throw new StatementParseException("accountNumberNotFound", 0, 0);
    }

    private static double labelX(NumberedLine line, String key) {
        return line.text().words().stream()
                .filter(word -> TextNormalizer.key(word.text()).equals(key))
                .findFirst()
                .orElseThrow(() -> new StatementParseException("headerValuesMissing", line.page(), line.number()))
                .x();
    }

    private static String accountNumber(List<String> words, NumberedLine line) {
        if (words.size() != 1 || !DIGITS.matcher(words.getFirst()).matches()) {
            throw new StatementParseException("invalidAccountNumber", line.page(), line.number());
        }
        return words.getFirst();
    }

    /** Accepts exactly {@code 01 - 31 OCT 2026}: one whole calendar month. */
    private static StatementPeriod period(List<String> words, NumberedLine line) {
        if (words.size() != 5 || !DAY.matcher(words.get(0)).matches() || !words.get(1).equals("-")
                || !DAY.matcher(words.get(2)).matches() || !YEAR.matcher(words.get(4)).matches()) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
        OptionalInt month = NuMonths.parse(words.get(3));
        if (month.isEmpty()) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
        YearMonth yearMonth = YearMonth.of(Integer.parseInt(words.get(4)), month.getAsInt());
        if (Integer.parseInt(words.get(0)) != 1 || Integer.parseInt(words.get(2)) != yearMonth.lengthOfMonth()) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
        return new StatementPeriod(yearMonth.atDay(1), yearMonth.atEndOfMonth());
    }

    private static int summaryPage(List<NumberedLine> lines) {
        for (NumberedLine line : lines) {
            if (DocumentLines.key(line.text()).contains(KEY_SUMMARY_TITLE)) {
                return line.page();
            }
        }
        throw new StatementParseException("summaryNotFound", 0, 0);
    }

    private static SourcedMoney requiredFigure(List<NumberedLine> lines, int page, String sha, String label,
            Sign expectedSign) {
        return figure(lines, page, sha, label, expectedSign).orElseThrow(() ->
                new StatementParseException("summaryFieldMissing", page, 0, Map.of("field", label)));
    }

    /**
     * Finds {@code label} in the right-hand block of the summary page: the words before the amount are the label
     * and the last word is the amount.
     */
    private static Optional<SourcedMoney> figure(List<NumberedLine> lines, int page, String sha, String label,
            Sign expectedSign) {
        String labelKey = TextNormalizer.key(label);
        for (NumberedLine line : lines) {
            Optional<SourcedMoney> found = line.page() == page
                    ? figureOn(line, sha, label, labelKey, expectedSign) : Optional.empty();
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    /** The figure of the line when it is {@code label} followed by an amount in the right-hand block. */
    private static Optional<SourcedMoney> figureOn(NumberedLine line, String sha, String label, String labelKey,
            Sign expectedSign) {
        List<TextWord> block = line.text().words().stream()
                .filter(word -> word.x() >= SUMMARY_RIGHT_BLOCK_X).toList();
        if (block.size() < 2 || !isLabel(block, labelKey)) {
            return Optional.empty();
        }
        Parsed amount = NuAmounts.parse(block.getLast().text(), line);
        if (!amount.isZero() && amount.sign() != expectedSign) {
            throw new StatementParseException("unexpectedSign", line.page(), line.number(), Map.of("field", label));
        }
        return Optional.of(new SourcedMoney(new Money(amount.magnitude(), COP),
                new SourceRef(sha, line.page(), line.number())));
    }

    /** The words before the last one, normalized, are the label. */
    private static boolean isLabel(List<TextWord> block, String labelKey) {
        return TextNormalizer.key(block.subList(0, block.size() - 1).stream().map(TextWord::text).toList())
                .equals(labelKey);
    }

    private static Movements readMovements(List<NumberedLine> lines, StatementPeriod period, String sha) {
        NuAccountMovementsReader reader = new NuAccountMovementsReader(period, sha);
        for (NumberedLine line : lines) {
            reader.accept(line);
        }
        return reader.finish();
    }

    /** "Expected" is what the rows imply; "actual" is what the document prints. */
    private static void reconcile(NuAccountSummary summary, Movements movements) {
        SourcedMoney credits = summary.credits();
        SourcedMoney debits = summary.debits();
        SourcedMoney tax = summary.tax();
        SourcedMoney interest = summary.interest();
        SourcedMoney closing = summary.closing();
        Money rowCredits = new Money(movements.credits(), COP);
        Money rowDebits = new Money(movements.debits(), COP);
        Money rowTax = new Money(movements.tax(), COP);
        Money rowInterest = movements.yield().map(SourcedMoney::money).orElse(Money.zero(COP));

        if (!rowCredits.equals(credits.money())) {
            throw new StatementReconciliationException(Check.TOTAL_CREDITS, credits.source(), rowCredits,
                    credits.money());
        }
        if (!rowDebits.equals(debits.money())) {
            throw new StatementReconciliationException(Check.TOTAL_DEBITS, debits.source(), rowDebits,
                    debits.money());
        }
        if (!rowTax.equals(tax.money())) {
            throw new StatementReconciliationException(Check.FINANCIAL_TRANSACTION_TAX, tax.source(), rowTax,
                    tax.money());
        }
        if (!rowInterest.equals(interest.money())) {
            throw new StatementReconciliationException(Check.INTEREST, interest.source(), rowInterest,
                    interest.money());
        }
        Money withdrawalCosts = summary.costs().map(SourcedMoney::money).orElse(Money.zero(COP));
        Money equation = summary.opening().money().plus(credits.money()).minus(debits.money()).minus(tax.money())
                .minus(withdrawalCosts).plus(interest.money());
        if (!equation.equals(closing.money())) {
            throw new StatementReconciliationException(Check.BALANCE_EQUATION, closing.source(), equation,
                    closing.money());
        }
    }
}
