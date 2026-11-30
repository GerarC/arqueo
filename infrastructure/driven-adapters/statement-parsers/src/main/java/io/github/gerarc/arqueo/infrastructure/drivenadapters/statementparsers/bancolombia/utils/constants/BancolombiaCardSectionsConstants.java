package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardSections;

import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Constants of {@link BancolombiaCardSections}. */
public final class BancolombiaCardSectionsConstants {

    private BancolombiaCardSectionsConstants() {
    }

    public static final Currency COP = Currency.getInstance("COP");

    public static final Currency USD = Currency.getInstance("USD");

    // Literals printed in the Bancolombia credit card statement; matched ignoring accents, case and spaces.
    public static final String SUMMARY_TITLE = "Resumen saldo total";

    public static final String DETAILS_TITLE = "Detalles del movimiento";

    public static final String STATEMENT_IN_LABEL = "ESTADO DE CUENTA EN";

    public static final String CURRENCY_LABEL = "Moneda";

    public static final String CARD_LABEL = "Tarjeta";

    public static final String PESOS = "PESOS";

    public static final String DOLLARS = "DOLARES";

    public static final String DEBT_LABEL = "Deuda a la fecha de corte";

    public static final String CREDIT_LIMIT_LABEL = "Cupo total";

    public static final String AVAILABLE_LABEL = "Disponible";

    public static final String BILLED_PERIOD_LABEL = "Periodo facturado";

    public static final String TOTAL_PAYMENT_LABEL = "Pago Total";

    public static final String DUE_DATE_LABEL = "Pagar antes de";

    public static final String MINIMUM_PAYMENT_LABEL = "Pago mínimo";

    public static final String PERIOD_SEPARATOR = "-";

    public static final String KEY_DETAILS_TITLE = TextNormalizer.key(DETAILS_TITLE);

    public static final String KEY_SUMMARY_TITLE = TextNormalizer.key(SUMMARY_TITLE);

    public static final String KEY_STATEMENT_IN = TextNormalizer.key(STATEMENT_IN_LABEL);

    public static final String KEY_CURRENCY = TextNormalizer.key(CURRENCY_LABEL);

    public static final String KEY_CARD = TextNormalizer.key(CARD_LABEL);

    public static final String KEY_DEBT = TextNormalizer.key(DEBT_LABEL);

    public static final String KEY_CREDIT_LIMIT = TextNormalizer.key(CREDIT_LIMIT_LABEL);

    public static final String KEY_AVAILABLE = TextNormalizer.key(AVAILABLE_LABEL);

    public static final String KEY_BILLED_PERIOD = TextNormalizer.key(BILLED_PERIOD_LABEL);

    public static final String KEY_TOTAL_PAYMENT = TextNormalizer.key(TOTAL_PAYMENT_LABEL);

    public static final String KEY_DUE_DATE = TextNormalizer.key(DUE_DATE_LABEL);

    public static final String KEY_MINIMUM_PAYMENT = TextNormalizer.key(MINIMUM_PAYMENT_LABEL);

    /**
     * The summary box lines ({@code Resumen saldo total}) and the figure each one feeds.
     */
    public static final Map<String, CardFigure> SUMMARY_LINES = Map.ofEntries(
            Map.entry(TextNormalizer.key("Saldo anterior"), CardFigure.PREVIOUS_BALANCE),
            Map.entry(TextNormalizer.key("Compras del mes"), CardFigure.NEW_CHARGES),
            Map.entry(TextNormalizer.key("Intereses de mora"), CardFigure.LATE_INTEREST),
            Map.entry(TextNormalizer.key("Intereses corrientes"), CardFigure.CURRENT_INTEREST),
            Map.entry(TextNormalizer.key("Avances"), CardFigure.ADVANCES),
            Map.entry(TextNormalizer.key("Otros cargos"), CardFigure.OTHER_CHARGES),
            Map.entry(TextNormalizer.key("Pagos / abonos"), CardFigure.PAYMENTS),
            Map.entry(TextNormalizer.key("Saldo a favor"), CardFigure.CREDIT_BALANCE));

    /**
     * Figures printed with a sign that has no meaning for them: a negative one fails loudly.
     */
    public static final List<CardFigure> NEVER_NEGATIVE = List.of(CardFigure.NEW_CHARGES, CardFigure.LATE_INTEREST,
            CardFigure.CURRENT_INTEREST, CardFigure.ADVANCES, CardFigure.OTHER_CHARGES, CardFigure.CREDIT_BALANCE,
            CardFigure.PRINTED_DEBT, CardFigure.TOTAL_PAYMENT, CardFigure.MINIMUM_PAYMENT);

    /**
     * Figures every summary page must print.
     */
    public static final List<CardFigure> REQUIRED = List.of(CardFigure.PREVIOUS_BALANCE, CardFigure.NEW_CHARGES,
            CardFigure.LATE_INTEREST, CardFigure.CURRENT_INTEREST, CardFigure.ADVANCES, CardFigure.OTHER_CHARGES,
            CardFigure.PAYMENTS, CardFigure.CREDIT_BALANCE, CardFigure.PRINTED_DEBT, CardFigure.TOTAL_PAYMENT,
            CardFigure.MINIMUM_PAYMENT);

    /**
     * The card digits are printed at the top right: x and y of the header, with a margin.
     */
    public static final double HEADER_MIN_X = 400.0;

    public static final double HEADER_MAX_Y = 100.0;

    /**
     * Words left of this x belong to the "Cupo de tu tarjeta" block, words from it on to the payment information block
     * (its labels start near 287, the period line near 260 when it prints both years, and the credit block ends well
     * before 250).
     */
    public static final double PAYMENT_BLOCK_X = 250.0;

    /**
     * The summary box ("Resumen saldo total") lies between these x: its subtotals sit at about 44 (left of the box) and
     * the "Detalle del pago mínimo" block at 320 and beyond (right of it); both are ignored.
     */
    public static final double SUMMARY_BOX_MIN_X = 98.0;

    public static final double SUMMARY_BOX_MAX_X = 315.0;

    public static final Pattern CARD_DIGITS = Pattern.compile("\\*+(\\d{4})");

    public static final Pattern DAY = Pattern.compile("\\d{1,2}");

    public static final Pattern YEAR = Pattern.compile("\\d{4}");

    public static final int PERIOD_WORDS = 6;

    public static final int PERIOD_WORDS_WITH_START_YEAR = 7;

    /**
     * How many lines below its label the value of a summary label may be found.
     */
    public static final int VALUES_LINE_REACH = 3;
}
