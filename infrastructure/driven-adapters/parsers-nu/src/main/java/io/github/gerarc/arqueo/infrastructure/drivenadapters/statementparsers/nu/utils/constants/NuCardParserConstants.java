package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import java.util.Collections;
import java.util.Set;
import java.util.LinkedHashMap;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.SummaryLine;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuCardParser;

import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Constants of {@link NuCardParser}. */
public final class NuCardParserConstants {

    private NuCardParserConstants() {
    }

    public static final String FIELD_KEY = "field";

    public static final String ID = "nu-card";

    public static final Institution INSTITUTION = new Institution("nu");

    public static final Currency COP = Currency.getInstance("COP");

    public static final Pattern DAY = Pattern.compile("\\d{1,2}");

    public static final Pattern YEAR = Pattern.compile("\\d{4}");

    public static final Pattern LAST4 = Pattern.compile("\\d{4}");

    // Literals printed in the Nu Colombia credit card statement; matched ignoring accents, case and spaces.
    public static final String DUE_DATE_LABEL = "Fecha límite de pago";

    public static final String CUT_DATE_LABEL = "Fecha de corte";

    public static final String PERIOD_LABEL = "Periodo facturado";

    public static final String PHYSICAL_CARD_LABEL = "Tarjeta física";

    public static final String CREDIT_LIMIT_LABEL = "Tu cupo definido";

    public static final String USED_LABEL = "Usado";

    public static final String AVAILABLE_LABEL = "Disponible";

    public static final String TOTAL_DEBT_LABEL = "DEUDA TOTAL HASTA EL";

    public static final String MANAGEMENT_FEE_LABEL = "Cuota de manejo";

    public static final String COMPANY_LABEL = "Nu Financiera";

    public static final String ACCOUNT_SUMMARY_TITLE = "Resumen de tus movimientos";

    public static final String KEY_DUE_DATE = TextNormalizer.key(DUE_DATE_LABEL);

    public static final String KEY_CUT_DATE = TextNormalizer.key(CUT_DATE_LABEL);

    public static final String KEY_PERIOD = TextNormalizer.key(PERIOD_LABEL);

    public static final String KEY_PHYSICAL_CARD = TextNormalizer.key(PHYSICAL_CARD_LABEL);

    public static final String KEY_VIRTUAL_CARD = TextNormalizer.key("Tarjeta virtual");

    public static final String KEY_CREDIT_LIMIT =TextNormalizer.key(CREDIT_LIMIT_LABEL);

    public static final String KEY_USED = TextNormalizer.key(USED_LABEL);

    public static final String KEY_AVAILABLE = TextNormalizer.key(AVAILABLE_LABEL);

    public static final String KEY_TOTAL_DEBT = TextNormalizer.key(TOTAL_DEBT_LABEL);

    public static final String KEY_MANAGEMENT_FEE = TextNormalizer.key(MANAGEMENT_FEE_LABEL);

    public static final String KEY_COMPANY = TextNormalizer.key(COMPANY_LABEL);

    public static final String KEY_ACCOUNT_SUMMARY_TITLE = TextNormalizer.key(ACCOUNT_SUMMARY_TITLE);

    public static final String KEY_FIRST_SUMMARY_LABEL = TextNormalizer.key("Deuda a pagar este mes");

    /** Words from this x belong to the right-hand block (the summary box) on the first page. */
    public static final double SUMMARY_RIGHT_BLOCK_X = 290.0;

    /** How far to the left of a label a value in its column may start. */
    public static final double COLUMN_MARGIN = 8.0;

    public static final String PLUS = "+";

    public static final String MINUS = "-";

    // The whitelist of the right block; the labels are the ones the statement prints.
    public static final Map<String, SummaryLine> SUMMARY_LINES = Map.ofEntries(
            Map.entry(TextNormalizer.key("Deuda a pagar este mes"), new SummaryLine(CardFigure.NEW_CHARGES, Sign.NONE)),
            Map.entry(TextNormalizer.key("Intereses"), new SummaryLine(CardFigure.INTEREST, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Comisiones de avances"),
                    new SummaryLine(CardFigure.CASH_ADVANCE_FEES, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Comisiones por servicio"),
                    new SummaryLine(CardFigure.SERVICE_FEES, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Cargos por conversión"),
                    new SummaryLine(CardFigure.CURRENCY_CONVERSION_CHARGES, Sign.PLUS)),
            Map.entry(KEY_MANAGEMENT_FEE, new SummaryLine(CardFigure.MANAGEMENT_FEE, Sign.PLUS)),
            Map.entry(TextNormalizer.key("Abonos"), new SummaryLine(CardFigure.PAYMENTS, Sign.MINUS)),
            Map.entry(TextNormalizer.key("Devoluciones y ajustes a favor"),
                    new SummaryLine(CardFigure.REFUNDS_AND_ADJUSTMENTS, Sign.MINUS)),
            Map.entry(TextNormalizer.key("PAGO MÍNIMO"), new SummaryLine(CardFigure.MINIMUM_PAYMENT, Sign.NONE)),
            Map.entry(TextNormalizer.key("Deuda restante"), new SummaryLine(CardFigure.REMAINING_DEBT, Sign.PLUS)));

    /** The figures every statement must print in the right block. */
    public static final List<CardFigure> REQUIRED_FIGURES = List.of(CardFigure.NEW_CHARGES, CardFigure.INTEREST,
            CardFigure.CASH_ADVANCE_FEES, CardFigure.SERVICE_FEES, CardFigure.CURRENCY_CONVERSION_CHARGES,
            CardFigure.MANAGEMENT_FEE, CardFigure.PAYMENTS, CardFigure.REFUNDS_AND_ADJUSTMENTS,
            CardFigure.MINIMUM_PAYMENT, CardFigure.REMAINING_DEBT, CardFigure.TOTAL_DEBT);

    /** How this format's figures translate to the common vocabulary. */
    public static final Map<CardFigure, FactMapping> FACTS = facts();

    /** Figures read only for the statement's own checks. */
    public static final Set<CardFigure> WITHOUT_FACT = Set.of(CardFigure.NEW_CHARGES, CardFigure.PAYMENTS,
            CardFigure.REFUNDS_AND_ADJUSTMENTS, CardFigure.REMAINING_DEBT, CardFigure.TOTAL_DEBT, CardFigure.USED_CREDIT);

    private static Map<CardFigure, FactMapping> facts() {
        Map<CardFigure, FactMapping> facts = new LinkedHashMap<>();
        facts.put(CardFigure.INTEREST, new FactMapping(FactKind.INTEREST_CHARGED, FactSign.NEGATED, ""));
        facts.put(CardFigure.CASH_ADVANCE_FEES, new FactMapping(FactKind.FEE_CHARGED, FactSign.NEGATED, "cash-advance"));
        facts.put(CardFigure.SERVICE_FEES, new FactMapping(FactKind.FEE_CHARGED, FactSign.NEGATED, "service"));
        facts.put(CardFigure.CURRENCY_CONVERSION_CHARGES, new FactMapping(FactKind.FEE_CHARGED, FactSign.NEGATED, "currency-conversion"));
        facts.put(CardFigure.MANAGEMENT_FEE, new FactMapping(FactKind.FEE_CHARGED, FactSign.NEGATED, "management"));
        facts.put(CardFigure.CREDIT_LIMIT, new FactMapping(FactKind.CREDIT_LIMIT, FactSign.AS_PRINTED, ""));
        facts.put(CardFigure.AVAILABLE_CREDIT, new FactMapping(FactKind.CREDIT_AVAILABLE, FactSign.AS_PRINTED, ""));
        facts.put(CardFigure.MINIMUM_PAYMENT, new FactMapping(FactKind.MINIMUM_PAYMENT, FactSign.AS_PRINTED, ""));
        return Collections.unmodifiableMap(facts);
    }

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(INSTITUTION, "Nu", "Nu", AccountKind.CREDIT_CARD);
}
