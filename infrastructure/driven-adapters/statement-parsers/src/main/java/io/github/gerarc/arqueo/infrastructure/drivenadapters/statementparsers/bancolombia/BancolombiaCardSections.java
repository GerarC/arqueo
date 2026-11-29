package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.BancolombiaCardAmounts.Cell;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Splits a Bancolombia credit card document into one section per currency and reads the summary page of each.
 *
 * <p>A section is a summary page followed by one or more movements pages; the currency is named on every page. The
 * positions below were measured on real statements and vary a little between files, so labels are found by text
 * and the blocks of a page only by a generous x boundary (ADR 0025).
 */
final class BancolombiaCardSections {

    /** The lines of one page, in order. */
    record Page(int number, List<NumberedLine> lines) {
    }

    /** A summary page with the movements pages that follow it. */
    record Section(Currency currency, Page summary, List<Page> details) {
    }

    /** The card digits every page carries and the sections of the document, in document order. */
    record Layout(String last4, List<Section> sections) {
    }

    /**
     * What the summary page prints, as figures with their source line.
     *
     * @param period  the billed period
     * @param figures the printed figures; the credit limit and availability (always in pesos, shared by the card)
     *                are only present on the pesos page
     */
    record Summary(StatementPeriod period, Map<CardFigure, SourcedMoney> figures) {
    }

    static final Currency COP = Currency.getInstance("COP");
    static final Currency USD = Currency.getInstance("USD");

    // Literals printed in the Bancolombia credit card statement; matched ignoring accents, case and spaces.
    private static final String SUMMARY_TITLE = "Resumen saldo total";
    private static final String DETAILS_TITLE = "Detalles del movimiento";
    private static final String STATEMENT_IN_LABEL = "ESTADO DE CUENTA EN";
    private static final String CURRENCY_LABEL = "Moneda";
    private static final String CARD_LABEL = "Tarjeta";
    private static final String PESOS = "PESOS";
    private static final String DOLLARS = "DOLARES";
    private static final String DEBT_LABEL = "Deuda a la fecha de corte";
    private static final String CREDIT_LIMIT_LABEL = "Cupo total";
    private static final String AVAILABLE_LABEL = "Disponible";
    private static final String BILLED_PERIOD_LABEL = "Periodo facturado";
    private static final String TOTAL_PAYMENT_LABEL = "Pago Total";
    private static final String DUE_DATE_LABEL = "Pagar antes de";
    private static final String MINIMUM_PAYMENT_LABEL = "Pago mínimo";
    private static final String PERIOD_SEPARATOR = "-";

    static final String KEY_DETAILS_TITLE = TextNormalizer.key(DETAILS_TITLE);
    private static final String KEY_SUMMARY_TITLE = TextNormalizer.key(SUMMARY_TITLE);
    private static final String KEY_STATEMENT_IN = TextNormalizer.key(STATEMENT_IN_LABEL);
    private static final String KEY_CURRENCY = TextNormalizer.key(CURRENCY_LABEL);
    private static final String KEY_CARD = TextNormalizer.key(CARD_LABEL);
    private static final String KEY_DEBT = TextNormalizer.key(DEBT_LABEL);
    private static final String KEY_CREDIT_LIMIT = TextNormalizer.key(CREDIT_LIMIT_LABEL);
    private static final String KEY_AVAILABLE = TextNormalizer.key(AVAILABLE_LABEL);
    private static final String KEY_BILLED_PERIOD = TextNormalizer.key(BILLED_PERIOD_LABEL);
    private static final String KEY_TOTAL_PAYMENT = TextNormalizer.key(TOTAL_PAYMENT_LABEL);
    private static final String KEY_DUE_DATE = TextNormalizer.key(DUE_DATE_LABEL);
    private static final String KEY_MINIMUM_PAYMENT = TextNormalizer.key(MINIMUM_PAYMENT_LABEL);

    /** The summary box lines ({@code Resumen saldo total}) and the figure each one feeds. */
    private static final Map<String, CardFigure> SUMMARY_LINES = Map.ofEntries(
            Map.entry(TextNormalizer.key("Saldo anterior"), CardFigure.PREVIOUS_BALANCE),
            Map.entry(TextNormalizer.key("Compras del mes"), CardFigure.NEW_CHARGES),
            Map.entry(TextNormalizer.key("Intereses de mora"), CardFigure.LATE_INTEREST),
            Map.entry(TextNormalizer.key("Intereses corrientes"), CardFigure.CURRENT_INTEREST),
            Map.entry(TextNormalizer.key("Avances"), CardFigure.ADVANCES),
            Map.entry(TextNormalizer.key("Otros cargos"), CardFigure.OTHER_CHARGES),
            Map.entry(TextNormalizer.key("Pagos / abonos"), CardFigure.PAYMENTS),
            Map.entry(TextNormalizer.key("Saldo a favor"), CardFigure.CREDIT_BALANCE));

    /** Figures printed with a sign that has no meaning for them: a negative one fails loudly. */
    private static final List<CardFigure> NEVER_NEGATIVE = List.of(CardFigure.NEW_CHARGES, CardFigure.LATE_INTEREST,
            CardFigure.CURRENT_INTEREST, CardFigure.ADVANCES, CardFigure.OTHER_CHARGES, CardFigure.CREDIT_BALANCE,
            CardFigure.PRINTED_DEBT, CardFigure.TOTAL_PAYMENT, CardFigure.MINIMUM_PAYMENT);

    /** Figures every summary page must print. */
    private static final List<CardFigure> REQUIRED = List.of(CardFigure.PREVIOUS_BALANCE, CardFigure.NEW_CHARGES,
            CardFigure.LATE_INTEREST, CardFigure.CURRENT_INTEREST, CardFigure.ADVANCES, CardFigure.OTHER_CHARGES,
            CardFigure.PAYMENTS, CardFigure.CREDIT_BALANCE, CardFigure.PRINTED_DEBT, CardFigure.TOTAL_PAYMENT,
            CardFigure.MINIMUM_PAYMENT);

    /** The card digits are printed at the top right: x and y of the header, with a margin. */
    private static final double HEADER_MIN_X = 400.0;
    private static final double HEADER_MAX_Y = 100.0;
    /**
     * Words left of this x belong to the "Cupo de tu tarjeta" block, words from it on to the payment information block
     * (its labels start near 287, the period line near 260 when it prints both years, and the credit block ends well
     * before 250).
     */
    private static final double PAYMENT_BLOCK_X = 250.0;
    /**
     * The summary box ("Resumen saldo total") lies between these x: its subtotals sit at about 44 (left of the box) and
     * the "Detalle del pago mínimo" block at 320 and beyond (right of it); both are ignored.
     */
    private static final double SUMMARY_BOX_MIN_X = 98.0;
    private static final double SUMMARY_BOX_MAX_X = 315.0;

    private static final Pattern CARD_DIGITS = Pattern.compile("\\*+(\\d{4})");
    private static final Pattern DAY = Pattern.compile("\\d{1,2}");
    private static final Pattern YEAR = Pattern.compile("\\d{4}");
    private static final int PERIOD_WORDS = 6;
    private static final int PERIOD_WORDS_WITH_START_YEAR = 7;

    private BancolombiaCardSections() {
    }

    // ---------------------------------------------------------------- detection

    /** The last four digits printed in the page header ({@code Tarjeta: ************NNNN}), if the line has them. */
    static Optional<String> cardDigits(NumberedLine line) {
        List<TextWord> words = line.text().words();
        if (line.text().y() > HEADER_MAX_Y) {
            return Optional.empty();
        }
        for (int i = 0; i + 1 < words.size(); i++) {
            if (words.get(i).x() >= HEADER_MIN_X && TextNormalizer.key(words.get(i).text()).equals(KEY_CARD)) {
                Matcher matcher = CARD_DIGITS.matcher(words.get(i + 1).text());
                if (matcher.matches()) {
                    return Optional.of(matcher.group(1));
                }
            }
        }
        return Optional.empty();
    }

    static boolean isSummaryTitle(String lineKey) {
        return lineKey.contains(KEY_SUMMARY_TITLE);
    }

    static boolean isDetailsTitle(String lineKey) {
        return lineKey.contains(KEY_DETAILS_TITLE);
    }

    static boolean hasCurrencyLabel(String lineKey) {
        return lineKey.contains(KEY_CURRENCY);
    }

    // ---------------------------------------------------------------- sections

    private static final class Builder {
        private final Currency currency;
        private final Page summary;
        private final List<Page> details = new ArrayList<>();

        private Builder(Currency currency, Page summary) {
            this.currency = currency;
            this.summary = summary;
        }
    }

    /**
     * Groups the pages into sections. Pages that are neither a summary nor a movements page are ignored (what they
     * could hide is caught by reconciliation); every page that is one must carry the same card digits.
     */
    static Layout split(List<NumberedLine> lines) {
        List<Page> pages = new ArrayList<>();
        for (NumberedLine line : lines) {
            if (pages.isEmpty() || pages.get(pages.size() - 1).number() != line.page()) {
                pages.add(new Page(line.page(), new ArrayList<>()));
            }
            pages.get(pages.size() - 1).lines().add(line);
        }

        String last4 = null;
        List<Builder> builders = new ArrayList<>();
        for (Page page : pages) {
            Optional<Currency> summaryCurrency = currencyOf(page, KEY_CURRENCY);
            Optional<Currency> detailCurrency = currencyOf(page, KEY_STATEMENT_IN);
            boolean summary = page.lines().stream().anyMatch(l -> isSummaryTitle(DocumentLines.key(l.text())));
            boolean detail = detailCurrency.isPresent();
            if (!summary && !detail) {
                continue;
            }
            if (summary && detail) {
                throw new StatementParseException("sectionMismatch", page.number(), 0);
            }
            String digits = page.lines().stream().map(BancolombiaCardSections::cardDigits).flatMap(Optional::stream)
                    .findFirst().orElseThrow(() -> new StatementParseException("cardNumberNotFound", page.number(), 0));
            if (last4 != null && !last4.equals(digits)) {
                throw new StatementParseException("cardMismatch", page.number(), 0);
            }
            last4 = digits;

            if (summary) {
                Currency currency = summaryCurrency
                        .orElseThrow(() -> new StatementParseException("unknownCurrency", page.number(), 0));
                if (builders.stream().anyMatch(b -> b.currency.equals(currency))) {
                    throw new StatementParseException("duplicateSection", page.number(), 0);
                }
                builders.add(new Builder(currency, page));
            } else {
                if (builders.isEmpty() || !builders.get(builders.size() - 1).currency.equals(detailCurrency.get())) {
                    throw new StatementParseException("sectionMismatch", page.number(), 0);
                }
                builders.get(builders.size() - 1).details.add(page);
            }
        }
        if (builders.isEmpty()) {
            throw new StatementParseException("summaryNotFound", 0, 0);
        }
        return new Layout(last4, builders.stream().map(b -> new Section(b.currency, b.summary, b.details)).toList());
    }

    /** The currency a page names after a label: "Moneda: X" on a summary page, "ESTADO DE CUENTA EN: X" on a movements page. */
    private static Optional<Currency> currencyOf(Page page, String labelKey) {
        for (NumberedLine line : page.lines()) {
            String key = DocumentLines.key(line.text());
            if (key.contains(labelKey + PESOS)) {
                return Optional.of(COP);
            }
            if (key.contains(labelKey + DOLLARS)) {
                return Optional.of(USD);
            }
        }
        return Optional.empty();
    }

    // ---------------------------------------------------------------- summary page

    /** Reads every figure of a summary page; {@code currency} is the currency of the section. */
    static Summary readSummary(Page page, Currency currency, String sha) {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        readCreditBlock(page, currency, sha, figures);
        StatementPeriod period = readPaymentBlock(page, currency, sha, figures);
        readSummaryBox(page, currency, sha, figures);

        for (CardFigure required : REQUIRED) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page.number(), 0,
                        Map.of("field", required.name()));
            }
        }
        if (currency.equals(COP)) {
            for (CardFigure required : List.of(CardFigure.CREDIT_LIMIT, CardFigure.AVAILABLE_CREDIT)) {
                if (!figures.containsKey(required)) {
                    throw new StatementParseException("summaryFieldMissing", page.number(), 0,
                            Map.of("field", required.name()));
                }
            }
        }
        for (CardFigure figure : NEVER_NEGATIVE) {
            SourcedMoney value = figures.get(figure);
            if (value.money().signum() < 0) {
                throw new StatementParseException("unexpectedSign", value.source().page(), value.source().line());
            }
        }
        return new Summary(period, figures);
    }

    /** How many lines below its label the value of a summary label may be found. */
    private static final int VALUES_LINE_REACH = 3;

    /**
     * The line under a label that carries the amount of the same block. The two blocks of the page share heights, so the
     * line right under a label may hold only words of the other block: the first of the next few lines with an amount in
     * the label's own block is the one.
     */
    private static NumberedLine valuesLine(List<NumberedLine> lines, int labelIndex, boolean leftBlock) {
        int last = Math.min(lines.size() - 1, labelIndex + VALUES_LINE_REACH);
        for (int j = labelIndex + 1; j <= last; j++) {
            List<TextWord> block = leftBlock ? leftOf(lines.get(j)) : rightOf(lines.get(j));
            if (block.stream().anyMatch(word -> BancolombiaCardAmounts.startsCell(word.text()))) {
                return lines.get(j);
            }
        }
        NumberedLine label = lines.get(labelIndex);
        throw new StatementParseException("missingAmount", label.page(), label.number());
    }

    /** Left block: the debt at the cut date (value under its label), the credit limit and availability. */
    private static void readCreditBlock(Page page, Currency currency, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        List<NumberedLine> lines = page.lines();
        for (int i = 0; i < lines.size(); i++) {
            NumberedLine line = lines.get(i);
            String key = keyOf(leftOf(line));
            if (key.contains(KEY_DEBT) && !figures.containsKey(CardFigure.PRINTED_DEBT)) {
                NumberedLine values = valuesLine(lines, i, true);
                Cell cell = BancolombiaCardAmounts.single(leftOf(values), values);
                figures.put(CardFigure.PRINTED_DEBT, figure(cell, currency, values, sha));
            } else if (key.startsWith(KEY_CREDIT_LIMIT) && !figures.containsKey(CardFigure.CREDIT_LIMIT)) {
                // The credit line is shared by the card and always printed in pesos, also on the dollars page.
                figures.put(CardFigure.CREDIT_LIMIT,
                        figure(BancolombiaCardAmounts.single(leftOf(line), line), COP, line, sha));
            } else if (key.startsWith(KEY_AVAILABLE) && !figures.containsKey(CardFigure.AVAILABLE_CREDIT)) {
                figures.put(CardFigure.AVAILABLE_CREDIT,
                        figure(BancolombiaCardAmounts.single(leftOf(line), line), COP, line, sha));
            }
        }
    }

    /**
     * Right block: a line of labels ("Periodo facturado", "Pago Total") and under it the period and the total payment;
     * a second line of labels ("Pagar antes de", "Pago mínimo") and under it the due date and the minimum payment.
     */
    private static StatementPeriod readPaymentBlock(Page page, Currency currency, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        List<NumberedLine> lines = page.lines();
        StatementPeriod period = null;
        for (int i = 0; i < lines.size(); i++) {
            NumberedLine line = lines.get(i);
            String key = keyOf(rightOf(line));
            boolean totals = period == null && key.contains(KEY_BILLED_PERIOD) && key.contains(KEY_TOTAL_PAYMENT);
            boolean minimum = !figures.containsKey(CardFigure.MINIMUM_PAYMENT) && key.contains(KEY_DUE_DATE)
                    && key.contains(KEY_MINIMUM_PAYMENT);
            if (!totals && !minimum) {
                continue;
            }
            NumberedLine values = valuesLine(lines, i, false);
            List<TextWord> right = rightOf(values);
            Cell cell = BancolombiaCardAmounts.single(right, values);
            if (totals) {
                period = period(right, values);
                figures.put(CardFigure.TOTAL_PAYMENT, figure(cell, currency, values, sha));
            } else {
                figures.put(CardFigure.MINIMUM_PAYMENT, figure(cell, currency, values, sha));
            }
        }
        if (period == null) {
            throw new StatementParseException("periodNotFound", page.number(), 0);
        }
        return period;
    }

    /** {@code DD mon - DD mon. YYYY}: the start year is not printed, it is the end year or the one before. */
    private static StatementPeriod period(List<TextWord> right, NumberedLine line) {
        List<TextWord> words = new ArrayList<>();
        for (TextWord word : right) {
            if (BancolombiaCardAmounts.startsCell(word.text())) {
                break;
            }
            words.add(word);
        }
        // Newer statements print the start year too: "DD mon. YYYY - DD mon. YYYY".
        boolean startYearPrinted = words.size() == PERIOD_WORDS_WITH_START_YEAR;
        int offset = startYearPrinted ? 1 : 0;
        if ((words.size() != PERIOD_WORDS && !startYearPrinted)
                || !words.get(2 + offset).text().equals(PERIOD_SEPARATOR)
                || !DAY.matcher(words.get(0).text()).matches() || !DAY.matcher(words.get(3 + offset).text()).matches()
                || !YEAR.matcher(words.get(5 + offset).text()).matches()
                || (startYearPrinted && !YEAR.matcher(words.get(2).text()).matches())) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
        OptionalInt fromMonth = BancolombiaCardAmounts.month(words.get(1).text());
        OptionalInt toMonth = BancolombiaCardAmounts.month(words.get(4 + offset).text());
        if (fromMonth.isEmpty() || toMonth.isEmpty()) {
            throw new StatementParseException("unknownMonth", line.page(), line.number());
        }
        int toYear = Integer.parseInt(words.get(5 + offset).text());
        int fromYear = startYearPrinted ? Integer.parseInt(words.get(2).text())
                : fromMonth.getAsInt() > toMonth.getAsInt() ? toYear - 1 : toYear;
        try {
            // The printed start is the previous cut date, which the previous statement already covers: the billing cycle
            // starts the day after, so consecutive statements are adjacent and never overlap on the cut day.
            return new StatementPeriod(
                    LocalDate.of(fromYear, fromMonth.getAsInt(), Integer.parseInt(words.get(0).text())).plusDays(1),
                    LocalDate.of(toYear, toMonth.getAsInt(), Integer.parseInt(words.get(3 + offset).text())));
        } catch (DateTimeException | IllegalArgumentException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    /** "Resumen saldo total": a label and its amount per line, in the box between the subtotals and the right block. */
    private static void readSummaryBox(Page page, Currency currency, String sha,
            Map<CardFigure, SourcedMoney> figures) {
        boolean inBox = false;
        for (NumberedLine line : page.lines()) {
            if (!inBox) {
                inBox = isSummaryTitle(DocumentLines.key(line.text()));
                continue;
            }
            List<TextWord> box = line.text().words().stream()
                    .filter(w -> w.x() >= SUMMARY_BOX_MIN_X && w.x() < SUMMARY_BOX_MAX_X).toList();
            List<TextWord> label = new ArrayList<>();
            for (TextWord word : box) {
                if (BancolombiaCardAmounts.startsCell(word.text())) {
                    break;
                }
                label.add(word);
            }
            if (label.size() == box.size()) {
                continue; // no amount on this line
            }
            CardFigure figure = SUMMARY_LINES.get(keyOf(label));
            if (figure == null) {
                continue; // a line of the box this parser does not need
            }
            if (figures.containsKey(figure)) {
                throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
            }
            figures.put(figure, figure(BancolombiaCardAmounts.single(box, line), currency, line, sha));
        }
        if (!inBox) {
            throw new StatementParseException("summaryNotFound", page.number(), 0);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static SourcedMoney figure(Cell cell, Currency currency, NumberedLine line, String sha) {
        try {
            return new SourcedMoney(new Money(cell.value(), currency), new SourceRef(sha, line.page(), line.number()));
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    private static List<TextWord> leftOf(NumberedLine line) {
        return line.text().words().stream().filter(w -> w.x() < PAYMENT_BLOCK_X).toList();
    }

    private static List<TextWord> rightOf(NumberedLine line) {
        return line.text().words().stream().filter(w -> w.x() >= PAYMENT_BLOCK_X).toList();
    }

    private static String keyOf(List<TextWord> words) {
        return TextNormalizer.key(words.stream().map(TextWord::text).toList());
    }
}
