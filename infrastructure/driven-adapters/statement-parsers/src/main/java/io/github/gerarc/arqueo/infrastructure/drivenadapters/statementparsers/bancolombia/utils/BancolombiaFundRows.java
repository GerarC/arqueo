package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.AMOUNTS_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.AMOUNTS_PER_ROW;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.CODE_ADDITION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.CODE_OPENING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.CODE_WITHDRAWAL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.CODE_WITHHOLDING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.DATE_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.DESCRIPTION_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.HEADER_KEYS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.ROW_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaFundRowsConstants.SUMMARY_START;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaFundRowsKind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaFundRowsRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Reads the movements table of a Bancolombia investment fund statement and the numbers it prints. Every amount and
 * unit count in the table is unsigned; the direction comes from the movement code. Units and the unit value keep the
 * eight decimals the document prints.
 */
public final class BancolombiaFundRows {

    private BancolombiaFundRows() {
    }

    /** True if the text is a Colombian-style number: dot thousands, comma decimals, never signed. */
    public static boolean isNumber(String text) {
        return NUMBER.matcher(text).matches();
    }

    /** The number as an exact decimal, keeping every printed decimal. */
    public static BigDecimal number(String text, NumberedLine line) {
        if (!isNumber(text)) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new BigDecimal(text.replace(".", "").replace(',', '.'));
    }

    /** The number as pesos (two decimals at most). */
    public static Money pesos(String text, NumberedLine line) {
        try {
            return new Money(number(text, line), COP);
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** The key of a word, for comparisons. */
    public static String key(TextWord word) {
        return TextNormalizer.key(word.text());
    }

    /**
     * The rows between the table header and the summary box.
     *
     * @throws StatementParseException {@code movementsHeaderNotFound}, or the reason a row cannot be read
     */
    public static List<BancolombiaFundRowsRow> read(List<NumberedLine> lines, StatementPeriod period, String sha) {
        int header = -1;
        // The header titles sit on two consecutive lines ("MOVIMIENTOS ... SALDO" and, under it, "FECHA ... TRANSACCIÓN"),
        // so each line is looked at together with the next one; the rows start after the second line.
        for (int i = 0; i + 1 < lines.size() && header < 0; i++) {
            List<String> keys = new ArrayList<>();
            lines.get(i).text().words().forEach(word -> keys.add(key(word)));
            lines.get(i + 1).text().words().forEach(word -> keys.add(key(word)));
            if (new HashSet<>(keys).containsAll(HEADER_KEYS)) {
                header = i + 1;
            }
        }
        if (header < 0) {
            throw new StatementParseException("movementsHeaderNotFound", 0, 0);
        }
        List<BancolombiaFundRowsRow> rows = new ArrayList<>();
        for (NumberedLine line : lines.subList(header + 1, lines.size())) {
            if (DocumentLines.key(line.text()).contains(SUMMARY_START)) {
                break;
            }
            List<TextWord> words = line.text().words();
            TextWord first = words.getFirst();
            if (first.x() < DATE_MAX_X && ROW_DATE.matcher(first.text()).matches()) {
                rows.add(row(line, period, sha));
            }
        }
        return rows;
    }

    private static BancolombiaFundRowsRow row(NumberedLine line, StatementPeriod period, String sha) {
        List<TextWord> words = line.text().words();
        LocalDate date;
        try {
            date = LocalDate.parse(words.getFirst().text(), DATE);
        } catch (DateTimeParseException _) {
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
        BancolombiaFundRowsKind kind = switch (TextNormalizer.key(description.getFirst())) {
            case CODE_ADDITION, CODE_OPENING -> BancolombiaFundRowsKind.DEPOSIT;
            case CODE_WITHDRAWAL -> BancolombiaFundRowsKind.WITHDRAWAL;
            case CODE_WITHHOLDING -> BancolombiaFundRowsKind.WITHHOLDING;
            default -> throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        };
        return new BancolombiaFundRowsRow(date, kind, String.join(" ", description), pesos(amounts.get(0).text(), line),
                number(amounts.get(1).text(), line), pesos(amounts.get(2).text(), line),
                new SourceRef(sha, line.page(), line.number()));
    }

    /** Date format of the period line, exposed so the parser reads dates the same way. */
    public static LocalDate periodDate(String text) {
        return LocalDate.parse(text, DATE);
    }
}
