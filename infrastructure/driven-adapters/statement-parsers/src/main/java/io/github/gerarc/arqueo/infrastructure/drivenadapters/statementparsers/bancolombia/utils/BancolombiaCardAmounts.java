package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardAmountsConstants.DOLLAR;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardAmountsConstants.INSTALLMENT_PATTERN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardAmountsConstants.LOCALE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardAmountsConstants.MINUS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardAmountsConstants.MONTHS;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Cell;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

/**
 * Amounts and month names as the Bancolombia credit card statement prints them. An amount is a {@code $} symbol,
 * either alone or glued to the number, followed by a Colombian-style number ({@code 1.234,56}); a minus sign is
 * attached to the number (in COP and in USD alike).
 */
public final class BancolombiaCardAmounts {

    private BancolombiaCardAmounts() {
    }

    /**
     * True if the word starts an amount: a lone {@code $}, or one glued to its number.
     */
    public static boolean startsCell(String text) {
        return text.startsWith(DOLLAR) || text.startsWith(MINUS + DOLLAR);
    }

    /**
     * True if the word has the shape of an installments cell, {@code n/m}.
     */
    public static boolean isInstallment(String text) {
        return INSTALLMENT_PATTERN.matcher(text).matches();
    }

    /**
     * Every amount among the words, in order; words that are not part of an amount are skipped.
     *
     * @throws StatementParseException {@code invalidAmount} if a {@code $} is not followed by a number
     */
    public static List<Cell> cells(List<TextWord> words, NumberedLine line) {
        List<Cell> cells = new ArrayList<>();
        boolean numberConsumed = false;
        for (int i = 0; i < words.size(); i++) {
            TextWord word = words.get(i);
            if (numberConsumed) numberConsumed = false;
            else if (word.text().equals(DOLLAR)) {
                cells.add(separateCell(words, i, line));
                numberConsumed = true;
            } else if (startsCell(word.text())) cells.add(gluedCell(word, line));
        }
        return cells;
    }

    /**
     * A lone {@code $} at {@code index} followed by its number in the next word.
     */
    private static Cell separateCell(List<TextWord> words, int index, NumberedLine line) {
        if (index + 1 >= words.size()) throw invalid(line);
        return new Cell(words.get(index).x(), number(words.get(index + 1).text(), line));
    }

    /**
     * A word with the symbol glued to the number, optionally negative: {@code $1.234,56} or {@code -$1.234,56}.
     */
    private static Cell gluedCell(TextWord word, NumberedLine line) {
        boolean negative = word.text().startsWith(MINUS);
        BigDecimal value = number(word.text().substring(negative ? 2 : 1), line);
        if (negative && value.signum() < 0) {
            throw invalid(line);
        }
        return new Cell(word.x(), negative ? value.negate() : value);
    }

    /**
     * The only amount of the words, or a parse exception ({@code missingAmount} or {@code invalidAmount}).
     */
    public static Cell single(List<TextWord> words, NumberedLine line) {
        List<Cell> cells = cells(words, line);
        if (cells.isEmpty()) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (cells.size() != 1) {
            throw invalid(line);
        }
        return cells.getFirst();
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

    /**
     * @return the month number 1..12, or empty if the text is not a known abbreviation (a trailing dot is ignored)
     */
    public static OptionalInt month(String text) {
        Integer month = MONTHS.get(TextNormalizer.key(text));
        return month == null ? OptionalInt.empty() : OptionalInt.of(month);
    }
}
