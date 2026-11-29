package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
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
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException.Check;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAmounts.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAmounts.Sign;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Pattern;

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

    public static final String ID = "nu-card";

    private static final Institution INSTITUTION = new Institution("nu");
    private static final Currency COP = Currency.getInstance("COP");
    private static final Pattern DAY = Pattern.compile("\\d{1,2}");
    private static final Pattern YEAR = Pattern.compile("\\d{4}");
    private static final Pattern LAST4 = Pattern.compile("\\d{4}");

    // Literals printed in the Nu Colombia credit card statement; matched ignoring accents, case and spaces.
    private static final String DUE_DATE_LABEL = "Fecha límite de pago";
    private static final String CUT_DATE_LABEL = "Fecha de corte";
    private static final String PERIOD_LABEL = "Periodo facturado";
    private static final String PHYSICAL_CARD_LABEL = "Tarjeta física";
    private static final String CREDIT_LIMIT_LABEL = "Tu cupo definido";
    private static final String USED_LABEL = "Usado";
    private static final String AVAILABLE_LABEL = "Disponible";
    private static final String TOTAL_DEBT_LABEL = "DEUDA TOTAL HASTA EL";
    private static final String MANAGEMENT_FEE_LABEL = "Cuota de manejo";
    private static final String COMPANY_LABEL = "Nu Financiera";
    private static final String ACCOUNT_SUMMARY_TITLE = "Resumen de tus movimientos";

    private static final String KEY_DUE_DATE = TextNormalizer.key(DUE_DATE_LABEL);
    private static final String KEY_CUT_DATE = TextNormalizer.key(CUT_DATE_LABEL);
    private static final String KEY_PERIOD = TextNormalizer.key(PERIOD_LABEL);
    private static final String KEY_PHYSICAL_CARD = TextNormalizer.key(PHYSICAL_CARD_LABEL);
    private static final String KEY_VIRTUAL_CARD = TextNormalizer.key("Tarjeta virtual");
    private static final String KEY_CREDIT_LIMIT =TextNormalizer.key(CREDIT_LIMIT_LABEL);
    private static final String KEY_USED = TextNormalizer.key(USED_LABEL);
    private static final String KEY_AVAILABLE = TextNormalizer.key(AVAILABLE_LABEL);
    private static final String KEY_TOTAL_DEBT = TextNormalizer.key(TOTAL_DEBT_LABEL);
    private static final String KEY_MANAGEMENT_FEE = TextNormalizer.key(MANAGEMENT_FEE_LABEL);
    private static final String KEY_COMPANY = TextNormalizer.key(COMPANY_LABEL);
    private static final String KEY_ACCOUNT_SUMMARY_TITLE = TextNormalizer.key(ACCOUNT_SUMMARY_TITLE);
    private static final String KEY_FIRST_SUMMARY_LABEL = TextNormalizer.key("Deuda a pagar este mes");

    /** Words from this x belong to the right-hand block (the summary box) on the first page. */
    private static final double SUMMARY_RIGHT_BLOCK_X = 290.0;
    /** How far to the left of a label a value in its column may start. */
    private static final double COLUMN_MARGIN = 8.0;
    private static final String PLUS = "+";
    private static final String MINUS = "-";

    /** A summary label of the right block with the figure it feeds and the sign it must print. */
    private record SummaryLine(CardFigure figure, Sign sign) {
    }

    // The whitelist of the right block; the labels are the ones the statement prints.
    private static final Map<String, SummaryLine> SUMMARY_LINES = Map.ofEntries(
            Map.entry(TextNormalizer.key("Deuda a pagar este mes"), new SummaryLine(CardFigure.NEW_CHARGES, Sign.NONE)),
            Map.entry(TextNormalizer.key("Intereses"), new SummaryLine(CardFigure.INTEREST, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Comisiones de avances"),
                    new SummaryLine(CardFigure.CASH_ADVANCE_FEES, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Comisiones por servicio"),
                    new SummaryLine(CardFigure.SERVICE_FEES, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Cargos por conversión"),
                    new SummaryLine(CardFigure.CURRENCY_CONVERSION_CHARGES, Sign.PLUS)),
            Map.entry(KEY_MANAGEMENT_FEE, new SummaryLine(CardFigure.MANAGEMENT_FEE, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Abonos"), new SummaryLine(CardFigure.PAYMENTS, Sign.MINUS)),
            Map.entry(TextNormalizer.key("Devoluciones y ajustes a favor"),
                    new SummaryLine(CardFigure.REFUNDS_AND_ADJUSTMENTS, Sign.MINUS)),
            Map.entry(TextNormalizer.key("PAGO MÍNIMO"), new SummaryLine(CardFigure.MINIMUM_PAYMENT, Sign.NONE)),
            Map.entry(TextNormalizer.key("Deuda restante"), new SummaryLine(CardFigure.REMAINING_DEBT, Sign.PLUS)));

    /** The figures every statement must print in the right block. */
    private static final List<CardFigure> REQUIRED_FIGURES = List.of(CardFigure.NEW_CHARGES, CardFigure.INTEREST,
            CardFigure.CASH_ADVANCE_FEES, CardFigure.SERVICE_FEES, CardFigure.CURRENCY_CONVERSION_CHARGES,
            CardFigure.MANAGEMENT_FEE, CardFigure.PAYMENTS, CardFigure.REFUNDS_AND_ADJUSTMENTS,
            CardFigure.MINIMUM_PAYMENT, CardFigure.REMAINING_DEBT, CardFigure.TOTAL_DEBT);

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
        return List.of(parseStatement(document));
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

        NuCardRows.Table table = NuCardRows.read(lines, period, sha);
        reconcile(figures, table);

        SourcedMoney totalDebt = figures.get(CardFigure.TOTAL_DEBT);
        SourcedMoney closing = new SourcedMoney(totalDebt.money().negate(), totalDebt.source());
        return new CardStatement(sha, account, period, closing, transactions(table, period), figures,
                ReconciliationStatus.RECONCILED);
    }

    // ---------------------------------------------------------------- header: dates and card

    private record Header(StatementPeriod period, int page) {
    }

    private static Header readHeader(List<NumberedLine> lines) {
        for (int i = 0; i < lines.size(); i++) {
            NumberedLine labels = lines.get(i);
            String key = DocumentLines.key(labels.text());
            if (!key.contains(KEY_DUE_DATE) || !key.contains(KEY_CUT_DATE) || !key.contains(KEY_PERIOD)) {
                continue;
            }
            if (i + 1 >= lines.size() || lines.get(i + 1).page() != labels.page()) {
                throw new StatementParseException("headerValuesMissing", labels.page(), labels.number());
            }
            NumberedLine values = lines.get(i + 1);
            List<TextWord> fechas = labels.text().words().stream()
                    .filter(word -> TextNormalizer.key(word.text()).equals("FECHA")).toList();
            TextWord periodWord = labels.text().words().stream()
                    .filter(word -> TextNormalizer.key(word.text()).equals("PERIODO")).findFirst()
                    .orElseThrow(() -> new StatementParseException("headerValuesMissing", labels.page(),
                            labels.number()));
            if (fechas.size() != 2) {
                throw new StatementParseException("headerValuesMissing", labels.page(), labels.number());
            }
            double dueX = fechas.get(0).x();
            double cutX = fechas.get(1).x();
            double periodX = periodWord.x();

            List<TextWord> dueWords = new ArrayList<>();
            List<TextWord> cutWords = new ArrayList<>();
            List<TextWord> periodWords = new ArrayList<>();
            for (TextWord word : values.text().words()) {
                if (word.x() >= periodX - COLUMN_MARGIN) {
                    periodWords.add(word);
                } else if (word.x() >= cutX - COLUMN_MARGIN) {
                    cutWords.add(word);
                } else if (word.x() >= dueX - COLUMN_MARGIN) {
                    dueWords.add(word);
                }
            }
            LocalDate due = fullDate(dueWords, values);
            LocalDate cut = fullDate(cutWords, values);
            StatementPeriod period = period(periodWords, values);
            if (!period.to().isBefore(cut) || cut.isAfter(due)) {
                throw new StatementParseException("invalidPeriod", values.page(), values.number());
            }
            return new Header(period, labels.page());
        }
        throw new StatementParseException("periodNotFound", 0, 0);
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
        } catch (DateTimeException e) {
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
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
    }

    /** The last four digits of the physical card, printed after four bullets. Other card text is never read. */
    private static String readPhysicalCard(List<NumberedLine> lines, int page) {
        for (int n = 0; n < lines.size(); n++) {
            NumberedLine line = lines.get(n);
            if (line.page() != page) {
                continue;
            }
            // The labels sit on one line ("Tarjeta física" ... "Tarjeta virtual") and the digits under each label on the
            // next line, among unrelated words (the address), so the digits are picked by the x range of the label.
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
                continue;
            }
            if (n + 1 >= lines.size() || lines.get(n + 1).page() != page) {
                throw new StatementParseException("cardNumberNotFound", line.page(), line.number());
            }
            NumberedLine digitsLine = lines.get(n + 1);
            double lower = from - COLUMN_MARGIN;
            double upper = to - COLUMN_MARGIN;
            List<String> digits = digitsLine.text().words().stream()
                    .filter(word -> word.x() >= lower && word.x() < upper)
                    .map(TextWord::text).filter(text -> LAST4.matcher(text).matches()).toList();
            if (digits.size() != 1) {
                throw new StatementParseException("cardNumberNotFound", digitsLine.page(), digitsLine.number());
            }
            return digits.get(0);
        }
        throw new StatementParseException("cardNumberNotFound", 0, 0);
    }

    // ---------------------------------------------------------------- summary box

    private static Map<CardFigure, SourcedMoney> readSummary(List<NumberedLine> lines, int page,
            StatementPeriod period, String sha) {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        boolean inBox = false;
        boolean ended = false;
        for (NumberedLine line : lines) {
            if (line.page() != page || line.text().y() > NuCardRows.FOOTER_Y || ended) {
                continue;
            }
            List<TextWord> right = line.text().words().stream().filter(word -> word.x() >= SUMMARY_RIGHT_BLOCK_X)
                    .toList();
            if (right.isEmpty()) {
                continue;
            }
            if (!inBox) {
                if (right.size() >= 2 && labelKey(right, hasSign(right)).equals(KEY_FIRST_SUMMARY_LABEL)) {
                    inBox = true;
                } else {
                    continue;
                }
            }
            if (right.size() < 2 || !NuAmounts.matches(right.get(right.size() - 1).text())) {
                throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
            }
            boolean signed = hasSign(right);
            Sign sign = !signed ? Sign.NONE : right.get(right.size() - 2).text().equals(PLUS) ? Sign.PLUS : Sign.MINUS;
            String label = labelKey(right, signed);
            Parsed amount = NuAmounts.parse(right.get(right.size() - 1).text());
            if (amount.sign() != Sign.NONE) {
                throw new StatementParseException("invalidAmount", line.page(), line.number());
            }
            SourceRef ref = new SourceRef(sha, line.page(), line.number());

            CardFigure figure;
            Sign expected;
            if (label.startsWith(KEY_TOTAL_DEBT)) {
                checkTotalDebtDate(right, signed, period, line);
                figure = CardFigure.TOTAL_DEBT;
                expected = Sign.NONE;
                ended = true;
            } else {
                SummaryLine known = SUMMARY_LINES.get(label);
                if (known == null) {
                    throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
                }
                figure = known.figure();
                expected = known.sign();
            }
            if (figures.containsKey(figure)) {
                throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
            }
            if (sign != expected && !(amount.isZero() && sign == Sign.NONE)) {
                throw new StatementParseException("unexpectedSign", line.page(), line.number());
            }
            Money money = new Money(sign == Sign.MINUS ? amount.magnitude().negate() : amount.magnitude(), COP);
            figures.put(figure, new SourcedMoney(money, ref));
        }
        if (!inBox) {
            throw new StatementParseException("summaryNotFound", page, 0);
        }
        for (CardFigure required : REQUIRED_FIGURES) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page, 0, Map.of("field", required.name()));
            }
        }
        return figures;
    }

    /** The sign is a word of its own right before the amount. */
    private static boolean hasSign(List<TextWord> right) {
        if (right.size() < 3) {
            return false;
        }
        String before = right.get(right.size() - 2).text();
        return before.equals(PLUS) || before.equals(MINUS);
    }

    private static String labelKey(List<TextWord> right, boolean signed) {
        int end = right.size() - (signed ? 2 : 1);
        return TextNormalizer.key(right.subList(0, end).stream().map(TextWord::text).toList());
    }

    /** The total debt line names the cut date as a day and a full month name: it must be the end of the period. */
    private static void checkTotalDebtDate(List<TextWord> right, boolean signed, StatementPeriod period,
            NumberedLine line) {
        int end = right.size() - (signed ? 2 : 1);
        if (end < 2) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        String day = right.get(end - 2).text();
        OptionalInt month = NuMonths.parseFullName(right.get(end - 1).text());
        if (month.isEmpty() || !DAY.matcher(day).matches()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        if (Integer.parseInt(day) != period.to().getDayOfMonth() || month.getAsInt() != period.to().getMonthValue()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    /** Left block: the defined limit, and the used and available amounts on the line under their labels. */
    private static void readCreditLine(List<NumberedLine> lines, int page, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        for (int i = 0; i < lines.size(); i++) {
            NumberedLine line = lines.get(i);
            if (line.page() != page || line.text().y() > NuCardRows.FOOTER_Y) {
                continue;
            }
            List<TextWord> left = line.text().words().stream().filter(word -> word.x() < SUMMARY_RIGHT_BLOCK_X).toList();
            String key = TextNormalizer.key(left.stream().map(TextWord::text).toList());
            if (key.startsWith(KEY_CREDIT_LIMIT) && left.size() > 1) {
                figures.put(CardFigure.CREDIT_LIMIT, leftAmount(left.get(left.size() - 1), line, sha));
            } else if (key.contains(KEY_USED) && key.contains(KEY_AVAILABLE) && i + 1 < lines.size()) {
                double usedX = left.stream().filter(word -> TextNormalizer.key(word.text()).equals(KEY_USED))
                        .findFirst().map(TextWord::x).orElseThrow();
                double availableX = left.stream().filter(word -> TextNormalizer.key(word.text()).equals(KEY_AVAILABLE))
                        .findFirst().map(TextWord::x).orElseThrow();
                NumberedLine values = lines.get(i + 1);
                List<TextWord> used = new ArrayList<>();
                List<TextWord> available = new ArrayList<>();
                for (TextWord word : values.text().words()) {
                    if (word.x() >= SUMMARY_RIGHT_BLOCK_X || !NuAmounts.matches(word.text())) {
                        continue;
                    }
                    // The values are not aligned to the left edge of their label (the second one ends under its label),
                    // so each value belongs to the label whose half of the space between the labels it falls in.
                    if (word.x() >= (usedX + availableX) / 2) {
                        available.add(word);
                    } else if (word.x() >= usedX - COLUMN_MARGIN) {
                        used.add(word);
                    }
                }
                if (used.size() != 1 || available.size() != 1) {
                    throw new StatementParseException("summaryFieldMissing", values.page(), values.number(),
                            Map.of("field", CardFigure.USED_CREDIT.name()));
                }
                figures.put(CardFigure.USED_CREDIT, leftAmount(used.get(0), values, sha));
                figures.put(CardFigure.AVAILABLE_CREDIT, leftAmount(available.get(0), values, sha));
            }
        }
        for (CardFigure required : List.of(CardFigure.CREDIT_LIMIT, CardFigure.USED_CREDIT,
                CardFigure.AVAILABLE_CREDIT)) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page, 0, Map.of("field", required.name()));
            }
        }
    }

    private static SourcedMoney leftAmount(TextWord word, NumberedLine line, String sha) {
        Parsed amount;
        try {
            amount = NuAmounts.parse(word.text());
        } catch (IllegalArgumentException e) {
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

    private static List<Transaction> transactions(NuCardRows.Table table, StatementPeriod period) {
        List<Transaction> transactions = new ArrayList<>();
        for (NuCardRows.Row row : table.rows()) {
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

    private static Transaction transaction(NuCardRows.Row row, Money amount, TransactionType type, LocalDate date) {
        return new Transaction(date, amount, row.description(), type, Optional.empty(), Optional.empty(), row.source());
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows imply; "actual" is what the document prints. */
    private static void reconcile(Map<CardFigure, SourcedMoney> figures, NuCardRows.Table table) {
        Money zero = Money.zero(COP);
        Money total = zero;
        Money remaining = zero;
        Money purchases = zero;
        Money interest = zero;
        Money fees = zero;
        Money capital = zero;
        for (NuCardRows.Row row : table.rows()) {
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
