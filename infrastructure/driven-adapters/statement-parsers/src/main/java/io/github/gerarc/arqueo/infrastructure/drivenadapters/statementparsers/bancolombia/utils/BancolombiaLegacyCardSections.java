package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardSectionsSummary;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaLegacyCardLabelled;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Layout;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Page;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Section;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardRowsConstants.DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.*;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaLegacyCardConstants.*;

/**
 * Reads the sections and the summary of the older layout of the Bancolombia credit card statement. Each currency is one
 * page: a payment coupon, the "ESTADO DE CUENTA EN" heading, the credit block, the two summary boxes and the
 * movements table. A page without that heading continues the movements of the section before it.
 */
public final class BancolombiaLegacyCardSections {

    private BancolombiaLegacyCardSections() {
    }

    /** True if the line is the "ESTADO DE CUENTA EN: PESOS|DOLARES" heading of a section. */
    public static Optional<Currency> sectionCurrency(NumberedLine line) {
        String key = DocumentLines.key(line.text());
        if (key.contains(KEY_STATEMENT_IN + PESOS)) {
            return Optional.of(COP);
        }
        if (key.contains(KEY_STATEMENT_IN + DOLLARS)) {
            return Optional.of(USD);
        }
        return Optional.empty();
    }

    /** The last four digits printed as {@code ************1234} on a line, if any. */
    public static Optional<String> cardDigits(NumberedLine line) {
        for (TextWord word : line.text().words()) {
            Matcher matcher = CARD_DIGITS.matcher(word.text());
            if (matcher.matches()) {
                return Optional.of(matcher.group(1));
            }
        }
        return Optional.empty();
    }

    /** Groups the pages into sections; every page must carry the same card digits. */
    public static Layout split(List<NumberedLine> lines) {
        Map<Integer, List<NumberedLine>> byPage = new LinkedHashMap<>();
        for (NumberedLine line : lines) {
            byPage.computeIfAbsent(line.page(), page -> new ArrayList<>()).add(line);
        }
        String last4 = null;
        List<Currency> currencies = new ArrayList<>();
        List<Page> summaries = new ArrayList<>();
        List<List<Page>> details = new ArrayList<>();
        for (Map.Entry<Integer, List<NumberedLine>> entry : byPage.entrySet()) {
            Page page = new Page(entry.getKey(), entry.getValue());
            Optional<String> digits = page.lines().stream().map(BancolombiaLegacyCardSections::cardDigits)
                    .flatMap(Optional::stream).findFirst();
            Optional<Currency> currency = page.lines().stream().map(BancolombiaLegacyCardSections::sectionCurrency)
                    .flatMap(Optional::stream).findFirst();
            if (digits.isPresent()) {
                if (last4 != null && !last4.equals(digits.get())) {
                    throw new StatementParseException("cardMismatch", page.number(), 0);
                }
                last4 = digits.get();
            }
            boolean repeatsLastHeading = currency.isPresent() && !currencies.isEmpty()
                    && currencies.getLast().equals(currency.get());
            if (repeatsLastHeading) {
                details.getLast().add(page); // a continuation page that prints the heading again
            } else if (currency.isPresent()) {
                if (currencies.contains(currency.get())) {
                    throw new StatementParseException("duplicateSection", page.number(), 0);
                }
                currencies.add(currency.get());
                summaries.add(page);
                details.add(new ArrayList<>(List.of(page)));
            } else if (details.isEmpty()) {
                throw new StatementParseException("sectionMismatch", page.number(), 0);
            } else {
                details.getLast().add(page);
            }
        }
        if (summaries.isEmpty() || last4 == null) {
            throw new StatementParseException("summaryNotFound", 0, 0);
        }
        List<Section> sections = new ArrayList<>();
        for (int i = 0; i < summaries.size(); i++) {
            sections.add(new Section(currencies.get(i), summaries.get(i), details.get(i)));
        }
        return new Layout(last4, sections);
    }

    /** Every figure of a summary page; {@code currency} is the currency of the section. */
    public static BancolombiaCardSectionsSummary readSummary(Page page, Currency currency, String sha) {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        if (currency.equals(COP)) {
            readCreditBlock(page, sha, figures);
        }
        StatementPeriod period = readPeriod(page);
        readBoxes(page, currency, sha, figures);

        for (CardFigure required : REQUIRED) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page.number(), 0,
                        Map.of("field", required.name()));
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

    /** The credit limit ("Cupo Total") and what is left of it ("Disponible Total"), in the line below each label. */
    private static void readCreditBlock(Page page, String sha, Map<CardFigure, SourcedMoney> figures) {
        List<NumberedLine> lines = page.lines();
        for (int i = 0; i < lines.size(); i++) {
            String key = TextNormalizer.key(creditBlock(lines.get(i)).stream().map(TextWord::text).toList());
            if (key.startsWith(KEY_CREDIT_LIMIT) && !figures.containsKey(CardFigure.CREDIT_LIMIT)) {
                figures.put(CardFigure.CREDIT_LIMIT, creditFigure(lines, i, sha));
            } else if (key.startsWith(KEY_AVAILABLE) && !figures.containsKey(CardFigure.AVAILABLE_CREDIT)) {
                figures.put(CardFigure.AVAILABLE_CREDIT, creditFigure(lines, i, sha));
            }
        }
        for (CardFigure required : List.of(CardFigure.CREDIT_LIMIT, CardFigure.AVAILABLE_CREDIT)) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page.number(), 0,
                        Map.of("field", required.name()));
            }
        }
    }

    private static SourcedMoney creditFigure(List<NumberedLine> lines, int labelIndex, String sha) {
        int last = Math.min(lines.size() - 1, labelIndex + CREDIT_VALUE_REACH);
        for (int j = labelIndex + 1; j <= last; j++) {
            for (TextWord word : creditBlock(lines.get(j))) {
                if (AMOUNT.matcher(word.text()).matches()) {
                    return figure(word, COP, lines.get(j), sha);
                }
            }
        }
        NumberedLine label = lines.get(labelIndex);
        throw new StatementParseException("missingAmount", label.page(), label.number());
    }

    private static List<TextWord> creditBlock(NumberedLine line) {
        return line.text().words().stream().filter(word -> word.x() < CREDIT_BLOCK_MAX_X).toList();
    }

    /** {@code Desde: DD/MM/YYYY Hasta: DD/MM/YYYY}: the start is the previous cut date, already covered. */
    private static StatementPeriod readPeriod(Page page) {
        for (NumberedLine line : page.lines()) {
            List<TextWord> words = line.text().words();
            Optional<LocalDate> from = dateAfter(words, PERIOD_FROM_LABEL, line);
            Optional<LocalDate> to = dateAfter(words, PERIOD_TO_LABEL, line);
            if (from.isPresent() && to.isPresent()) {
                // The billing cycle starts the day after the printed start, so consecutive statements never overlap.
                return new StatementPeriod(from.get().plusDays(1), to.get());
            }
        }
        throw new StatementParseException("periodNotFound", page.number(), 0);
    }

    private static Optional<LocalDate> dateAfter(List<TextWord> words, String label, NumberedLine line) {
        for (int i = 0; i + 1 < words.size(); i++) {
            if (!words.get(i).text().equals(label)) {
                continue;
            }
            Matcher matcher = DATE.matcher(words.get(i + 1).text());
            if (!matcher.matches()) {
                throw new StatementParseException("invalidDate", line.page(), line.number());
            }
            try {
                return Optional.of(LocalDate.of(Integer.parseInt(matcher.group(3)),
                        Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(1))));
            } catch (DateTimeException _) {
                throw new StatementParseException("invalidDate", line.page(), line.number());
            }
        }
        return Optional.empty();
    }

    /**
     * The "Resumen Saldo Total" box (labels from 215) feeds the debt figures and the "Resumen Pago Mínimo" box (labels
     * from 420) the minimum payment. A line is an optional sign word, the label and the amount last. "Pagos total" is
     * both the total payment and the debt at the cut date: this layout prints no separate debt line.
     */
    private static void readBoxes(Page page, Currency currency, String sha, Map<CardFigure, SourcedMoney> figures) {
        boolean inBoxes = false;
        for (NumberedLine line : page.lines()) {
            if (!inBoxes) {
                inBoxes = DocumentLines.key(line.text()).contains(KEY_SUMMARY_TITLE);
                continue;
            }
            readTotalBox(line, currency, sha, figures);
            readMinimumBox(line, currency, sha, figures);
        }
        if (!inBoxes) {
            throw new StatementParseException("summaryNotFound", page.number(), 0);
        }
    }

    private static void readTotalBox(NumberedLine line, Currency currency, String sha,
                                     Map<CardFigure, SourcedMoney> figures) {
        List<TextWord> box = line.text().words().stream()
                .filter(word -> word.x() >= TOTAL_BOX_MIN_X && word.x() < TOTAL_BOX_MAX_X).toList();
        Optional<BancolombiaLegacyCardLabelled> labelled = labelled(box);
        if (labelled.isEmpty()) {
            return;
        }
        SourcedMoney value = figure(labelled.get().amount(), currency, line, sha);
        if (labelled.get().key().equals(KEY_TOTAL_DUE)) {
            put(figures, CardFigure.TOTAL_PAYMENT, value, line);
            put(figures, CardFigure.PRINTED_DEBT, value, line);
            return;
        }
        CardFigure figure = SUMMARY_LINES.get(labelled.get().key());
        if (figure != null) {
            put(figures, figure, value, line);
        }
    }

    private static void readMinimumBox(NumberedLine line, Currency currency, String sha,
                                       Map<CardFigure, SourcedMoney> figures) {
        List<TextWord> box = line.text().words().stream().filter(word -> word.x() >= MINIMUM_BOX_MIN_X).toList();
        Optional<BancolombiaLegacyCardLabelled> labelled = labelled(box);
        if (labelled.isPresent() && labelled.get().key().equals(KEY_MINIMUM)) {
            put(figures, CardFigure.MINIMUM_PAYMENT, figure(labelled.get().amount(), currency, line, sha), line);
        }
    }

    private static void put(Map<CardFigure, SourcedMoney> figures, CardFigure figure, SourcedMoney value,
                            NumberedLine line) {
        if (figures.containsKey(figure)) {
            throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
        }
        figures.put(figure, value);
    }

    /** A box line made of an optional sign, a label and a last word that is an amount. */
    private static Optional<BancolombiaLegacyCardLabelled> labelled(List<TextWord> box) {
        if (box.size() < 2 || !AMOUNT.matcher(box.getLast().text()).matches()) {
            return Optional.empty();
        }
        int from = box.getFirst().text().matches("[+=-]") ? 1 : 0;
        List<String> label = box.subList(from, box.size() - 1).stream().map(TextWord::text).toList();
        return Optional.of(new BancolombiaLegacyCardLabelled(TextNormalizer.key(label), box.getLast()));
    }

    private static SourcedMoney figure(TextWord amount, Currency currency, NumberedLine line, String sha) {
        return new SourcedMoney(new Money(parse(amount.text()), currency),
                new SourceRef(sha, line.page(), line.number()));
    }

    /** The signed value of a printed amount ({@code 1,234.56} or {@code 1,234.56-}). */
    public static BigDecimal parse(String text) {
        boolean negative = text.endsWith(NEGATIVE_SUFFIX);
        BigDecimal value = AmountParser.parse(negative ? text.substring(0, text.length() - 1) : text, AMOUNT_LOCALE);
        return negative ? value.negate() : value;
    }
}
