package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accionesyvalores;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the lines of one "Extracto Fondos" page of the Acciones y Valores unified statement: the header values, the
 * concept table and the movements table. The investor block at the top left is never read. Positions are only used
 * to tell the concept table from the "Rentabilidades Historicas" table beside it and to find the movement columns;
 * everything else is found by its label and its order on the line.
 */
final class AccionesYValoresFundPage {

    /** What a movement does to the investor's units. */
    enum Kind {
        /** Money in, units bought (CONSTITUCIO..., ADICION). */
        DEPOSIT,
        /** Money out, units redeemed (CANCELACION). */
        WITHDRAWAL,
        /** Withholding tax, paid by redeeming units (RTE/FTE). */
        WITHHOLDING
    }

    /** One movement row: unsigned pesos and units, the running balance after it. */
    record Row(LocalDate date, Kind kind, String description, Money pesos, BigDecimal units, Money balance,
            SourceRef source) {
    }

    /** A row of the concept table: pesos (signed) and units, with the line they were read from. */
    record Concept(Money pesos, BigDecimal units, SourceRef source) {
    }

    /** Everything one fund page prints that the parser needs. */
    record Fund(Account account, StatementPeriod period, SourcedDecimal unitValue, SourcedDecimal netReturn,
            SourcedDecimal annualFee, Map<String, Concept> concepts, List<Row> rows) {
    }

    static final Currency COP = Currency.getInstance("COP");

    // Row names of the concept table (English identifiers; the printed labels are in CONCEPT_LABELS).
    static final String PREVIOUS_BALANCE = "previousBalance";
    static final String ADDITIONS = "additions";
    static final String WITHDRAWALS = "withdrawals";
    static final String GMF = "gmf";
    static final String NET_YIELD = "netYield";
    static final String PAID_YIELD = "paidYield";
    static final String WITHHOLDING = "withholding";
    static final String RECLASSIFICATION_IN = "reclassificationIn";
    static final String RECLASSIFICATION_OUT = "reclassificationOut";
    static final String NEW_BALANCE = "newBalance";

    // Labels printed in the concept table of the Acciones y Valores fund extract.
    private static final Map<String, String> CONCEPT_LABELS = Map.ofEntries(
            Map.entry(TextNormalizer.key("Saldo anterior"), PREVIOUS_BALANCE),
            Map.entry(TextNormalizer.key("Adiciones"), ADDITIONS),
            Map.entry(TextNormalizer.key("Retiros"), WITHDRAWALS),
            Map.entry(TextNormalizer.key("GMF"), GMF),
            Map.entry(TextNormalizer.key("Rendimientos"), NET_YIELD),
            Map.entry(TextNormalizer.key("Pago de rendimientos"), PAID_YIELD),
            Map.entry(TextNormalizer.key("Retención en la fuente"), WITHHOLDING),
            Map.entry(TextNormalizer.key("Entradas por reclasificación"), RECLASSIFICATION_IN),
            Map.entry(TextNormalizer.key("Salidas por reclasificación"), RECLASSIFICATION_OUT),
            Map.entry(TextNormalizer.key("Nuevo saldo"), NEW_BALANCE));

    // Other literals printed in the fund extract; matched ignoring accents, case and spaces.
    /** How many lines below a label its value may be: the left and right blocks of the page share heights. */
    private static final int VALUE_LINE_REACH = 3;
    /** The net return sits in the left block (x about 168); the unit value of the right block starts further right. */
    private static final double RETURN_MAX_X = 300.0;
    private static final String KEY_UNIT_VALUE = TextNormalizer.key("Valor Unidad Final");
    private static final String KEY_ACCOUNT = TextNormalizer.key("Encargo");
    private static final String KEY_RETURN = TextNormalizer.key("Rentabilidad por Valor Unidad");
    private static final String KEY_FEE_A = TextNormalizer.key("Comisión");
    private static final String KEY_FEE_B = TextNormalizer.key("fija");
    private static final String KEY_FROM = TextNormalizer.key("Fecha Inicio Extracto");
    private static final String KEY_TO = TextNormalizer.key("Fecha Fin Extracto");
    private static final String KEY_CONCEPT_HEADER = TextNormalizer.key("Concepto");
    private static final String KEY_PESOS_HEADER = TextNormalizer.key("Valor Pesos");
    private static final String KEY_UNITS_HEADER = TextNormalizer.key("Valor Unidades");
    private static final String KEY_MOVEMENTS_HEADER = TextNormalizer.key("Fecha Transacción");

    // Movement codes (only the beginning is compared: the bank may cut the text short).
    private static final String CODE_OPENING = "CONSTITUCIO";
    private static final String CODE_ADDITION = "ADICION";
    private static final String CODE_WITHDRAWAL = "CANCELACIO";
    private static final String CODE_WITHHOLDING = "RTEFTE";

    private static final String PESOS = "$";
    private static final String NEGATIVE_PESOS = "-$";
    private static final Institution INSTITUTION = new Institution("accionesyvalores");

    /** The "Rentabilidades Historicas" table shares the y bands of the concept table, to the right of this x. */
    private static final double CONCEPT_MAX_X = 360.0;
    private static final double UNIT_VALUE_MIN_X = 300.0;
    private static final double LEFT_MAX_X = 100.0;
    private static final double DATE_MAX_X = 60.0;
    private static final double CODE_MIN_X = 150.0;
    private static final double AMOUNTS_MIN_X = 300.0;
    private static final int AMOUNTS_PER_ROW = 3;
    private static final int CONCEPT_WORDS = 3;

    private static final Pattern NUMBER = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d+|\\d+,\\d+");
    private static final Pattern WHOLE = Pattern.compile("\\d+");
    private static final Pattern SIGNED_NUMBER = Pattern.compile("-?(\\d{1,3}(\\.\\d{3})*,\\d+|\\d+,\\d+)");
    private static final Pattern PERCENT = Pattern.compile("(\\d+(\\.\\d+)?)%");
    private static final Pattern ACCOUNT_NUMBER = Pattern.compile("\\d+-\\d+");
    private static final Pattern PERIOD_DATE = Pattern.compile("(\\p{L}+)-(\\d{1,2})-(\\d{4})");
    private static final Pattern ROW_DATE = Pattern.compile("\\d{2}/\\d{2}/\\d{4}");
    private static final DateTimeFormatter ROW_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    // Spanish month names printed in the period dates of the fund extract.
    private static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENERO", 1), Map.entry("FEBRERO", 2), Map.entry("MARZO", 3), Map.entry("ABRIL", 4),
            Map.entry("MAYO", 5), Map.entry("JUNIO", 6), Map.entry("JULIO", 7), Map.entry("AGOSTO", 8),
            Map.entry("SEPTIEMBRE", 9), Map.entry("OCTUBRE", 10), Map.entry("NOVIEMBRE", 11),
            Map.entry("DICIEMBRE", 12));

    private AccionesYValoresFundPage() {
    }

    /**
     * Reads one fund page.
     *
     * @param lines the numbered lines of the page
     * @param sha   hash of the source file
     * @throws StatementParseException with the reason a figure cannot be read
     */
    static Fund read(List<NumberedLine> lines, String sha) {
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
        } catch (IllegalArgumentException e) {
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
        } catch (DateTimeException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    /** The number on the line under the "Encargo" label (the line under another label repeats a number). */
    private static Account readAccount(List<NumberedLine> lines) {
        for (int i = 0; i + 1 < lines.size(); i++) {
            boolean label = lines.get(i).text().words().stream()
                    .anyMatch(word -> word.x() < LEFT_MAX_X && TextNormalizer.key(word.text()).equals(KEY_ACCOUNT));
            if (label) {
                // The two halves of the page share heights, so the number is on one of the next few lines.
                for (int j = i + 1; j <= Math.min(lines.size() - 1, i + VALUE_LINE_REACH); j++) {
                    for (TextWord word : lines.get(j).text().words()) {
                        if (word.x() < LEFT_MAX_X && ACCOUNT_NUMBER.matcher(word.text()).matches()) {
                            return Account.identify(INSTITUTION, AccountKind.INVESTMENT_FUND,
                                    word.text().replace("-", ""));
                        }
                    }
                }
            }
        }
        throw new StatementParseException("accountNumberNotFound", 0, 0);
    }

    /** The unit value: a lone "$" and the number, on the line under the "Valor Unidad Final" label. */
    private static SourcedDecimal readUnitValue(List<NumberedLine> lines, String sha) {
        int at = lineWith(lines, KEY_UNIT_VALUE);
        if (at < 0 || at + 1 >= lines.size()) {
            throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", "unitValue"));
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
                Map.of("field", "unitValue"));
    }

    /** The net return: the signed number on the line under the "Rentabilidad por Valor Unidad" label. */
    private static SourcedDecimal readReturn(List<NumberedLine> lines, String sha) {
        int at = lineWith(lines, KEY_RETURN);
        if (at < 0 || at + 1 >= lines.size()) {
            throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", "netReturnPercent"));
        }
        for (int j = at + 1; j <= Math.min(lines.size() - 1, at + VALUE_LINE_REACH); j++) {
            NumberedLine line = lines.get(j);
            for (TextWord word : line.text().words()) {
                if (word.x() < RETURN_MAX_X && SIGNED_NUMBER.matcher(word.text()).matches()) {
                    boolean negative = word.text().startsWith("-");
                    BigDecimal value = number(negative ? word.text().substring(1) : word.text(), line);
                    return new SourcedDecimal(negative ? value.negate() : value,
                            new SourceRef(sha, line.page(), line.number()));
                }
            }
        }
        NumberedLine label = lines.get(at);
        throw new StatementParseException("summaryAmountMissing", label.page(), label.number(),
                Map.of("field", "netReturnPercent"));
    }

    /** The first percentage (dot decimal) of the commission line. */
    private static SourcedDecimal readFee(List<NumberedLine> lines, String sha) {
        int at = lineWith(lines, KEY_FEE_A, KEY_FEE_B);
        if (at < 0) {
            throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", "annualFeePercent"));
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
                Map.of("field", "annualFeePercent"));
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
                throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", name));
            }
        }
        return concepts;
    }

    /** The marker, the pesos number and the units number of one row. */
    private static Concept concept(String name, List<TextWord> words, NumberedLine line, String sha) {
        if (words.size() < CONCEPT_WORDS) {
            throw new StatementParseException("summaryAmountMissing", line.page(), line.number(),
                    Map.of("field", name));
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
            TextWord first = line.text().words().get(0);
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
            date = LocalDate.parse(words.get(0).text(), ROW_FORMAT);
        } catch (DateTimeParseException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        if (!period.contains(date)) {
            throw new StatementParseException("dateOutsidePeriod", line.page(), line.number());
        }
        List<String> code = new ArrayList<>();
        List<String> amounts = new ArrayList<>();
        for (TextWord word : words.subList(1, words.size())) {
            if (word.x() >= AMOUNTS_MIN_X) {
                if (word.text().equals(PESOS)) {
                    continue;
                }
                if (!NUMBER.matcher(word.text()).matches() && !WHOLE.matcher(word.text()).matches()) {
                    throw new StatementParseException("invalidAmount", line.page(), line.number());
                }
                amounts.add(word.text());
            } else if (word.x() >= CODE_MIN_X && !NUMBER.matcher(word.text()).matches()
                    && !word.text().equals(PESOS)) {
                code.add(word.text());
            }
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
        String first = TextNormalizer.key(code.get(0));
        Kind kind;
        if (first.startsWith(CODE_OPENING) || first.startsWith(CODE_ADDITION)) {
            kind = Kind.DEPOSIT;
        } else if (first.startsWith(CODE_WITHDRAWAL)) {
            kind = Kind.WITHDRAWAL;
        } else if (first.startsWith(CODE_WITHHOLDING)) {
            kind = Kind.WITHHOLDING;
        } else {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
        return new Row(date, kind, String.join(" ", code), pesos(amounts.get(0), line), units(amounts.get(1), line),
                pesos(amounts.get(2), line), new SourceRef(sha, line.page(), line.number()));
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
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** Index of the first line whose key contains every given key, or -1. */
    private static int lineWith(List<NumberedLine> lines, String... keys) {
        for (int i = 0; i < lines.size(); i++) {
            String key = DocumentLines.key(lines.get(i).text());
            if (List.of(keys).stream().allMatch(key::contains)) {
                return i;
            }
        }
        return -1;
    }
}
