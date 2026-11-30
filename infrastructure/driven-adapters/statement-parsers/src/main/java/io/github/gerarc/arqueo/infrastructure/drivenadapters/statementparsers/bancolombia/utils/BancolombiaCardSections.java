package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.CARD_DIGITS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.DOLLARS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.HEADER_MAX_Y;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.HEADER_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_AVAILABLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_BILLED_PERIOD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_CARD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_CREDIT_LIMIT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_CURRENCY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_DEBT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_DETAILS_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_DUE_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_MINIMUM_PAYMENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_STATEMENT_IN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_SUMMARY_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_TOTAL_PAYMENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.NEVER_NEGATIVE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.PAYMENT_BLOCK_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.PERIOD_SEPARATOR;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.PERIOD_WORDS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.PERIOD_WORDS_WITH_START_YEAR;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.PESOS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.REQUIRED;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.SUMMARY_BOX_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.SUMMARY_BOX_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.SUMMARY_LINES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.USD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.VALUES_LINE_REACH;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.YEAR;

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
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardSectionsSummary;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Cell;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Layout;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Page;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Section;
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

/**
 * Splits a Bancolombia credit card document into one section per currency and reads the summary page of each.
 *
 * <p>A section is a summary page followed by one or more movements pages; the currency is named on every page. The
 * positions below were measured on real statements and vary a little between files, so labels are found by text
 * and the blocks of a page only by a generous x boundary (ADR 0025).
 */
public final class BancolombiaCardSections {

    private BancolombiaCardSections() {
    }

    // ---------------------------------------------------------------- detection

    /**
     * The last four digits printed in the page header ({@code Tarjeta: ************NNNN}), if the line has them.
     */
    public static Optional<String> cardDigits(NumberedLine line) {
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

    public static boolean isSummaryTitle(String lineKey) {
        return lineKey.contains(KEY_SUMMARY_TITLE);
    }

    public static boolean isDetailsTitle(String lineKey) {
        return lineKey.contains(KEY_DETAILS_TITLE);
    }

    public static boolean hasCurrencyLabel(String lineKey) {
        return lineKey.contains(KEY_CURRENCY);
    }

    /**
     * Groups the pages into sections. Pages that are neither a summary nor a movements page are ignored (what they
     * could hide is caught by reconciliation); every page that is one must carry the same card digits.
     */
    public static Layout split(List<NumberedLine> lines) {
        Assembler assembler = new Assembler();
        for (Page page : groupByPage(lines)) {
            assembler.accept(page);
        }
        return assembler.finish();
    }

    private static List<Page> groupByPage(List<NumberedLine> lines) {
        List<Page> pages = new ArrayList<>();
        for (NumberedLine line : lines) {
            if (pages.isEmpty() || pages.getLast().number() != line.page()) {
                pages.add(new Page(line.page(), new ArrayList<>()));
            }
            pages.getLast().lines().add(line);
        }
        return pages;
    }

    /**
     * Collects the summary and movements pages in order, checking card, currency and order as it goes.
     */
    private static final class Assembler {
        private String last4;
        private final List<Builder> builders = new ArrayList<>();

        void accept(Page page) {
            Optional<Currency> detailCurrency = currencyOf(page, KEY_STATEMENT_IN);
            boolean summary = page.lines().stream().anyMatch(l -> isSummaryTitle(DocumentLines.key(l.text())));
            boolean detail = detailCurrency.isPresent();
            if (summary && detail) {
                throw new StatementParseException("sectionMismatch", page.number(), 0);
            }
            if (!summary && !detail) {
                return;
            }
            checkCard(page);
            if (summary) {
                addSummary(page);
            } else {
                addDetail(page, detailCurrency.get());
            }
        }

        private void checkCard(Page page) {
            String digits = page.lines().stream().map(BancolombiaCardSections::cardDigits).flatMap(Optional::stream)
                    .findFirst().orElseThrow(() -> new StatementParseException("cardNumberNotFound", page.number(), 0));
            if (last4 != null && !last4.equals(digits)) {
                throw new StatementParseException("cardMismatch", page.number(), 0);
            }
            last4 = digits;
        }

        private void addSummary(Page page) {
            Currency currency = currencyOf(page, KEY_CURRENCY)
                    .orElseThrow(() -> new StatementParseException("unknownCurrency", page.number(), 0));
            if (builders.stream().anyMatch(b -> b.currency.equals(currency))) {
                throw new StatementParseException("duplicateSection", page.number(), 0);
            }
            builders.add(new Builder(currency, page));
        }

        private void addDetail(Page page, Currency currency) {
            if (builders.isEmpty() || !builders.getLast().currency.equals(currency)) {
                throw new StatementParseException("sectionMismatch", page.number(), 0);
            }
            builders.getLast().details.add(page);
        }

        Layout finish() {
            if (builders.isEmpty()) {
                throw new StatementParseException("summaryNotFound", 0, 0);
            }
            return new Layout(last4,
                    builders.stream().map(b -> new Section(b.currency, b.summary, b.details)).toList());
        }

        /**
         * The currency a page names after a label: "Moneda: X" on a summary page, "ESTADO DE CUENTA EN: X" on a movements page.
         */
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
    }

    // ---------------------------------------------------------------- summary page

    /**
     * Reads every figure of a summary page; {@code currency} is the currency of the section.
     */
    public static BancolombiaCardSectionsSummary readSummary(Page page, Currency currency, String sha) {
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
        return new BancolombiaCardSectionsSummary(period, figures);
    }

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

    /**
     * Left block: the debt at the cut date (value under its label), the credit limit and availability.
     */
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

    /**
     * {@code DD mon - DD mon. YYYY}: the start year is not printed, it is the end year or the one before.
     */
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
                    LocalDate.of(fromYear, fromMonth.getAsInt(), Integer.parseInt(words.getFirst().text())).plusDays(1),
                    LocalDate.of(toYear, toMonth.getAsInt(), Integer.parseInt(words.get(3 + offset).text())));
        } catch (DateTimeException | IllegalArgumentException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    /**
     * "Resumen saldo total": a label and its amount per line, in the box between the subtotals and the right block.
     */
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
                if (BancolombiaCardAmounts.startsCell(word.text())) break;
                label.add(word);
            }
            if (label.size() == box.size()) continue; // no amount on this line

            CardFigure figure = SUMMARY_LINES.get(keyOf(label));

            if (figure == null) continue; // a line of the box this parser does not need
            if (figures.containsKey(figure))
                throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
            figures.put(figure, figure(BancolombiaCardAmounts.single(box, line), currency, line, sha));
        }
        if (!inBox) throw new StatementParseException("summaryNotFound", page.number(), 0);
    }

    // ---------------------------------------------------------------- helpers

    private static SourcedMoney figure(Cell cell, Currency currency, NumberedLine line, String sha) {
        try {
            return new SourcedMoney(new Money(cell.value(), currency), new SourceRef(sha, line.page(), line.number()));
        } catch (IllegalArgumentException _) {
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
