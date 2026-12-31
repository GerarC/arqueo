package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.util.Locale;
import java.util.regex.Pattern;

/** Constants of the older layout of the Bancolombia credit card statement (2024 and before). */
public final class BancolombiaLegacyCardConstants {

    private BancolombiaLegacyCardConstants() {
    }

    public static final String PARSER_ID = "bancolombia-card-legacy";

    // Literals printed in the older credit card statement; matched ignoring accents, case and spaces.
    public static final String PAYMENT_COUPON_LABEL = "CUPÓN DE PAGO EN";

    public static final String TOTAL_DUE_LABEL = "Pagos total";

    public static final String MINIMUM_LABEL = "Pago mínimo";

    public static final String VALUE_COLUMN_LABEL = "Valor Original";

    public static final String PERIOD_FROM_LABEL = "Desde:";

    public static final String PERIOD_TO_LABEL = "Hasta:";

    /** Description of a cash advance row; its commission row ("COMISION AVANCE ...") is a fee. */
    public static final String ADVANCE_DESCRIPTION = "AVANCE";

    public static final String ADVANCE_FEE_DESCRIPTION = "COMISION AVANCE";

    public static final String KEY_ADVANCE = TextNormalizer.key(ADVANCE_DESCRIPTION);

    public static final String KEY_ADVANCE_FEE = TextNormalizer.key(ADVANCE_FEE_DESCRIPTION);

    public static final String KEY_PAYMENT_COUPON = TextNormalizer.key(PAYMENT_COUPON_LABEL);

    public static final String KEY_TOTAL_DUE = TextNormalizer.key(TOTAL_DUE_LABEL);

    public static final String KEY_MINIMUM = TextNormalizer.key(MINIMUM_LABEL);

    public static final String KEY_VALUE_COLUMN = TextNormalizer.key(VALUE_COLUMN_LABEL);

    /** Amounts are printed English style ({@code 1,234.56}); a negative one carries a trailing minus. */
    public static final Locale AMOUNT_LOCALE = Locale.US;

    public static final String NEGATIVE_SUFFIX = "-";

    /** A printed amount: always two decimals, thousands separated by commas, optionally with the trailing minus. */
    public static final Pattern AMOUNT = Pattern.compile("\\d{1,3}(,\\d{3})*\\.\\d{2}-?|\\d+\\.\\d{2}-?");

    /** The "Resumen Saldo Total" box: labels start near 215 and amounts end near 390. */
    public static final double TOTAL_BOX_MIN_X = 205.0;

    public static final double TOTAL_BOX_MAX_X = 400.0;

    /** The "Resumen Pago Mínimo" box starts near 420. */
    public static final double MINIMUM_BOX_MIN_X = 415.0;

    /** The credit limit and availability sit in the left block, left of the "Cupo de Avances" column (near 210). */
    public static final double CREDIT_BLOCK_MAX_X = 200.0;

    /** How many lines below its label the value of a credit block label may be found. */
    public static final int CREDIT_VALUE_REACH = 2;

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(new Institution("bancolombia"), "Bancolombia", "Bancol", AccountKind.CREDIT_CARD);
}
