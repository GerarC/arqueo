package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants;

import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import java.util.Collections;
import java.util.Set;
import java.util.LinkedHashMap;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.AcciYValFundPage;

import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.Map;
import java.util.regex.Pattern;

/** Constants of {@link AcciYValFundPage}. */
public final class AcciValFundPageConstants {

    private AcciValFundPageConstants() {
    }

    public static final String FIELD_KEY = "field";

    public static final Currency COP = Currency.getInstance("COP");

    // Row names of the concept table (English identifiers; the printed labels are in CONCEPT_LABELS).
    public static final String PREVIOUS_BALANCE = "previousBalance";

    public static final String ADDITIONS = "additions";

    public static final String WITHDRAWALS = "withdrawals";

    public static final String GMF = "gmf";

    public static final String NET_YIELD = "netYield";

    public static final String PAID_YIELD = "paidYield";

    public static final String WITHHOLDING = "withholding";

    public static final String RECLASSIFICATION_IN = "reclassificationIn";

    public static final String RECLASSIFICATION_OUT = "reclassificationOut";

    public static final String NEW_BALANCE = "newBalance";

    // Labels printed in the concept table of the Acciones y Valores fund extract.
    public static final Map<String, String> CONCEPT_LABELS = Map.ofEntries(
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
    public static final int VALUE_LINE_REACH = 3;

    /** The net return sits in the left block (x about 168); the unit value of the right block starts further right. */
    public static final double RETURN_MAX_X = 300.0;

    public static final String KEY_UNIT_VALUE = TextNormalizer.key("Valor Unidad Final");

    public static final String KEY_ACCOUNT = TextNormalizer.key("Encargo");

    public static final String KEY_RETURN = TextNormalizer.key("Rentabilidad por Valor Unidad");

    public static final String KEY_FEE_A = TextNormalizer.key("Comisión");

    public static final String KEY_FEE_B = TextNormalizer.key("fija");

    public static final String KEY_FROM = TextNormalizer.key("Fecha Inicio Extracto");

    public static final String KEY_TO = TextNormalizer.key("Fecha Fin Extracto");

    public static final String KEY_CONCEPT_HEADER = TextNormalizer.key("Concepto");

    public static final String KEY_PESOS_HEADER = TextNormalizer.key("Valor Pesos");

    public static final String KEY_UNITS_HEADER = TextNormalizer.key("Valor Unidades");

    public static final String KEY_MOVEMENTS_HEADER = TextNormalizer.key("Fecha Transacción");

    // Movement codes (only the beginning is compared: the bank may cut the text short).
    public static final String CODE_OPENING = "CONSTITUCIO";

    public static final String CODE_ADDITION = "ADICION";

    public static final String CODE_WITHDRAWAL = "CANCELACIO";

    public static final String CODE_WITHHOLDING = "RTEFTE";

    public static final String PESOS = "$";

    public static final String NEGATIVE_PESOS = "-$";

    public static final Institution INSTITUTION = new Institution("accionesyvalores");

    /** The "Rentabilidades Historicas" table shares the y bands of the concept table, to the right of this x. */
    public static final double CONCEPT_MAX_X = 360.0;

    public static final double UNIT_VALUE_MIN_X = 300.0;

    public static final double LEFT_MAX_X = 100.0;

    public static final double DATE_MAX_X = 60.0;

    public static final double CODE_MIN_X = 150.0;

    public static final double AMOUNTS_MIN_X = 300.0;

    public static final int AMOUNTS_PER_ROW = 3;

    public static final int CONCEPT_WORDS = 3;

    public static final Pattern NUMBER = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d+|\\d+,\\d+");

    public static final Pattern WHOLE = Pattern.compile("\\d+");

    public static final Pattern SIGNED_NUMBER = Pattern.compile("-?(\\d{1,3}(\\.\\d{3})*,\\d+|\\d+,\\d+)");

    public static final Pattern PERCENT = Pattern.compile("(\\d+(\\.\\d+)?)%");

    public static final Pattern ACCOUNT_NUMBER = Pattern.compile("\\d+-\\d+");

    public static final Pattern PERIOD_DATE = Pattern.compile("(\\p{L}+)-(\\d{1,2})-(\\d{4})");

    public static final Pattern ROW_DATE = Pattern.compile("\\d{1,2}/\\d{2}/\\d{4}");

    public static final DateTimeFormatter ROW_FORMAT = DateTimeFormatter.ofPattern("d/MM/uuuu");

    // Spanish month names printed in the period dates of the fund extract.
    public static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENERO", 1), Map.entry("FEBRERO", 2), Map.entry("MARZO", 3), Map.entry("ABRIL", 4),
            Map.entry("MAYO", 5), Map.entry("JUNIO", 6), Map.entry("JULIO", 7), Map.entry("AGOSTO", 8),
            Map.entry("SEPTIEMBRE", 9), Map.entry("OCTUBRE", 10), Map.entry("NOVIEMBRE", 11),
            Map.entry("DICIEMBRE", 12));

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
}
