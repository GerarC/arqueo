package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import java.util.Collections;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaFundParser;

import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Constants of {@link BancolombiaFundParser}. */
public final class BancolombiaFundParserConstants {

    private BancolombiaFundParserConstants() {
    }

    public static final String PARSER_ID = "bancolombia-fund";

    public static final Institution INSTITUTION = new Institution("bancolombia");

    /** Description of the movement generated from the net yield; it is not printed in the document. */
    public static final String NET_YIELD_DESCRIPTION = "NET YIELD";

    // Literals printed in the Bancolombia investment fund statement; matched ignoring accents, case and spaces.
    public static final List<String> DETECTION_KEYS = Stream.of("Valor Unidad al Final", "SALDO ANTERIOR",
            "NUEVO SALDO", "Cuenta de Inversión", "EXTRACTO MENSUAL").map(TextNormalizer::key).toList();

    public static final String FROM_LABEL = TextNormalizer.key("Desde:");

    public static final String TO_LABEL = TextNormalizer.key("Hasta:");

    public static final String FEE_LINE = TextNormalizer.key("SOBRE VALOR DE LA CARTERA");

    /** The holder's name, address and advisor are at the left; the page header values start at this x. */
    public static final double HEADER_MIN_X = 320.0;

    public static final int BAND_NUMBERS = 4;

    public static final BigDecimal UNIT_TOLERANCE = new BigDecimal("0.00000001");

    public static final int PESOS_SCALE = 2;

    public static final Pattern DIGITS = Pattern.compile("\\d+");

    public static final String FIELD_KEY = "field";

    /** How this format's figures translate to the common vocabulary. */
    public static final Map<FundFigure, FactMapping> FACTS = facts();

    /** Figures read only for the statement's own checks. */
    public static final Set<FundFigure> WITHOUT_FACT = Set.of(FundFigure.ADDITIONS, FundFigure.WITHDRAWALS);

    private static Map<FundFigure, FactMapping> facts() {
        Map<FundFigure, FactMapping> facts = new LinkedHashMap<>();
        facts.put(FundFigure.NET_YIELD, new FactMapping(FactKind.INVESTMENT_RETURN, FactSign.AS_PRINTED, ""));
        facts.put(FundFigure.WITHHOLDING, new FactMapping(FactKind.TAX, FactSign.NEGATED, "withholding"));
        return Collections.unmodifiableMap(facts);
    }

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(INSTITUTION, "Bancolombia", "Bancol", AccountKind.INVESTMENT_FUND);
}
