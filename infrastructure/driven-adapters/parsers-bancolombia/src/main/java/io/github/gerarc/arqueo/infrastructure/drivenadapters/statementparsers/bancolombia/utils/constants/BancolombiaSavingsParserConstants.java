package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import java.util.Collections;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;

import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Constants of {@link BancolombiaSavingsParser}. */
public final class BancolombiaSavingsParserConstants {

    private BancolombiaSavingsParserConstants() {
    }

    public static final String PARSER_ID = "bancolombia-savings";

    public static final Institution INSTITUTION = new Institution("bancolombia");

    public static final Locale AMOUNT_LOCALE = Locale.US;

    public static final Currency COP = Currency.getInstance("COP");

    public static final DateTimeFormatter PERIOD_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ROOT);

    public static final Pattern ROW_DATE = Pattern.compile("(\\d{1,2})/(\\d{2})");

    public static final Pattern DIGITS = Pattern.compile("\\d+");

    // Literals printed in the Bancolombia savings account statement; matched ignoring accents and case.
    public static final String TITLE = "ESTADO DE CUENTA";

    public static final String PRODUCT = "CUENTA DE AHORROS";

    public static final String PERIOD_FROM_LABEL = "DESDE:";

    public static final String PERIOD_TO_LABEL = "HASTA:";

    public static final String ACCOUNT_NUMBER_LABEL = "NÚMERO";

    public static final String OPENING_BALANCE_LABEL = "SALDO ANTERIOR";

    public static final String TOTAL_CREDITS_LABEL = "TOTAL ABONOS";

    public static final String TOTAL_DEBITS_LABEL = "TOTAL CARGOS";

    public static final String CLOSING_BALANCE_LABEL = "SALDO ACTUAL";

    public static final String INTEREST_PAID_LABEL = "VALOR INTERESES PAGADOS";

    public static final String WITHHOLDING_LABEL = "RETEFUENTE";

    public static final String AVERAGE_BALANCE_LABEL = "SALDO PROMEDIO";

    public static final String END_OF_STATEMENT_LABEL = "FIN ESTADO DE CUENTA";

    public static final String FOOTER_LABEL = "DCF:";

    public static final String PAGE_LABEL = "PÁGINA:";

    public static final String BANK_NAME = "BANCOLOMBIA";

    public static final String HEADER_DATE = "FECHA";

    public static final String HEADER_DESCRIPTION = "DESCRIPCIÓN";

    public static final String HEADER_BRANCH = "SUCURSAL";

    public static final String HEADER_DOCUMENT = "DCTO.";

    public static final String HEADER_VALUE = "VALOR";

    public static final String HEADER_BALANCE = "SALDO";

    public static final String KEY_TITLE = TextNormalizer.key(TITLE);

    public static final String KEY_PRODUCT = TextNormalizer.key(PRODUCT);

    public static final String KEY_PERIOD_FROM = TextNormalizer.key(PERIOD_FROM_LABEL);

    public static final String KEY_PERIOD_TO = TextNormalizer.key(PERIOD_TO_LABEL);

    public static final String KEY_ACCOUNT_NUMBER = TextNormalizer.key(ACCOUNT_NUMBER_LABEL);

    public static final String KEY_END = TextNormalizer.key(END_OF_STATEMENT_LABEL);

    public static final String KEY_FOOTER = TextNormalizer.key(FOOTER_LABEL);

    /** Newer statements print this note at the bottom of every page, addressed to the customer. */
    public static final String KEY_AUDITOR_NOTE = TextNormalizer.key("En casos de inconsistencias");

    public static final String KEY_PAGE = TextNormalizer.key(PAGE_LABEL);

    public static final String KEY_BANK = TextNormalizer.key(BANK_NAME);

    public static final List<String> HEADER_KEYS = Stream.of(HEADER_DATE, HEADER_DESCRIPTION, HEADER_BRANCH,
            HEADER_DOCUMENT, HEADER_VALUE, HEADER_BALANCE).map(TextNormalizer::key).toList();

    /** x from which the right-hand block of the summary box starts; the left block is to its left. */
    public static final double SUMMARY_RIGHT_BLOCK_X = 325.0;

    /** How far to the left of a header a number in its column may start (right-aligned numbers vary). */
    public static final double COLUMN_MARGIN = 8.0;

    /** Words this close (or closer) to the left of the SUCURSAL header already belong to that column. */
    public static final double BRANCH_ZONE_MARGIN = 20.0;

    /** Largest gap, in points, between a description word and the next one for the next to still continue it. */
    public static final double DESCRIPTION_CONTINUATION_GAP = 8.0;

    /** How this format's figures translate to the common vocabulary. */
    public static final Map<String, FactMapping> FACTS = facts();

    /** Figures read only for the statement's own checks. */
    public static final Set<String> WITHOUT_FACT = Set.of();

    private static Map<String, FactMapping> facts() {
        Map<String, FactMapping> facts = new LinkedHashMap<>();
        facts.put(AVERAGE_BALANCE_LABEL, new FactMapping(FactKind.AVERAGE_BALANCE, FactSign.AS_PRINTED, ""));
        facts.put(INTEREST_PAID_LABEL, new FactMapping(FactKind.INTEREST_EARNED, FactSign.AS_PRINTED, ""));
        facts.put(WITHHOLDING_LABEL, new FactMapping(FactKind.TAX, FactSign.NEGATED, "withholding"));
        return Collections.unmodifiableMap(facts);
    }

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(INSTITUTION, "Bancolombia", "Bancol", AccountKind.SAVINGS);
}
