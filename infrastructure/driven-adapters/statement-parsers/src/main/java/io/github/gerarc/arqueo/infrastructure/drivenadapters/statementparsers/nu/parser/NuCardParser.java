package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.COLUMN_MARGIN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.FIELD_KEY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.ID;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_ACCOUNT_SUMMARY_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_AVAILABLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_COMPANY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_CREDIT_LIMIT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_CUT_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_DUE_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_MANAGEMENT_FEE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_PERIOD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_PHYSICAL_CARD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_TOTAL_DEBT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_USED;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_VIRTUAL_CARD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.LAST4;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.SUMMARY_RIGHT_BLOCK_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.YEAR;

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
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Header;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.NuCardRowsRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Table;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuAmounts;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuCardRows;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuCardSummaryReader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuMonths;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Strategy for the monthly statement of a Nu Colombia credit card (ADR 0012, ADR 0024).
 *
 * <p>Layout facts it relies on (found with the extraction diagnostic): the first page has a line of dates (due
 * date, cut date, billed period) under their labels, a line with the physical and virtual card (last four digits
 * only), a summary box whose right block lists signed figures and whose left block shows the credit line; the
 * second page has the movements table (see {@link NuCardRows}) that ends with the minimum payment.
 *
 * <p>The statement is seen from the user's side: purchases, fees and interest are negative, payments positive and
 * the closing balance is minus the total debt. Reconciliation relates every row to its own columns, the table to
 * the summary box and the summary box to itself; anything outside the layout fails loudly.
 */
public final class NuCardParser implements StatementParser {

    private final System.Logger log = System.getLogger(NuCardParser.class.getName());

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        boolean period = false;
        boolean totalDebt = false;
        boolean managementFee = false;
        boolean tableHeader = false;
        boolean company = false;
        boolean accountSummary = false;
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = DocumentLines.key(line.text());
            period |= key.contains(KEY_PERIOD);
            totalDebt |= key.contains(KEY_TOTAL_DEBT);
            managementFee |= key.contains(KEY_MANAGEMENT_FEE);
            tableHeader |= NuCardRows.isHeader(line);
            company |= key.contains(KEY_COMPANY);
            accountSummary |= key.contains(KEY_ACCOUNT_SUMMARY_TITLE);
        }
        return period && totalDebt && managementFee && tableHeader && company && !accountSummary;
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "NuCardParser", document.pages().size());
        List<Statement> result = List.of(parseStatement(document));
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished, {1} statements", "NuCardParser", result.size());
        return result;
    }

    private Statement parseStatement(ExtractedDocument document) {
        String sha = document.sha256();
        List<NumberedLine> lines = DocumentLines.of(document);

        Header header = readHeader(lines);
        StatementPeriod period = header.period();
        Account account = Account.identifyByLast4(INSTITUTION, AccountKind.CREDIT_CARD, readPhysicalCard(lines, header.page()));

        Map<CardFigure, SourcedMoney> figures = readSummary(lines, header.page(), period, sha);
        readCreditLine(lines, header.page(), sha, figures);
        rejectUnsupported(figures);

        Table table = NuCardRows.read(lines, period, sha);
        reconcile(figures, table);

        SourcedMoney totalDebt = figures.get(CardFigure.TOTAL_DEBT);
        SourcedMoney closing = new SourcedMoney(totalDebt.money().negate(), totalDebt.source());
        return new CardStatement(sha, account, period, closing, transactions(table, period), figures,
                ReconciliationStatus.RECONCILED);
    }

    private static Header readHeader(List<NumberedLine> lines) {
        for (int i = 0; i < lines.size(); i++) {
            if (isHeaderLabels(DocumentLines.key(lines.get(i).text()))) {
                return headerBelow(lines, i);
            }
        }
        throw new StatementParseException("periodNotFound", 0, 0);
    }

    private static boolean isHeaderLabels(String key) {
        return key.contains(KEY_DUE_DATE) && key.contains(KEY_CUT_DATE) && key.contains(KEY_PERIOD);
    }

    /** The dates under the labels of line {@code at}: due date, cut date and billed period, told apart by x. */
    private static Header headerBelow(List<NumberedLine> lines, int at) {
        NumberedLine labels = lines.get(at);
        if (at + 1 >= lines.size() || lines.get(at + 1).page() != labels.page()) {
            throw new StatementParseException("headerValuesMissing", labels.page(), labels.number());
        }
        NumberedLine values = lines.get(at + 1);
        List<TextWord> fechas = labelWords(labels.text().words(), "FECHA");
        List<TextWord> periodLabel = labelWords(labels.text().words(), "PERIODO");
        if (periodLabel.isEmpty() || fechas.size() != 2) {
            throw new StatementParseException("headerValuesMissing", labels.page(), labels.number());
        }
        double dueFrom = fechas.get(0).x() - COLUMN_MARGIN;
        double cutFrom = fechas.get(1).x() - COLUMN_MARGIN;
        double periodFrom = periodLabel.getFirst().x() - COLUMN_MARGIN;

        LocalDate due = fullDate(wordsBetween(values, dueFrom, Math.min(cutFrom, periodFrom)), values);
        LocalDate cut = fullDate(wordsBetween(values, cutFrom, periodFrom), values);
        StatementPeriod period = period(wordsBetween(values, periodFrom, Double.POSITIVE_INFINITY), values);
        if (!period.to().isBefore(cut) || cut.isAfter(due)) {
            throw new StatementParseException("invalidPeriod", values.page(), values.number());
        }
        return new Header(period, labels.page());
    }

    private static List<TextWord> labelWords(List<TextWord> words, String key) {
        return words.stream().filter(word -> TextNormalizer.key(word.text()).equals(key)).toList();
    }

    /** The words of the line whose left edge is in {@code [from, to)}. */
    private static List<TextWord> wordsBetween(NumberedLine line, double from, double to) {
        return line.text().words().stream().filter(word -> word.x() >= from && word.x() < to).toList();
    }

    /** {@code DD MMM YYYY}. */
    private static LocalDate fullDate(List<TextWord> words, NumberedLine line) {
        if (words.size() != 3) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        return date(words.get(0).text(), words.get(1).text(), Integer.parseInt(yearText(words.get(2), line)), line);
    }

    private static String yearText(TextWord word, NumberedLine line) {
        if (!YEAR.matcher(word.text()).matches()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        return word.text();
    }

    private static LocalDate date(String day, String monthText, int year, NumberedLine line) {
        OptionalInt month = NuMonths.parse(monthText);
        if (month.isEmpty()) {
            throw new StatementParseException("unknownMonth", line.page(), line.number());
        }
        if (!DAY.matcher(day).matches()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        try {
            return LocalDate.of(year, month.getAsInt(), Integer.parseInt(day));
        } catch (DateTimeException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    /** {@code DD MMM YYYY - DD MMM}: the end year is not printed, it is the start year or the next one. */
    private static StatementPeriod period(List<TextWord> words, NumberedLine line) {
        if (words.size() != 6 || !words.get(3).text().equals("-")) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
        LocalDate from = date(words.get(0).text(), words.get(1).text(), Integer.parseInt(yearText(words.get(2), line)),
                line);
        OptionalInt endMonth = NuMonths.parse(words.get(5).text());
        if (endMonth.isEmpty()) {
            throw new StatementParseException("unknownMonth", line.page(), line.number());
        }
        int endYear = endMonth.getAsInt() < from.getMonthValue() ? from.getYear() + 1 : from.getYear();
        LocalDate to = date(words.get(4).text(), words.get(5).text(), endYear, line);
        try {
            return new StatementPeriod(from, to);
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
    }

    /** The last four digits of the physical card, printed after four bullets. Other card text is never read. */
    private static String readPhysicalCard(List<NumberedLine> lines, int page) {
        for (int n = 0; n < lines.size(); n++) {
            if (lines.get(n).page() == page) {
                Optional<String> card = cardBelowLabels(lines, n, page);
                if (card.isPresent()) {
                    return card.get();
                }
            }
        }
        throw new StatementParseException("cardNumberNotFound", 0, 0);
    }

    /**
     * The labels sit on one line ("Tarjeta fisica" ... "Tarjeta virtual") and the digits under each label on the next
     * line, among unrelated words (the address), so the digits are picked by the x range of the label.
     */
    private static Optional<String> cardBelowLabels(List<NumberedLine> lines, int n, int page) {
        NumberedLine line = lines.get(n);
        List<TextWord> words = line.text().words();
        double from = Double.NaN;
        double to = Double.POSITIVE_INFINITY;
        for (int i = 0; i + 1 < words.size(); i++) {
            String pair = TextNormalizer.key(words.get(i).text() + " " + words.get(i + 1).text());
            if (pair.equals(KEY_PHYSICAL_CARD) && Double.isNaN(from)) {
                from = words.get(i).x();
            } else if (!Double.isNaN(from) && pair.equals(KEY_VIRTUAL_CARD)) {
                to = words.get(i).x();
            }
        }
        if (Double.isNaN(from)) {
            return Optional.empty();
        }
        if (n + 1 >= lines.size() || lines.get(n + 1).page() != page) {
            throw new StatementParseException("cardNumberNotFound", line.page(), line.number());
        }
        NumberedLine digitsLine = lines.get(n + 1);
        List<String> digits = wordsBetween(digitsLine, from - COLUMN_MARGIN, to - COLUMN_MARGIN).stream()
                .map(TextWord::text).filter(text -> LAST4.matcher(text).matches()).toList();
        if (digits.size() != 1) {
            throw new StatementParseException("cardNumberNotFound", digitsLine.page(), digitsLine.number());
        }
        return Optional.of(digits.getFirst());
    }

    // ---------------------------------------------------------------- summary box

    private static Map<CardFigure, SourcedMoney> readSummary(List<NumberedLine> lines, int page,
            StatementPeriod period, String sha) {
        NuCardSummaryReader reader = new NuCardSummaryReader(page, period, sha);
        for (NumberedLine line : lines) {
            reader.accept(line);
        }
        return reader.finish();
    }

    /** Left block: the defined limit, and the used and available amounts on the line under their labels. */
    private static void readCreditLine(List<NumberedLine> lines, int page, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        for (int i = 0; i < lines.size(); i++) {
            NumberedLine line = lines.get(i);
            if (line.page() == page && line.text().y() <= NuCardRowsConstants.FOOTER_Y) {
                readCreditLineAt(lines, i, sha, figures);
            }
        }
        for (CardFigure required : List.of(CardFigure.CREDIT_LIMIT, CardFigure.USED_CREDIT,
                CardFigure.AVAILABLE_CREDIT)) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page, 0, Map.of(FIELD_KEY, required.name()));
            }
        }
    }

    private static void readCreditLineAt(List<NumberedLine> lines, int at, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        NumberedLine line = lines.get(at);
        List<TextWord> left = line.text().words().stream().filter(word -> word.x() < SUMMARY_RIGHT_BLOCK_X).toList();
        String key = TextNormalizer.key(left.stream().map(TextWord::text).toList());
        if (key.startsWith(KEY_CREDIT_LIMIT) && left.size() > 1) {
            figures.put(CardFigure.CREDIT_LIMIT, leftAmount(left.getLast(), line, sha));
        } else if (key.contains(KEY_USED) && key.contains(KEY_AVAILABLE) && at + 1 < lines.size()) {
            readUsedAndAvailable(lines.get(at + 1), left, sha, figures);
        }
    }

    /** The used and available amounts sit on the line under their labels. */
    private static void readUsedAndAvailable(NumberedLine values, List<TextWord> labels, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        double usedX = labelWords(labels, KEY_USED).getFirst().x();
        double availableX = labelWords(labels, KEY_AVAILABLE).getFirst().x();
        List<TextWord> used = new ArrayList<>();
        List<TextWord> available = new ArrayList<>();
        for (TextWord word : values.text().words()) {
            if (word.x() < SUMMARY_RIGHT_BLOCK_X && NuAmounts.matches(word.text())) {
                // The values are not aligned to the left edge of their label (the second one ends under its label),
                // so each value belongs to the label whose half of the space between the labels it falls in.
                if (word.x() >= (usedX + availableX) / 2) {
                    available.add(word);
                } else if (word.x() >= usedX - COLUMN_MARGIN) {
                    used.add(word);
                }
            }
        }
        if (used.size() != 1 || available.size() != 1) {
            throw new StatementParseException("summaryFieldMissing", values.page(), values.number(),
                    Map.of(FIELD_KEY, CardFigure.USED_CREDIT.name()));
        }
        figures.put(CardFigure.USED_CREDIT, leftAmount(used.getFirst(), values, sha));
        figures.put(CardFigure.AVAILABLE_CREDIT, leftAmount(available.getFirst(), values, sha));
    }

    private static SourcedMoney leftAmount(TextWord word, NumberedLine line, String sha) {
        Parsed amount;
        try {
            amount = NuAmounts.parse(word.text());
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        if (amount.sign() != Sign.NONE) {
            throw new StatementParseException("unexpectedSign", line.page(), line.number());
        }
        return new SourcedMoney(new Money(amount.magnitude(), COP), new SourceRef(sha, line.page(), line.number()));
    }

    /** Charges and refunds never seen in a real statement fail loudly until a sample shows how they look. */
    private static void rejectUnsupported(Map<CardFigure, SourcedMoney> figures) {
        for (CardFigure figure : List.of(CardFigure.CASH_ADVANCE_FEES, CardFigure.SERVICE_FEES,
                CardFigure.CURRENCY_CONVERSION_CHARGES)) {
            reject(figures.get(figure), "unsupportedCharge");
        }
        reject(figures.get(CardFigure.REFUNDS_AND_ADJUSTMENTS), "unsupportedRefund");
    }

    private static void reject(SourcedMoney figure, String reason) {
        if (figure.money().signum() != 0) {
            throw new StatementParseException(reason, figure.source().page(), figure.source().line());
        }
    }

    // ---------------------------------------------------------------- transactions

    private static List<Transaction> transactions(Table table, StatementPeriod period) {
        List<Transaction> transactions = new ArrayList<>();
        for (NuCardRowsRow row : table.rows()) {
            switch (row.kind()) {
                case PURCHASE -> transactions.add(transaction(row, row.valor().negate(), TransactionType.UNCLASSIFIED,
                        row.date()));
                case FEE -> transactions.add(transaction(row, row.valor().negate(), TransactionType.COMMISSION,
                        row.date()));
                case PAYMENT -> transactions.add(transaction(row, row.valor(), TransactionType.CARD_PAYMENT,
                        row.date()));
            }
            if (row.interest().signum() > 0) {
                transactions.add(transaction(row, row.interest().negate(), TransactionType.CARD_INTEREST,
                        period.to()));
            }
        }
        return transactions;
    }

    private static Transaction transaction(NuCardRowsRow row, Money amount, TransactionType type, LocalDate date) {
        return new Transaction(date, amount, row.description(), type, Optional.empty(), Optional.empty(), row.source());
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows imply; "actual" is what the document prints. */
    private static void reconcile(Map<CardFigure, SourcedMoney> figures, Table table) {
        Money zero = Money.zero(COP);
        Money total = zero;
        Money remaining = zero;
        Money purchases = zero;
        Money interest = zero;
        Money fees = zero;
        Money capital = zero;
        for (NuCardRowsRow row : table.rows()) {
            total = total.plus(row.total());
            remaining = remaining.plus(row.remaining());
            interest = interest.plus(row.interest());
            switch (row.kind()) {
                case PURCHASE -> {
                    expect(Check.ROW_TOTAL, row.source(), row.valorMes().plus(row.interest()), row.total());
                    expect(Check.INSTALLMENTS, row.source(), row.valorMes().plus(row.remaining()), row.valor());
                    purchases = purchases.plus(row.valorMes());
                }
                case FEE -> {
                    expect(Check.ROW_TOTAL, row.source(), row.valorMes().plus(row.interest()), row.total());
                    expect(Check.INSTALLMENTS, row.source(), row.valorMes().plus(row.remaining()), row.valor());
                    fees = fees.plus(row.valorMes());
                }
                case PAYMENT -> {
                    expect(Check.PAYMENT_SPLIT, row.source(),
                            row.capital().plus(row.interestPaid()).plus(row.feesPaid()), row.valor());
                    expect(Check.PAYMENT_SPLIT, row.source(), row.capital().negate(), row.total());
                    capital = capital.plus(row.capital());
                }
            }
        }

        expect(Check.TOTAL_DEBITS, figures.get(CardFigure.NEW_CHARGES).source(), purchases,
                figures.get(CardFigure.NEW_CHARGES).money());
        expect(Check.INTEREST, figures.get(CardFigure.INTEREST).source(), interest,
                figures.get(CardFigure.INTEREST).money());
        expect(Check.FEES, figures.get(CardFigure.MANAGEMENT_FEE).source(), fees,
                figures.get(CardFigure.MANAGEMENT_FEE).money());
        expect(Check.TOTAL_CREDITS, figures.get(CardFigure.PAYMENTS).source(), capital,
                figures.get(CardFigure.PAYMENTS).money().negate());
        expect(Check.MINIMUM_PAYMENT, table.minimumPayment().source(), total, table.minimumPayment().money());
        SourcedMoney minimum = figures.get(CardFigure.MINIMUM_PAYMENT);
        expect(Check.MINIMUM_PAYMENT, minimum.source(), total, minimum.money());
        SourcedMoney remainingDebt = figures.get(CardFigure.REMAINING_DEBT);
        expect(Check.REMAINING_DEBT, remainingDebt.source(), remaining, remainingDebt.money());

        Money equation = zero;
        for (CardFigure figure : List.of(CardFigure.NEW_CHARGES, CardFigure.INTEREST, CardFigure.CASH_ADVANCE_FEES,
                CardFigure.SERVICE_FEES, CardFigure.CURRENCY_CONVERSION_CHARGES, CardFigure.MANAGEMENT_FEE,
                CardFigure.PAYMENTS, CardFigure.REFUNDS_AND_ADJUSTMENTS)) {
            equation = equation.plus(figures.get(figure).money());
        }
        expect(Check.BALANCE_EQUATION, minimum.source(), equation, minimum.money());

        SourcedMoney totalDebt = figures.get(CardFigure.TOTAL_DEBT);
        expect(Check.TOTAL_DEBT, totalDebt.source(), minimum.money().plus(remainingDebt.money()), totalDebt.money());

        SourcedMoney limit = figures.get(CardFigure.CREDIT_LIMIT);
        expect(Check.CREDIT_LINE, limit.source(),
                figures.get(CardFigure.USED_CREDIT).money().plus(figures.get(CardFigure.AVAILABLE_CREDIT).money()),
                limit.money());
    }

    private static void expect(Check check, SourceRef where, Money expected, Money actual) {
        if (!expected.equals(actual)) {
            throw new StatementReconciliationException(check, where, expected, actual);
        }
    }
}
