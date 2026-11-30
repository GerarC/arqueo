package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.ACCOUNT_NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.AMOUNTS_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.AMOUNTS_PER_ROW;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CODE_ADDITION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CODE_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CODE_OPENING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CODE_WITHDRAWAL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CODE_WITHHOLDING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CONCEPT_LABELS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CONCEPT_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.CONCEPT_WORDS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.DATE_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.FIELD_KEY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_ACCOUNT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_CONCEPT_HEADER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_FEE_A;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_FEE_B;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_FROM;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_MOVEMENTS_HEADER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_PESOS_HEADER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_RETURN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_TO;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_UNITS_HEADER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.KEY_UNIT_VALUE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.LEFT_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.MONTHS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.NEGATIVE_PESOS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.PERCENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.PERIOD_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.PESOS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.RETURN_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.ROW_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.ROW_FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.SIGNED_NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.UNIT_VALUE_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.VALUE_LINE_REACH;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants.WHOLE;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Concept;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Fund;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Kind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Row;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.stream.Stream;

/**
 * Reads the lines of one "Extracto Fondos" page of the Acciones y Valores unified statement: the header values, the
 * concept table and the movements table. The investor block at the top left is never read. Positions are only used
 * to tell the concept table from the "Rentabilidades Historicas" table beside it and to find the movement columns;
 * everything else is found by its label and its order on the line.
 */
public final class AcciYValFundPage {

    private AcciYValFundPage() {
    }

    /**
     * Reads one fund page.
     *
     * @param lines the numbered lines of the page
     * @param sha   hash of the source file
     * @throws StatementParseException with the reason a figure cannot be read
     */
    public static Fund read(List<NumberedLine> lines, String sha) {
        StatementPeriod period = readPeriod(lines);
        Account account = readAccount(lines);
        SourcedDecimal unitValue = readUnitValue(lines, sha);
        SourcedDecimal netReturn = readReturn(lines, sha);
        SourcedDecimal fee = readFee(lines, sha);
        int movements = lineWith(lines, KEY_MOVEMENTS_HEADER, KEY_UNITS_HEADER);
        if (movements < 0) {
            throw new StatementParseException("movementsHeaderNotFound", 0, 0);
        }
        Map<String, Concept> concepts = readConcepts(lines, movements, sha);
        return new Fund(account, period, unitValue, netReturn, fee, concepts, readRows(lines, movements, period, sha));
    }

    // ---------------------------------------------------------------- header

    private static StatementPeriod readPeriod(List<NumberedLine> lines) {
        int at = lineWith(lines, KEY_FROM, KEY_TO);
        if (at < 0 || at + 1 >= lines.size()) {
            throw new StatementParseException("periodNotFound", 0, 0);
        }
        NumberedLine line = lines.get(at + 1);
        List<TextWord> dates = line.text().words().stream()
                .filter(word -> PERIOD_DATE.matcher(word.text()).matches()).toList();
        if (dates.size() < 2) {
            throw new StatementParseException("periodNotFound", line.page(), line.number());
        }
        LocalDate from = periodDate(dates.get(0).text(), line);
        LocalDate to = periodDate(dates.get(1).text(), line);
        try {
            return new StatementPeriod(from, to);
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
    }

    private static LocalDate periodDate(String text, NumberedLine line) {
        Matcher matcher = PERIOD_DATE.matcher(text);
        Integer month = matcher.matches() ? MONTHS.get(TextNormalizer.key(matcher.group(1))) : null;
        if (month == null) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        try {
            return LocalDate.of(Integer.parseInt(matcher.group(3)), month, Integer.parseInt(matcher.group(2)));
        } catch (DateTimeException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    /** The number on the line under the "Encargo" label (the line under another label repeats a number). */
    private static Account readAccount(List<NumberedLine> lines) {
        for (int i = 0; i + 1 < lines.size(); i++) {
            if (isAccountLabel(lines.get(i))) {
                Optional<Account> account = accountBelow(lines, i);
                if (account.isPresent()) {
                    return account.get();
                }
            }
        }
        throw new StatementParseException("accountNumberNotFound", 0, 0);
    }

    private static boolean isAccountLabel(NumberedLine line) {
        return line.text().words().stream()
                .anyMatch(word -> word.x() < LEFT_MAX_X && TextNormalizer.key(word.text()).equals(KEY_ACCOUNT));
    }

    /** The two halves of the page share heights, so the number is on one of the next few lines. */
    private static Optional<Account> accountBelow(List<NumberedLine> lines, int label) {
        int last = Math.min(lines.size() - 1, label + VALUE_LINE_REACH);
        for (int j = label + 1; j <= last; j++) {
            for (TextWord word : lines.get(j).text().words()) {
                if (word.x() < LEFT_MAX_X && ACCOUNT_NUMBER.matcher(word.text()).matches()) {
                    return Optional.of(Account.identify(INSTITUTION, AccountKind.INVESTMENT_FUND,
                            word.text().replace("-", "")));
                }
            }
        }
        return Optional.empty();
    }

    /** The unit value: a lone "$" and the number, on the line under the "Valor Unidad Final" label. */
    private static SourcedDecimal readUnitValue(List<NumberedLine> lines, String sha) {
        int at = lineWith(lines, KEY_UNIT_VALUE);
        if (at < 0 || at + 1 >= lines.size()) {
            throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of(FIELD_KEY, "unitValue"));
        }
        for (int j = at + 1; j <= Math.min(lines.size() - 1, at + VALUE_LINE_REACH); j++) {
            NumberedLine line = lines.get(j);
            List<TextWord> words = line.text().words();
            for (int i = 0; i + 1 < words.size(); i++) {
                if (words.get(i).text().equals(PESOS) && words.get(i).x() >= UNIT_VALUE_MIN_X) {
                    return new SourcedDecimal(number(words.get(i + 1).text(), line),
                            new SourceRef(sha, line.page(), line.number()));
                }
            }
        }
        NumberedLine label = lines.get(at);
        throw new StatementParseException("summaryAmountMissing", label.page(), label.number(),
                Map.of(FIELD_KEY, "unitValue"));
    }

    /** The net return: the signed number on the line under the "Rentabilidad por Valor Unidad" label. */
    private static SourcedDecimal readReturn(List<NumberedLine> lines, String sha) {
        int at = lineWith(lines, KEY_RETURN);
        if (at < 0 || at + 1 >= lines.size()) {
            throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of(FIELD_KEY, "netReturnPercent"));
        }
        for (int j = at + 1; j <= Math.min(lines.size() - 1, at + VALUE_LINE_REACH); j++) {
            Optional<SourcedDecimal> found = signedNumberOn(lines.get(j), sha);
            if (found.isPresent()) {
                return found.get();
            }
        }
        NumberedLine label = lines.get(at);
        throw new StatementParseException("summaryAmountMissing", label.page(), label.number(),
                Map.of(FIELD_KEY, "netReturnPercent"));
    }

    /** The first signed number of the line that sits left of the return column. */
    private static Optional<SourcedDecimal> signedNumberOn(NumberedLine line, String sha) {
        for (TextWord word : line.text().words()) {
            if (word.x() < RETURN_MAX_X && SIGNED_NUMBER.matcher(word.text()).matches()) {
                boolean negative = word.text().startsWith("-");
                BigDecimal value = number(negative ? word.text().substring(1) : word.text(), line);
                return Optional.of(new SourcedDecimal(negative ? value.negate() : value,
                        new SourceRef(sha, line.page(), line.number())));
            }
        }
        return Optional.empty();
    }

    /** The first percentage (dot decimal) of the commission line. */
    private static SourcedDecimal readFee(List<NumberedLine> lines, String sha) {
        int at = lineWith(lines, KEY_FEE_A, KEY_FEE_B);
        if (at < 0) {
            throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of(FIELD_KEY, "annualFeePercent"));
        }
        NumberedLine line = lines.get(at);
        for (TextWord word : line.text().words()) {
            Matcher matcher = PERCENT.matcher(word.text());
            if (matcher.matches()) {
                return new SourcedDecimal(new BigDecimal(matcher.group(1)),
                        new SourceRef(sha, line.page(), line.number()));
            }
        }
        throw new StatementParseException("summaryAmountMissing", line.page(), line.number(),
                Map.of(FIELD_KEY, "annualFeePercent"));
    }

    // ---------------------------------------------------------------- concept table

    /** All ten rows between the concept header and the movements header; a missing one is an error. */
    private static Map<String, Concept> readConcepts(List<NumberedLine> lines, int movementsHeader, String sha) {
        int header = lineWith(lines, KEY_CONCEPT_HEADER, KEY_PESOS_HEADER, KEY_UNITS_HEADER);
        if (header < 0 || header >= movementsHeader) {
            throw new StatementParseException("summaryNotFound", 0, 0);
        }
        Map<String, Concept> concepts = new HashMap<>();
        for (NumberedLine line : lines.subList(header + 1, movementsHeader)) {
            List<TextWord> words = line.text().words().stream().filter(word -> word.x() < CONCEPT_MAX_X).toList();
            int amount = 0;
            while (amount < words.size() && !isPesosMarker(words.get(amount).text())) {
                amount++;
            }
            String name = CONCEPT_LABELS.get(TextNormalizer.key(words.subList(0, amount).stream()
                    .map(TextWord::text).toList()));
            if (name != null && !concepts.containsKey(name)) {
                concepts.put(name, concept(name, words.subList(amount, words.size()), line, sha));
            }
        }
        for (String name : CONCEPT_LABELS.values()) {
            if (!concepts.containsKey(name)) {
                throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of(FIELD_KEY, name));
            }
        }
        return concepts;
    }

    /** The marker, the pesos number and the units number of one row. */
    private static Concept concept(String name, List<TextWord> words, NumberedLine line, String sha) {
        if (words.size() < CONCEPT_WORDS) {
            throw new StatementParseException("summaryAmountMissing", line.page(), line.number(),
                    Map.of(FIELD_KEY, name));
        }
        if (words.size() > CONCEPT_WORDS) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        Money pesos = pesos(words.get(1).text(), line);
        if (words.get(0).text().equals(NEGATIVE_PESOS)) {
            pesos = pesos.negate();
        }
        return new Concept(pesos, units(words.get(2).text(), line), new SourceRef(sha, line.page(), line.number()));
    }

    private static boolean isPesosMarker(String text) {
        return text.equals(PESOS) || text.equals(NEGATIVE_PESOS);
    }

    // ---------------------------------------------------------------- movements

    private static List<Row> readRows(List<NumberedLine> lines, int header, StatementPeriod period, String sha) {
        List<Row> rows = new ArrayList<>();
        for (NumberedLine line : lines.subList(header + 1, lines.size())) {
            TextWord first = line.text().words().getFirst();
            if (first.x() < DATE_MAX_X && ROW_DATE.matcher(first.text()).matches()) {
                rows.add(row(line, period, sha));
            }
        }
        return rows;
    }

    private static Row row(NumberedLine line, StatementPeriod period, String sha) {
        List<TextWord> words = line.text().words();
        LocalDate date = rowDate(words.getFirst().text(), period, line);
        List<String> code = new ArrayList<>();
        List<String> amounts = new ArrayList<>();
        for (TextWord word : words.subList(1, words.size())) {
            collectCell(word, line, code, amounts);
        }
        if (code.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        if (amounts.size() < AMOUNTS_PER_ROW) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (amounts.size() > AMOUNTS_PER_ROW) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new Row(date, kindOf(code.getFirst(), line), String.join(" ", code), pesos(amounts.get(0), line),
                units(amounts.get(1), line), pesos(amounts.get(2), line),
                new SourceRef(sha, line.page(), line.number()));
    }

    private static LocalDate rowDate(String text, StatementPeriod period, NumberedLine line) {
        LocalDate date;
        try {
            date = LocalDate.parse(text, ROW_FORMAT);
        } catch (DateTimeParseException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        if (!period.contains(date)) {
            throw new StatementParseException("dateOutsidePeriod", line.page(), line.number());
        }
        return date;
    }

    /** Sorts a word of a movement row into the code (left columns) or the amounts (right columns). */
    private static void collectCell(TextWord word, NumberedLine line, List<String> code, List<String> amounts) {
        String text = word.text();
        if (word.x() >= AMOUNTS_MIN_X) {
            if (!text.equals(PESOS)) {
                if (!NUMBER.matcher(text).matches() && !WHOLE.matcher(text).matches()) {
                    throw new StatementParseException("invalidAmount", line.page(), line.number());
                }
                amounts.add(text);
            }
        } else if (word.x() >= CODE_MIN_X && !NUMBER.matcher(text).matches() && !text.equals(PESOS)) {
            code.add(text);
        }
    }

    private static Kind kindOf(String codeWord, NumberedLine line) {
        String first = TextNormalizer.key(codeWord);
        if (first.startsWith(CODE_OPENING) || first.startsWith(CODE_ADDITION)) {
            return Kind.DEPOSIT;
        }
        if (first.startsWith(CODE_WITHDRAWAL)) {
            return Kind.WITHDRAWAL;
        }
        if (first.startsWith(CODE_WITHHOLDING)) {
            return Kind.WITHHOLDING;
        }
        throw new StatementParseException("unrecognizedLine", line.page(), line.number());
    }

    // ---------------------------------------------------------------- numbers and helpers

    /** The number as an exact decimal (Colombian format: dot thousands, comma decimals), every decimal kept. */
    private static BigDecimal number(String text, NumberedLine line) {
        if (!NUMBER.matcher(text).matches()) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new BigDecimal(text.replace(".", "").replace(',', '.'));
    }

    /** Units: a number with up to eight decimals, or a whole number such as 0. */
    private static BigDecimal units(String text, NumberedLine line) {
        if (WHOLE.matcher(text).matches()) {
            return new BigDecimal(text);
        }
        return number(text, line);
    }

    private static Money pesos(String text, NumberedLine line) {
        try {
            return new Money(number(text, line), COP);
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** Index of the first line whose key contains every given key, or -1. */
    private static int lineWith(List<NumberedLine> lines, String... keys) {
        for (int i = 0; i < lines.size(); i++) {
            String key = DocumentLines.key(lines.get(i).text());
            if (Stream.of(keys).allMatch(key::contains)) {
                return i;
            }
        }
        return -1;
    }
}
