package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import java.util.regex.Pattern;
import java.util.Map;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser.AcciValUnifiedParser;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Stream;

/** Constants of {@link AcciValUnifiedParser}. */
public final class AcciValUnifiedParserConstants {

    private AcciValUnifiedParserConstants() {
    }

    /** Window labels of the returns table (first word of "Mensual", "Semestral", "Año corrido"). */
    public static final Map<String, String> RETURN_WINDOWS =
            Map.of("Mensual", "month", "Semestral", "sixMonths", "Año", "yearToDate");
    public static final double RETURNS_MIN_X = 350.0;
    public static final Pattern RETURN_VALUE = Pattern.compile("-?\\d+([.,]\\d+)?");

    public static final String PARSER_ID = "acciones-y-valores-unified";

    /** Description of the movement generated from the net yield; it is not printed in the document. */
    public static final String NET_YIELD_DESCRIPTION = "NET YIELD";

    // Literals printed in the unified statement; matched ignoring accents, case and spaces.
    public static final List<String> DETECTION_KEYS = Stream.of("Extracto de Inversiones", "Total Portafolio",
            "Resumen").map(TextNormalizer::key).toList();

    public static final String KEY_FUND_TITLE = TextNormalizer.key("Extracto Fondos");

    public static final String KEY_NEW_BALANCE = TextNormalizer.key("Nuevo saldo");

    /**
     * Units print six decimals, but the issuer computes with more: on real statements the printed units of a full
     * cancellation and of its withholding add up to a few units of the sixth decimal more than the printed balance
     * of units, so every movement row may be off by up to five units of the sixth decimal.
     */
    public static final BigDecimal UNIT_TOLERANCE = new BigDecimal("0.000005");

    /**
     * Units times the printed unit value is only a sanity check here: it differs from the printed balance by a few
     * parts per million (the balance is not valued exactly with the printed unit value), so a relative tolerance of
     * 0.01 % is allowed, never less than one cent.
     */
    public static final BigDecimal VALUE_RELATIVE_TOLERANCE = new BigDecimal("0.0001");

    public static final BigDecimal VALUE_MIN_TOLERANCE = new BigDecimal("0.01");

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(new Institution("accionesyvalores"), "Acciones y Valores", "Accival", AccountKind.BROKERAGE);
}
