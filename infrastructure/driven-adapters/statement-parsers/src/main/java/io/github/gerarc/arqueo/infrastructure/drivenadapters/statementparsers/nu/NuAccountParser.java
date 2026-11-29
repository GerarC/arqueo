package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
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
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException.Check;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAmounts.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAmounts.Sign;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Pattern;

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

    public static final String ID = "nu-account";

    private static final Institution INSTITUTION = new Institution("nu");
    private static final Currency COP = Currency.getInstance("COP");
    private static final Pattern DAY = Pattern.compile("\\d{1,2}");
    private static final Pattern YEAR = Pattern.compile("\\d{4}");
    private static final Pattern DIGITS = Pattern.compile("\\d+");
    private static final Pattern PAGE_COUNTER = Pattern.compile("\\d+/\\d+");

    // Literals printed in the Nu Colombia savings account statement; matched ignoring accents, case and spaces.
    private static final String COMPANY = "Nu Colombia Compañía de Financiamiento";
    private static final String SUMMARY_TITLE = "Resumen de tus movimientos";
    private static final String OPENING_LABEL = "Tu dinero al inicio del mes";
    private static final String CREDITS_LABEL = "Lo que entró a tu cuenta";
    private static final String DEBITS_LABEL = "Lo que salió de tu cuenta";
    private static final String TAX_LABEL = "Impuesto del 4x1000";
    private static final String COSTS_LABEL = "Costos por retiro";
    private static final String INTEREST_LABEL = "Rendimiento total de tu cuenta";
    private static final String CLOSING_LABEL = "Tu dinero a final del mes";
    private static final String ACCOUNT_NUMBER_LABEL = "Número de Cuenta";
    private static final String PERIOD_LABEL = "Período";
    private static final String MOVEMENTS_TITLE = "Movimientos";
    private static final String INTEREST_NOTE = "Los rendimientos se pagan a diario";
    private static final String FOOTER_START = "Nu Financiera";

    private static final String KEY_COMPANY = TextNormalizer.key(COMPANY);
    private static final String KEY_SUMMARY_TITLE = TextNormalizer.key(SUMMARY_TITLE);
    private static final String KEY_OPENING = TextNormalizer.key(OPENING_LABEL);
    private static final String KEY_TAX = TextNormalizer.key(TAX_LABEL);
    private static final String KEY_INTEREST = TextNormalizer.key(INTEREST_LABEL);
    private static final String KEY_MOVEMENTS_TITLE = TextNormalizer.key(MOVEMENTS_TITLE);
    private static final String KEY_NO_MOVEMENTS =
            TextNormalizer.key("No hiciste movimientos con tu Cuenta Nu este mes");
    private static final String KEY_INTEREST_NOTE = TextNormalizer.key(INTEREST_NOTE);
    private static final String KEY_FOOTER_START = TextNormalizer.key(FOOTER_START);
    private static final String KEY_ACCOUNT_NUMBER = TextNormalizer.key(ACCOUNT_NUMBER_LABEL);
    private static final String KEY_PERIOD = TextNormalizer.key(PERIOD_LABEL);

    /** Words from this x belong to the right-hand block (the summary box) on the first page. */
    private static final double SUMMARY_RIGHT_BLOCK_X = 290.0;
    /** A day is printed to the left of this x, the month abbreviation to the left of {@link #MONTH_X_MAX}. */
    private static final double DAY_X_MAX = 75.0;
    private static final double MONTH_X_MAX = 110.0;
    /** Descriptions start at this x or to its right. */
    private static final double DESCRIPTION_X_MIN = 115.0;
    /** Amounts are right-aligned: their right edge is at least this far to the right. */
    private static final double AMOUNT_RIGHT_MIN = 480.0;
    /** How far to the left of a label a value in its column may start. */
    private static final double COLUMN_MARGIN = 8.0;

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
        return List.of(parseStatement(document));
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
        reconcile(opening, credits, debits, tax, interest, closing, costs, movements);

        return new AccountStatement(sha, account, period, opening, closing, movements.transactions(),
                new AccountStatementSummary(credits, debits, Optional.of(interest), Optional.empty(),
                        Optional.of(tax), costs),
                ReconciliationStatus.RECONCILED);
    }

    // ---------------------------------------------------------------- header: account number and period

    private record HeaderValues(String accountNumber, StatementPeriod period) {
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
        if (words.size() != 1 || !DIGITS.matcher(words.get(0)).matches()) {
            throw new StatementParseException("invalidAccountNumber", line.page(), line.number());
        }
        return words.get(0);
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

    // ---------------------------------------------------------------- summary box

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
            if (line.page() != page) {
                continue;
            }
            List<TextWord> block = line.text().words().stream()
                    .filter(word -> word.x() >= SUMMARY_RIGHT_BLOCK_X).toList();
            if (block.size() < 2) {
                continue;
            }
            TextWord amountWord = block.get(block.size() - 1);
            String text = TextNormalizer.key(block.subList(0, block.size() - 1).stream().map(TextWord::text).toList());
            if (!text.equals(labelKey)) {
                continue;
            }
            Parsed amount = parseAmount(amountWord.text(), line);
            if (!amount.isZero() && amount.sign() != expectedSign) {
                throw new StatementParseException("unexpectedSign", line.page(), line.number(),
                        Map.of("field", label));
            }
            return Optional.of(new SourcedMoney(new Money(amount.magnitude(), COP),
                    new SourceRef(sha, line.page(), line.number())));
        }
        return Optional.empty();
    }

    // ---------------------------------------------------------------- movements

    private record Movements(List<Transaction> transactions, BigDecimal credits, BigDecimal debits,
            BigDecimal tax, Optional<SourcedMoney> yield) {
    }

    private enum State {
        BEFORE_MOVEMENTS, IN_MOVEMENTS, ENDED
    }

    private static Movements readMovements(List<NumberedLine> lines, StatementPeriod period, String sha) {
        List<Transaction> transactions = new ArrayList<>();
        BigDecimal credits = BigDecimal.ZERO;
        BigDecimal debits = BigDecimal.ZERO;
        BigDecimal tax = BigDecimal.ZERO;
        Optional<SourcedMoney> yield = Optional.empty();

        State state = State.BEFORE_MOVEMENTS;
        LocalDate lastRowDate = null;
        int endedOnPage = 0;
        int currentPage = 0;
        boolean inFooter = false;
        int lastMovementPage = 0;

        for (NumberedLine line : lines) {
            if (line.page() != currentPage) {
                currentPage = line.page();
                inFooter = false;
            }
            List<TextWord> words = line.text().words();
            String key = DocumentLines.key(line.text());
            if (inFooter || key.startsWith(KEY_FOOTER_START)) {
                inFooter = true;
                continue;
            }
            if (key.contains(KEY_COMPANY) || isPageCounter(words)) {
                continue;
            }

            if (state == State.BEFORE_MOVEMENTS) {
                if (key.equals(KEY_MOVEMENTS_TITLE)) {
                    state = State.IN_MOVEMENTS;
                    lastMovementPage = line.page();
                }
                continue;
            }
            if (state == State.ENDED) {
                // After the yield line only boilerplate may follow (the yield note and the customer-service block,
                // which Nu prints on the same page when the statement has two pages, or on a third page).
                // Text that looks like a movement row would be data we never read, so that fails loudly.
                if (looksLikeRow(words)) {
                    throw new StatementParseException("contentAfterEnd", line.page(), line.number());
                }
                continue;
            }

            // state == IN_MOVEMENTS
            lastMovementPage = line.page();
            if (key.equals(KEY_MOVEMENTS_TITLE)) {
                continue; // the title may be repeated on a continuation page
            }
            if (key.equals(KEY_NO_MOVEMENTS)) {
                continue; // a month without movements prints this notice, then only the yield line
            }
            if (key.equals(KEY_INTEREST_NOTE)) {
                state = State.ENDED;
                endedOnPage = line.page();
                continue;
            }
            if (startsWithDay(words)) {
                LocalDate date = resolveDate(words, period, line);
                Row row = readRow(words, line);
                Money amount = new Money(row.amount().signed(), COP);
                transactions.add(new Transaction(date, amount, row.description(), TransactionType.UNCLASSIFIED,
                        Optional.empty(), Optional.empty(), new SourceRef(sha, line.page(), line.number())));
                if (amount.signum() > 0) {
                    credits = credits.add(amount.amount());
                } else {
                    debits = debits.add(amount.amount().negate());
                }
                lastRowDate = date;
                continue;
            }

            TextWord last = words.get(words.size() - 1);
            String labelKey = TextNormalizer.key(words.subList(0, words.size() - 1).stream().map(TextWord::text).toList());
            if (words.size() > 1 && last.right() >= AMOUNT_RIGHT_MIN && labelKey.equals(KEY_TAX)) {
                if (lastRowDate == null) {
                    throw new StatementParseException("orphanSubLine", line.page(), line.number());
                }
                Parsed amount = parseAmount(last.text(), line);
                requireSign(amount, Sign.MINUS, line, true);
                Money money = new Money(amount.signed(), COP);
                transactions.add(new Transaction(lastRowDate, money, joined(words, words.size() - 1),
                        TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(),
                        new SourceRef(sha, line.page(), line.number())));
                tax = tax.add(amount.magnitude());
                continue;
            }
            if (words.size() > 1 && last.right() >= AMOUNT_RIGHT_MIN && labelKey.equals(KEY_INTEREST)) {
                Parsed amount = parseAmount(last.text(), line);
                requireSign(amount, Sign.PLUS, line, false);
                Money money = new Money(amount.signed(), COP);
                SourceRef ref = new SourceRef(sha, line.page(), line.number());
                transactions.add(new Transaction(period.to(), money, joined(words, words.size() - 1),
                        TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), ref));
                yield = Optional.of(new SourcedMoney(money, ref));
                state = State.ENDED;
                endedOnPage = line.page();
                continue;
            }
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }

        if (state == State.BEFORE_MOVEMENTS) {
            throw new StatementParseException("movementsNotFound", 0, 0);
        }
        if (state == State.IN_MOVEMENTS) {
            throw new StatementParseException("endOfMovementsMissing", lastMovementPage, 0);
        }
        return new Movements(transactions, credits, debits, tax, yield);
    }

    private record Row(String description, Parsed amount) {
    }

    private static boolean startsWithDay(List<TextWord> words) {
        return words.size() >= 2 && words.get(0).x() < DAY_X_MAX && DAY.matcher(words.get(0).text()).matches();
    }

    /** A line that has the shape of a movement row: day and month on the left, an amount on the right. */
    private static boolean looksLikeRow(List<TextWord> words) {
        return startsWithDay(words) && NuMonths.parse(words.get(1).text()).isPresent()
                && words.get(words.size() - 1).right() >= AMOUNT_RIGHT_MIN;
    }

    private static LocalDate resolveDate(List<TextWord> words, StatementPeriod period, NumberedLine line) {
        OptionalInt month = NuMonths.parse(words.get(1).text());
        if (month.isEmpty() || words.get(1).x() >= MONTH_X_MAX) {
            throw new StatementParseException("unknownMonth", line.page(), line.number());
        }
        try {
            return PartialDateResolver.resolve(Integer.parseInt(words.get(0).text()), month.getAsInt(),
                    period.from(), period.to());
        } catch (DomainException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    private static Row readRow(List<TextWord> words, NumberedLine line) {
        TextWord amountWord = words.get(words.size() - 1);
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
        Parsed amount = parseAmount(amountWord.text(), line);
        if (amount.sign() == Sign.NONE) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new Row(joined(words, words.size() - 1, 2), amount);
    }

    private static String joined(List<TextWord> words, int toExclusive) {
        return joined(words, toExclusive, 0);
    }

    private static String joined(List<TextWord> words, int toExclusive, int from) {
        return String.join(" ", words.subList(from, toExclusive).stream().map(TextWord::text).toList());
    }

    private static boolean isPageCounter(List<TextWord> words) {
        return PAGE_COUNTER.matcher(String.join("", words.stream().map(TextWord::text).toList())).matches();
    }

    // ---------------------------------------------------------------- amounts

    private static Parsed parseAmount(String text, NumberedLine line) {
        try {
            return NuAmounts.parse(text);
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** The sign must be the expected one; an unsigned amount is only accepted when it is zero. */
    private static void requireSign(Parsed amount, Sign expected, NumberedLine line, boolean signMandatory) {
        if (amount.sign() == expected || (amount.isZero() && !signMandatory)) {
            return;
        }
        throw new StatementParseException(amount.sign() == Sign.NONE ? "invalidAmount" : "unexpectedSign",
                line.page(), line.number());
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows imply; "actual" is what the document prints. */
    private static void reconcile(SourcedMoney opening, SourcedMoney credits, SourcedMoney debits,
            SourcedMoney tax, SourcedMoney interest, SourcedMoney closing, Optional<SourcedMoney> costs,
            Movements movements) {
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
        Money withdrawalCosts = costs.map(SourcedMoney::money).orElse(Money.zero(COP));
        Money equation = opening.money().plus(credits.money()).minus(debits.money()).minus(tax.money())
                .minus(withdrawalCosts).plus(interest.money());
        if (!equation.equals(closing.money())) {
            throw new StatementReconciliationException(Check.BALANCE_EQUATION, closing.source(), equation,
                    closing.money());
        }
    }
}
