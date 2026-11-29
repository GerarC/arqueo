package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reads the movements table of a Bancolombia investment fund statement and the numbers it prints. Every amount and
 * unit count in the table is unsigned; the direction comes from the movement code. Units and the unit value keep the
 * eight decimals the document prints.
 */
final class BancolombiaFundRows {

    /** What a movement does to the investor's units. */
    enum Kind {
        /** Money in, units bought. */
        DEPOSIT,
        /** Money out, units redeemed. */
        WITHDRAWAL,
        /** Withholding tax, paid by redeeming units. */
        WITHHOLDING
    }

    /**
     * One movement row.
     *
     * @param date        the day of the movement
     * @param kind        what the movement does
     * @param description the code as printed (possibly cut short by the bank)
     * @param pesos       the unsigned amount in pesos
     * @param units       the unsigned units bought or redeemed
     * @param balance     the balance in pesos after the movement
     * @param source      where the row was read from
     */
    record Row(LocalDate date, Kind kind, String description, Money pesos, BigDecimal units, Money balance,
            SourceRef source) {
    }

    static final Currency COP = Currency.getInstance("COP");

    // Movement codes printed in the Bancolombia fund statement; only the first word is compared (the rest may be cut).
    private static final String CODE_ADDITION = "ADICION";
    private static final String CODE_OPENING = "APERTURA";
    private static final String CODE_WITHDRAWAL = "RETIRO";
    private static final String CODE_WITHHOLDING = "RETEFTE";
    // Header words of the movements table and the label that opens the summary box below it.
    private static final List<String> HEADER_KEYS = List.of("MOVIMIENTOS", "SALDO", "FECHA", "TRANSACCION");
    private static final String SUMMARY_START = "SALDOANTERIOR";

    /** The date column is at the far left; the code starts after it, the amounts after the code. */
    private static final double DATE_MAX_X = 40.0;
    private static final double DESCRIPTION_MIN_X = 60.0;
    private static final double AMOUNTS_MIN_X = 300.0;

    private static final Pattern ROW_DATE = Pattern.compile("\\d{8}");
    private static final Pattern NUMBER = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d+|\\d+,\\d+");
    private static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;
    private static final int AMOUNTS_PER_ROW = 3;

    private BancolombiaFundRows() {
    }

    /** True if the text is a Colombian-style number: dot thousands, comma decimals, never signed. */
    static boolean isNumber(String text) {
        return NUMBER.matcher(text).matches();
    }

    /** The number as an exact decimal, keeping every printed decimal. */
    static BigDecimal number(String text, NumberedLine line) {
        if (!isNumber(text)) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new BigDecimal(text.replace(".", "").replace(',', '.'));
    }

    /** The number as pesos (two decimals at most). */
    static Money pesos(String text, NumberedLine line) {
        try {
            return new Money(number(text, line), COP);
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** The key of a word, for comparisons. */
    static String key(TextWord word) {
        return TextNormalizer.key(word.text());
    }

    /**
     * The rows between the table header and the summary box.
     *
     * @throws StatementParseException {@code movementsHeaderNotFound}, or the reason a row cannot be read
     */
    static List<Row> read(List<NumberedLine> lines, StatementPeriod period, String sha) {
        int header = -1;
        // The header titles sit on two consecutive lines ("MOVIMIENTOS ... SALDO" and, under it, "FECHA ... TRANSACCIÓN"),
        // so each line is looked at together with the next one; the rows start after the second line.
        for (int i = 0; i + 1 < lines.size() && header < 0; i++) {
            List<String> keys = new ArrayList<>();
            lines.get(i).text().words().forEach(word -> keys.add(key(word)));
            lines.get(i + 1).text().words().forEach(word -> keys.add(key(word)));
            if (keys.containsAll(HEADER_KEYS)) {
                header = i + 1;
            }
        }
        if (header < 0) {
            throw new StatementParseException("movementsHeaderNotFound", 0, 0);
        }
        List<Row> rows = new ArrayList<>();
        for (NumberedLine line : lines.subList(header + 1, lines.size())) {
            if (DocumentLines.key(line.text()).contains(SUMMARY_START)) {
                break;
            }
            List<TextWord> words = line.text().words();
            TextWord first = words.get(0);
            if (first.x() < DATE_MAX_X && ROW_DATE.matcher(first.text()).matches()) {
                rows.add(row(line, period, sha));
            }
        }
        return rows;
    }

    private static Row row(NumberedLine line, StatementPeriod period, String sha) {
        List<TextWord> words = line.text().words();
        LocalDate date;
        try {
            date = LocalDate.parse(words.get(0).text(), DATE);
        } catch (DateTimeParseException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        if (!period.contains(date)) {
            throw new StatementParseException("dateOutsidePeriod", line.page(), line.number());
        }

        List<String> description = new ArrayList<>();
        List<TextWord> amounts = new ArrayList<>();
        for (TextWord word : words.subList(1, words.size())) {
            if (word.x() >= AMOUNTS_MIN_X) {
                amounts.add(word);
            } else if (word.x() >= DESCRIPTION_MIN_X && !isNumber(word.text())) {
                description.add(word.text());
            }
        }
        if (description.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        if (amounts.size() < AMOUNTS_PER_ROW) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (amounts.size() > AMOUNTS_PER_ROW) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        Kind kind = switch (TextNormalizer.key(description.get(0))) {
            case CODE_ADDITION, CODE_OPENING -> Kind.DEPOSIT;
            case CODE_WITHDRAWAL -> Kind.WITHDRAWAL;
            case CODE_WITHHOLDING -> Kind.WITHHOLDING;
            default -> throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        };
        return new Row(date, kind, String.join(" ", description), pesos(amounts.get(0).text(), line),
                number(amounts.get(1).text(), line), pesos(amounts.get(2).text(), line),
                new SourceRef(sha, line.page(), line.number()));
    }

    /** Date format of the period line, exposed so the parser reads dates the same way. */
    static LocalDate periodDate(String text) {
        return LocalDate.parse(text, DATE);
    }
}
