package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuCardRows;

import java.util.Currency;
import java.util.regex.Pattern;

/** Constants of {@link NuCardRows}. */
public final class NuCardRowsConstants {

    private NuCardRowsConstants() {
    }

    public static final Currency COP = Currency.getInstance("COP");

    public static final Pattern DAY = Pattern.compile("\\d{1,2}");

    public static final Pattern YEAR = Pattern.compile("\\d{4}");

    public static final Pattern INSTALLMENT = Pattern.compile("\\d+/\\d+");

    public static final Pattern RATE = Pattern.compile("\\d+(\\.\\d+)?%");

    public static final Pattern PAGE_COUNTER = Pattern.compile("\\d+/\\d+");

    // Literals printed in the Nu Colombia credit card statement; matched ignoring accents, case and spaces.
    public static final String COMPANY = "Nu Colombia Compañía de Financiamiento";

    public static final String SECOND_HEADER = "del mes";

    public static final String MINIMUM_PAYMENT_LABEL = "Pago mínimo";

    public static final String PAYMENT_DESCRIPTION = "Pago";

    public static final String FEE_DESCRIPTION = "Cobro por cuota de manejo";

    public static final String CAPITAL_LABEL = "A capital";

    public static final String INTEREST_LABEL = "A intereses";

    public static final String FEES_LABEL = "A cargos y comisiones";

    public static final String SUB_LINE_MARK = "↪";

    public static final String EMPTY_CELL = "-";

    public static final String[] HEADER = {"Fecha", "Descripción", "Valor", "Cuotas", "Valor", "Interés", "Total",
        "Restante"};

    public static final String KEY_COMPANY = TextNormalizer.key(COMPANY);

    public static final String KEY_SECOND_HEADER = TextNormalizer.key(SECOND_HEADER);

    public static final String KEY_MINIMUM_PAYMENT = TextNormalizer.key(MINIMUM_PAYMENT_LABEL);

    public static final String KEY_PAYMENT = TextNormalizer.key(PAYMENT_DESCRIPTION);

    public static final String KEY_FEE = TextNormalizer.key(FEE_DESCRIPTION);

    public static final String KEY_CAPITAL = TextNormalizer.key(CAPITAL_LABEL);

    public static final String KEY_INTEREST = TextNormalizer.key(INTEREST_LABEL);

    public static final String KEY_FEES = TextNormalizer.key(FEES_LABEL);

    /** Lines whose vertical position is below this are the page footer. */
    public static final double FOOTER_Y = 840.0;

    /** A day or a year is printed to the left of this x. */
    public static final double DAY_X_MAX = 45.0;

    /** How far to the left of a header a value in its column may start. */
    public static final double COLUMN_MARGIN = 8.0;

    public static final int COL_DESCRIPTION = 1;

    public static final int COL_VALUE = 2;

    public static final int COL_INSTALLMENTS = 3;

    public static final int COL_MONTH_VALUE = 4;

    public static final int COL_INTEREST = 5;

    public static final int COL_TOTAL = 6;

    public static final int COL_REMAINING = 7;

    public static final int COLUMNS = 8;
}
