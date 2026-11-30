package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.AMOUNT_RIGHT_MIN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.DAY_X_MAX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.DESCRIPTION_X_MIN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_COMPANY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_FOOTER_START;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_INTEREST;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_INTEREST_NOTE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_MOVEMENTS_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_NO_MOVEMENTS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.KEY_TAX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.MONTH_X_MAX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuAccountParserConstants.PAGE_COUNTER;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.PartialDateResolver;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Movements;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.NuAccountParserRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.State;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Reads the movements of a Nu savings statement line by line, in document order: the rows between the
 * {@code Movimientos} title and the yield line, the undated {@code Impuesto del 4x1000} lines under them and the
 * closing yield line. Page footers and counters are skipped. Anything outside that layout fails loudly.
 */
public final class NuAccountMovementsReader {

    private final StatementPeriod period;
    private final String sha;
    private final List<Transaction> transactions = new ArrayList<>();
    private BigDecimal credits = BigDecimal.ZERO;
    private BigDecimal debits = BigDecimal.ZERO;
    private BigDecimal tax = BigDecimal.ZERO;
    private Optional<SourcedMoney> yieldFigure = Optional.empty();
    private State state = State.BEFORE_MOVEMENTS;
    private LocalDate lastRowDate;
    private int currentPage;
    private boolean inFooter;
    private int lastMovementPage;

    public NuAccountMovementsReader(StatementPeriod period, String sha) {
        this.period = period;
        this.sha = sha;
    }

    /** Reads the next line of the document. */
    public void accept(NumberedLine line) {
        if (line.page() != currentPage) {
            currentPage = line.page();
            inFooter = false;
        }
        List<TextWord> words = line.text().words();
        String key = DocumentLines.key(line.text());
        if (inFooter || key.startsWith(KEY_FOOTER_START)) {
            inFooter = true;
        } else if (!key.contains(KEY_COMPANY) && !isPageCounter(words)) {
            switch (state) {
                case BEFORE_MOVEMENTS -> beforeMovements(line, key);
                case ENDED -> afterEnd(line, words);
                case IN_MOVEMENTS -> inMovements(line, words, key);
            }
        }
    }

    /** The movements read, once the whole document has been fed. */
    public Movements finish() {
        if (state == State.BEFORE_MOVEMENTS) {
            throw new StatementParseException("movementsNotFound", 0, 0);
        }
        if (state == State.IN_MOVEMENTS) {
            throw new StatementParseException("endOfMovementsMissing", lastMovementPage, 0);
        }
        return new Movements(transactions, credits, debits, tax, yieldFigure);
    }

    private void beforeMovements(NumberedLine line, String key) {
        if (key.equals(KEY_MOVEMENTS_TITLE)) {
            state = State.IN_MOVEMENTS;
            lastMovementPage = line.page();
        }
    }

    /**
     * After the yield line only boilerplate may follow (the yield note and the customer-service block, which Nu prints
     * on the same page when the statement has two pages, or on a third page). Text that looks like a movement row
     * would be data we never read, so that fails loudly.
     */
    private static void afterEnd(NumberedLine line, List<TextWord> words) {
        if (looksLikeRow(words)) {
            throw new StatementParseException("contentAfterEnd", line.page(), line.number());
        }
    }

    private void inMovements(NumberedLine line, List<TextWord> words, String key) {
        lastMovementPage = line.page();
        if (key.equals(KEY_MOVEMENTS_TITLE) || key.equals(KEY_NO_MOVEMENTS)) {
            return; // the title may repeat on a continuation page; a month without movements prints a notice
        }
        if (key.equals(KEY_INTEREST_NOTE)) {
            state = State.ENDED;
            return;
        }
        SourceRef source = new SourceRef(sha, line.page(), line.number());
        if (startsWithDay(words)) {
            addRow(line, words, source);
        } else {
            addSubLine(line, words, source);
        }
    }

    private void addRow(NumberedLine line, List<TextWord> words, SourceRef source) {
        LocalDate date = resolveDate(words, line);
        NuAccountParserRow row = readRow(words, line);
        Money amount = new Money(row.amount().signed(), COP);
        transactions.add(new Transaction(date, amount, row.description(), TransactionType.UNCLASSIFIED,
                Optional.empty(), Optional.empty(), source));
        if (amount.signum() > 0) {
            credits = credits.add(amount.amount());
        } else {
            debits = debits.add(amount.amount().negate());
        }
        lastRowDate = date;
    }

    /** An undated line under the rows: the 4x1000 tax of the last row, or the closing yield. */
    private void addSubLine(NumberedLine line, List<TextWord> words, SourceRef source) {
        TextWord last = words.getLast();
        String labelKey = TextNormalizer.key(words.subList(0, words.size() - 1).stream().map(TextWord::text).toList());
        boolean amountAtRight = words.size() > 1 && last.right() >= AMOUNT_RIGHT_MIN;
        if (amountAtRight && labelKey.equals(KEY_TAX)) {
            addTax(line, words, source);
        } else if (amountAtRight && labelKey.equals(KEY_INTEREST)) {
            addYield(line, words, source);
        } else {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
    }

    private void addTax(NumberedLine line, List<TextWord> words, SourceRef source) {
        if (lastRowDate == null) {
            throw new StatementParseException("orphanSubLine", line.page(), line.number());
        }
        Parsed amount = NuAmounts.parse(words.getLast().text(), line);
        requireSign(amount, Sign.MINUS, line, true);
        transactions.add(new Transaction(lastRowDate, new Money(amount.signed(), COP), joined(words, words.size() - 1, 0),
                TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), source));
        tax = tax.add(amount.magnitude());
    }

    private void addYield(NumberedLine line, List<TextWord> words, SourceRef source) {
        Parsed amount = NuAmounts.parse(words.getLast().text(), line);
        requireSign(amount, Sign.PLUS, line, false);
        Money money = new Money(amount.signed(), COP);
        transactions.add(new Transaction(period.to(), money, joined(words, words.size() - 1, 0),
                TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), source));
        yieldFigure = Optional.of(new SourcedMoney(money, source));
        state = State.ENDED;
    }

    private static boolean startsWithDay(List<TextWord> words) {
        return words.size() >= 2 && words.getFirst().x() < DAY_X_MAX && DAY.matcher(words.getFirst().text()).matches();
    }

    /** A line that has the shape of a movement row: day and month on the left, an amount on the right. */
    private static boolean looksLikeRow(List<TextWord> words) {
        return startsWithDay(words) && NuMonths.parse(words.get(1).text()).isPresent()
                && words.getLast().right() >= AMOUNT_RIGHT_MIN;
    }

    private LocalDate resolveDate(List<TextWord> words, NumberedLine line) {
        OptionalInt month = NuMonths.parse(words.get(1).text());
        if (month.isEmpty() || words.get(1).x() >= MONTH_X_MAX) {
            throw new StatementParseException("unknownMonth", line.page(), line.number());
        }
        try {
            return PartialDateResolver.resolve(Integer.parseInt(words.getFirst().text()), month.getAsInt(),
                    period.from(), period.to());
        } catch (DomainException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    private static NuAccountParserRow readRow(List<TextWord> words, NumberedLine line) {
        TextWord amountWord = words.getLast();
        if (amountWord.right() < AMOUNT_RIGHT_MIN) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        List<TextWord> description = words.subList(2, words.size() - 1);
        if (description.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        if (description.stream().anyMatch(word -> word.x() < DESCRIPTION_X_MIN)) {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
        Parsed amount = NuAmounts.parse(amountWord.text(), line);
        if (amount.sign() == Sign.NONE) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new NuAccountParserRow(joined(words, words.size() - 1, 2), amount);
    }

    private static String joined(List<TextWord> words, int toExclusive, int from) {
        return String.join(" ", words.subList(from, toExclusive).stream().map(TextWord::text).toList());
    }

    private static boolean isPageCounter(List<TextWord> words) {
        return PAGE_COUNTER.matcher(String.join("", words.stream().map(TextWord::text).toList())).matches();
    }

    /** The sign must be the expected one; an unsigned amount is only accepted when it is zero. */
    private static void requireSign(Parsed amount, Sign expected, NumberedLine line, boolean signMandatory) {
        if (amount.sign() == expected || (amount.isZero() && !signMandatory)) {
            return;
        }
        throw new StatementParseException(amount.sign() == Sign.NONE ? "invalidAmount" : "unexpectedSign",
                line.page(), line.number());
    }
}
