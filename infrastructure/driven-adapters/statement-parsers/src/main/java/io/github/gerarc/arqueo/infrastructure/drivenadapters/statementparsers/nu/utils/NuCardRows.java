package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COLUMNS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COLUMN_MARGIN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_DESCRIPTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_INSTALLMENTS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_INTEREST;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_MONTH_VALUE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_REMAINING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_TOTAL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COL_VALUE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.DAY_X_MAX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.EMPTY_CELL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.FOOTER_Y;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.HEADER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.INSTALLMENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_CAPITAL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_COMPANY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_FEE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_FEES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_INTEREST;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_MINIMUM_PAYMENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_PAYMENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.KEY_SECOND_HEADER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.PAGE_COUNTER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.RATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.SUB_LINE_MARK;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants.YEAR;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Kind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.NuCardRowsRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Table;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/**
 * Reads the movements table of a Nu Colombia credit card statement (second page). The columns are left-aligned
 * under their headers, a row's year is printed on a following line, a payment is followed by three
 * {@code ↪} sub-lines and the table ends with the minimum payment (ADR 0024). Anything that does not fit the
 * layout fails with a parse exception instead of being skipped.
 */
public final class NuCardRows {

    private NuCardRows() {
    }

    /** True if the line is the table header (the eight column titles in order). */
    public static boolean isHeader(NumberedLine line) {
        return headerColumns(line) != null;
    }

    /**
     * The x of each column title, or null if the line is not the header. A title may be followed by the rest of its
     * first-line words ("Interés del mes", "Total a pagar este mes"), so the titles are matched in order and the
     * words in between are skipped.
     */
    private static double[] headerColumns(NumberedLine line) {
        List<TextWord> words = line.text().words();
        double[] columnX = new double[COLUMNS];
        int next = 0;
        for (TextWord word : words) {
            if (next < COLUMNS && TextNormalizer.key(word.text()).equals(TextNormalizer.key(HEADER[next]))) {
                columnX[next++] = word.x();
            }
        }
        return next == COLUMNS ? columnX : null;
    }

    public static Table read(List<NumberedLine> lines, StatementPeriod period, String sha) {
        int header = -1;
        for (int i = 0; i < lines.size() && header < 0; i++) {
            if (isHeader(lines.get(i))) {
                header = i;
            }
        }
        if (header < 0) {
            throw new StatementParseException("movementsHeaderNotFound", 0, 0);
        }
        double[] columnX = headerColumns(lines.get(header));

        List<NuCardRowsRow> rows = new ArrayList<>();
        Pending current = null;
        boolean expectSecondHeader = true;
        boolean awaitingEndAmount = false;
        int lastPage = lines.get(header).page();

        for (int i = header + 1; i < lines.size(); i++) {
            NumberedLine line = lines.get(i);
            List<TextWord> words = line.text().words();
            if (line.text().y() > FOOTER_Y || isPageCounter(words)
                    || DocumentLines.key(line.text()).contains(KEY_COMPANY)) {
                continue;
            }
            lastPage = line.page();
            String key = DocumentLines.key(line.text());

            if (awaitingEndAmount) {
                return new Table(rows, minimumPayment(words, line, sha));
            }
            if (expectSecondHeader) {
                if (!key.contains(KEY_SECOND_HEADER)) {
                    throw new StatementParseException("movementsHeaderNotFound", line.page(), line.number());
                }
                expectSecondHeader = false;
                continue;
            }
            if (isHeader(line)) {
                expectSecondHeader = true;
                continue;
            }
            if (key.equals(KEY_MINIMUM_PAYMENT)) {
                finish(current, period, rows);
                current = null;
                awaitingEndAmount = true;
                continue;
            }
            if (startsWithDay(words)) {
                finish(current, period, rows);
                current = anchor(line, columnX, sha);
                continue;
            }
            if (startsWithYear(words)) {
                if (current == null) {
                    throw new StatementParseException("orphanSubLine", line.page(), line.number());
                }
                current.addYear(line, columnX);
                continue;
            }
            if (words.get(0).text().equals(SUB_LINE_MARK)) {
                if (current == null || current.kind != Kind.PAYMENT) {
                    throw new StatementParseException("orphanSubLine", line.page(), line.number());
                }
                current.addSubLine(line);
                continue;
            }
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
        throw new StatementParseException("endOfMovementsMissing", lastPage, 0);
    }

    // ---------------------------------------------------------------- end of the table

    private static SourcedMoney minimumPayment(List<TextWord> words, NumberedLine line, String sha) {
        if (words.size() != 1) {
            throw new StatementParseException("endOfMovementsMissing", line.page(), line.number());
        }
        Parsed amount = amount(words, line);
        requireSign(amount, Sign.NONE, line);
        return new SourcedMoney(new Money(amount.signed(), COP), new SourceRef(sha, line.page(), line.number()));
    }

    // ---------------------------------------------------------------- one row

    /** A row being read: the anchor line plus what the following lines add. */
    private static final class Pending {
        private final Kind kind;
        private final NumberedLine anchor;
        private final SourceRef source;
        private final int day;
        private final int month;
        private final String description;
        private final List<TextWord> value;
        private final List<TextWord> installments;
        private final List<TextWord> monthValue;
        private final List<TextWord> interest;
        private final List<TextWord> total;
        private final List<TextWord> remaining;
        private final List<Integer> years = new ArrayList<>();
        private final StringBuilder descriptionTail = new StringBuilder();
        private Money capital;
        private Money interestPaid;
        private Money feesPaid;

        private Pending(Kind kind, NumberedLine anchor, SourceRef source, int day, int month, String description,
                List<List<TextWord>> cells) {
            this.kind = kind;
            this.anchor = anchor;
            this.source = source;
            this.day = day;
            this.month = month;
            this.description = description;
            this.value = cells.get(COL_VALUE);
            this.installments = cells.get(COL_INSTALLMENTS);
            this.monthValue = cells.get(COL_MONTH_VALUE);
            this.interest = cells.get(COL_INTEREST);
            this.total = cells.get(COL_TOTAL);
            this.remaining = cells.get(COL_REMAINING);
        }

        /** The year line: {@code YYYY} at the left and, optionally, the wrapped end of the description. */
        void addYear(NumberedLine line, double[] columnX) {
            List<TextWord> words = line.text().words();
            years.add(Integer.parseInt(words.get(0).text()));
            for (TextWord word : words.subList(1, words.size())) {
                if (word.x() < columnX[COL_DESCRIPTION] - COLUMN_MARGIN
                        || word.x() >= columnX[COL_VALUE] - COLUMN_MARGIN) {
                    throw new StatementParseException("unrecognizedLine", line.page(), line.number());
                }
                descriptionTail.append(' ').append(word.text());
            }
        }

        /** A {@code ↪} line of a payment: a label and its amount right after it. */
        void addSubLine(NumberedLine line) {
            List<TextWord> words = line.text().words();
            if (words.size() < 3) {
                throw new StatementParseException("unrecognizedLine", line.page(), line.number());
            }
            String label = TextNormalizer.key(words.subList(1, words.size() - 1).stream().map(TextWord::text).toList());
            Parsed parsed = amount(words.subList(words.size() - 1, words.size()), line);
            requireSign(parsed, Sign.NONE, line);
            Money money = new Money(parsed.signed(), COP);
            if (label.equals(KEY_CAPITAL) && capital == null) {
                capital = money;
            } else if (label.equals(KEY_INTEREST) && interestPaid == null) {
                interestPaid = money;
            } else if (label.equals(KEY_FEES) && feesPaid == null) {
                feesPaid = money;
            } else {
                throw new StatementParseException("unrecognizedLine", line.page(), line.number());
            }
        }
    }

    private static Pending anchor(NumberedLine line, double[] columnX, String sha) {
        List<TextWord> words = line.text().words();
        OptionalInt month = NuMonths.parse(words.get(1).text());
        if (words.size() < 3 || month.isEmpty() || words.get(1).x() >= columnX[COL_DESCRIPTION] - COLUMN_MARGIN) {
            throw new StatementParseException("unknownMonth", line.page(), line.number());
        }
        List<List<TextWord>> cells = new ArrayList<>();
        for (int i = 0; i < COLUMNS; i++) {
            cells.add(new ArrayList<>());
        }
        for (TextWord word : words.subList(2, words.size())) {
            cells.get(columnOf(word, columnX, line)).add(word);
        }
        List<TextWord> descriptionWords = cells.get(COL_DESCRIPTION);
        if (descriptionWords.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        String description = String.join(" ", descriptionWords.stream().map(TextWord::text).toList());
        String descriptionKey = TextNormalizer.key(description);
        Kind kind = descriptionKey.equals(KEY_PAYMENT) ? Kind.PAYMENT
                : descriptionKey.equals(KEY_FEE) ? Kind.FEE : Kind.PURCHASE;
        return new Pending(kind, line, new SourceRef(sha, line.page(), line.number()),
                Integer.parseInt(words.get(0).text()), month.getAsInt(), description, cells);
    }

    private static int columnOf(TextWord word, double[] columnX, NumberedLine line) {
        for (int i = COLUMNS - 1; i >= COL_DESCRIPTION; i--) {
            if (word.x() >= columnX[i] - COLUMN_MARGIN) {
                return i;
            }
        }
        throw new StatementParseException("unrecognizedLine", line.page(), line.number());
    }

    /** Closes the row being read, if any, and adds it to the rows. */
    private static void finish(Pending pending, StatementPeriod period, List<NuCardRowsRow> rows) {
        if (pending == null) {
            return;
        }
        NumberedLine line = pending.anchor;
        if (pending.years.size() != 1) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        LocalDate date;
        try {
            date = LocalDate.of(pending.years.get(0), pending.month, pending.day);
        } catch (DateTimeException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        if (!period.contains(date)) {
            throw new StatementParseException("dateOutsidePeriod", line.page(), line.number());
        }
        String description = pending.description + pending.descriptionTail;
        // The fee description wraps onto the year line, so a fee is only recognisable once the whole description is read.
        Kind kind = pending.kind == Kind.PURCHASE && TextNormalizer.key(description).equals(KEY_FEE)
                ? Kind.FEE : pending.kind;
        Money zero = Money.zero(COP);
        Money value = moneyCell(pending.value, line, Sign.NONE);
        // The management fee row prints no "remaining" cell at all (it is not an installment): it counts as zero.
        Money remaining = kind == Kind.FEE && pending.remaining.isEmpty()
                ? zero : moneyCell(pending.remaining, line, Sign.NONE);

        if (pending.kind == Kind.PAYMENT) {
            requireEmpty(pending.installments, line);
            requireEmpty(pending.monthValue, line);
            requireEmpty(pending.interest, line);
            Parsed total = amount(pending.total, line);
            requireSign(total, Sign.MINUS, line);
            if (pending.capital == null || pending.interestPaid == null || pending.feesPaid == null) {
                throw new StatementParseException("incompletePayment", line.page(), line.number());
            }
            rows.add(new NuCardRowsRow(Kind.PAYMENT, date, description, value, zero, zero, new Money(total.signed(), COP),
                    remaining, pending.capital, pending.interestPaid, pending.feesPaid, pending.source));
            return;
        }
        checkInstallments(pending.installments, line);
        Money monthValue = moneyCell(pending.monthValue, line, Sign.NONE);
        Money interest = interestCell(pending.interest, line);
        Money total = moneyCell(pending.total, line, Sign.NONE);
        rows.add(new NuCardRowsRow(kind, date, description, value, monthValue, interest, total, remaining, zero, zero,
                zero, pending.source));
    }

    // ---------------------------------------------------------------- cells

    /** The installments cell is empty or {@code -} for a single payment; {@code n/m} is not supported yet. */
    private static void checkInstallments(List<TextWord> cell, NumberedLine line) {
        if (cell.isEmpty() || (cell.size() == 1 && cell.get(0).text().equals(EMPTY_CELL))) {
            return;
        }
        if (cell.size() == 1 && INSTALLMENT.matcher(cell.get(0).text()).matches()) {
            throw new StatementParseException("unsupportedInstallment", line.page(), line.number());
        }
        throw new StatementParseException("unrecognizedLine", line.page(), line.number());
    }

    /** The interest cell is a rate with a dot decimal and an amount, or dashes when there is none. */
    private static Money interestCell(List<TextWord> cell, NumberedLine line) {
        boolean dashes = cell.stream().allMatch(word -> word.text().equals(EMPTY_CELL));
        if (dashes) {
            return Money.zero(COP);
        }
        if (cell.size() != 2 || !RATE.matcher(cell.get(0).text()).matches()) {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
        return moneyCell(cell.subList(1, 2), line, Sign.NONE);
    }

    private static void requireEmpty(List<TextWord> cell, NumberedLine line) {
        if (!cell.stream().allMatch(word -> word.text().equals(EMPTY_CELL))) {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
    }

    private static Money moneyCell(List<TextWord> cell, NumberedLine line, Sign expected) {
        Parsed parsed = amount(cell, line);
        requireSign(parsed, expected, line);
        return new Money(parsed.signed(), COP);
    }

    private static Parsed amount(List<TextWord> cell, NumberedLine line) {
        if (cell.isEmpty()) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (cell.size() != 1) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        try {
            return NuAmounts.parse(cell.get(0).text());
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** The sign must be the expected one; zero is accepted without a sign. */
    private static void requireSign(Parsed amount, Sign expected, NumberedLine line) {
        if (amount.sign() == expected || (amount.isZero() && amount.sign() == Sign.NONE)) {
            return;
        }
        throw new StatementParseException("unexpectedSign", line.page(), line.number());
    }

    // ---------------------------------------------------------------- line shapes

    private static boolean startsWithDay(List<TextWord> words) {
        return words.size() >= 2 && words.get(0).x() < DAY_X_MAX && DAY.matcher(words.get(0).text()).matches();
    }

    private static boolean startsWithYear(List<TextWord> words) {
        return words.get(0).x() < DAY_X_MAX && YEAR.matcher(words.get(0).text()).matches();
    }

    private static boolean isPageCounter(List<TextWord> words) {
        return PAGE_COUNTER.matcher(String.join("", words.stream().map(TextWord::text).toList())).matches();
    }
}
