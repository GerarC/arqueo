package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.regex.Pattern;

/**
 * Amounts and month names as the Bancolombia credit card statement prints them. An amount is a {@code $} symbol,
 * either alone or glued to the number, followed by a Colombian-style number ({@code 1.234,56}); a minus sign is
 * attached to the number (in COP and in USD alike).
 */
final class BancolombiaCardAmounts {

    /**
     * One printed amount.
     *
     * @param x     left edge of the {@code $} symbol, used to tell columns apart
     * @param value the signed value
     */
    record Cell(double x, BigDecimal value) {
    }

    private static final Locale LOCALE = Locale.of("es", "CO");
    private static final String DOLLAR = "$";
    private static final String MINUS = "-";
    private static final Pattern INSTALLMENT_PATTERN = Pattern.compile("\\d{1,3}/\\d{1,3}");

    // Month abbreviations printed in the Bancolombia credit card statement (lowercase, with a dot on the end date).
    private static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENE", 1), Map.entry("FEB", 2), Map.entry("MAR", 3), Map.entry("ABR", 4),
            Map.entry("MAY", 5), Map.entry("JUN", 6), Map.entry("JUL", 7), Map.entry("AGO", 8),
            Map.entry("SEP", 9), Map.entry("SEPT", 9), Map.entry("OCT", 10), Map.entry("NOV", 11),
            Map.entry("DIC", 12));

    private BancolombiaCardAmounts() {
    }

    /** True if the word starts an amount: a lone {@code $}, or one glued to its number. */
    static boolean startsCell(String text) {
        return text.startsWith(DOLLAR) || text.startsWith(MINUS + DOLLAR);
    }

    /** True if the word has the shape of an installments cell, {@code n/m}. */
    static boolean isInstallment(String text) {
        return INSTALLMENT_PATTERN.matcher(text).matches();
    }

    /**
     * Every amount among the words, in order; words that are not part of an amount are skipped.
     *
     * @throws StatementParseException {@code invalidAmount} if a {@code $} is not followed by a number
     */
    static List<Cell> cells(List<TextWord> words, NumberedLine line) {
        List<Cell> cells = new ArrayList<>();
        int i = 0;
        while (i < words.size()) {
            TextWord word = words.get(i);
            if (!startsCell(word.text())) {
                i++;
            } else if (word.text().equals(DOLLAR)) {
                if (i + 1 >= words.size()) {
                    throw invalid(line);
                }
                cells.add(new Cell(word.x(), number(words.get(i + 1).text(), line)));
                i += 2;
            } else {
                boolean negative = word.text().startsWith(MINUS);
                BigDecimal value = number(word.text().substring(negative ? 2 : 1), line);
                if (negative && value.signum() < 0) {
                    throw invalid(line);
                }
                cells.add(new Cell(word.x(), negative ? value.negate() : value));
                i++;
            }
        }
        return cells;
    }

    /** The only amount of the words, or a parse exception ({@code missingAmount} or {@code invalidAmount}). */
    static Cell single(List<TextWord> words, NumberedLine line) {
        List<Cell> cells = cells(words, line);
        if (cells.isEmpty()) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (cells.size() != 1) {
            throw invalid(line);
        }
        return cells.get(0);
    }

    private static BigDecimal number(String text, NumberedLine line) {
        if (!AmountParser.isAmount(text, LOCALE)) {
            throw invalid(line);
        }
        return AmountParser.parse(text, LOCALE);
    }

    private static StatementParseException invalid(NumberedLine line) {
        return new StatementParseException("invalidAmount", line.page(), line.number());
    }

    /** @return the month number 1..12, or empty if the text is not a known abbreviation (a trailing dot is ignored) */
    static OptionalInt month(String text) {
        Integer month = MONTHS.get(TextNormalizer.key(text));
        return month == null ? OptionalInt.empty() : OptionalInt.of(month);
    }
}
