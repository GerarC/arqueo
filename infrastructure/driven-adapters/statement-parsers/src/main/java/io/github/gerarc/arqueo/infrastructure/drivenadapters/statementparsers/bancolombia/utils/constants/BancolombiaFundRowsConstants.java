package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaFundRows;

import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.List;
import java.util.regex.Pattern;

/** Constants of {@link BancolombiaFundRows}. */
public final class BancolombiaFundRowsConstants {

    private BancolombiaFundRowsConstants() {
    }

    public static final Currency COP = Currency.getInstance("COP");

    // Movement codes printed in the Bancolombia fund statement; only the first word is compared (the rest may be cut).
    public static final String CODE_ADDITION = "ADICION";

    public static final String CODE_OPENING = "APERTURA";

    public static final String CODE_WITHDRAWAL = "RETIRO";

    public static final String CODE_WITHHOLDING = "RETEFTE";

    // Header words of the movements table and the label that opens the summary box below it.
    public static final List<String> HEADER_KEYS = List.of("MOVIMIENTOS", "SALDO", "FECHA", "TRANSACCION");

    public static final String SUMMARY_START = "SALDOANTERIOR";

    /** The date column is at the far left; the code starts after it, the amounts after the code. */
    public static final double DATE_MAX_X = 40.0;

    public static final double DESCRIPTION_MIN_X = 60.0;

    public static final double AMOUNTS_MIN_X = 300.0;

    public static final Pattern ROW_DATE = Pattern.compile("\\d{8}");

    public static final Pattern NUMBER = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d+|\\d+,\\d+");

    public static final DateTimeFormatter DATE = DateTimeFormatter.BASIC_ISO_DATE;

    public static final int AMOUNTS_PER_ROW = 3;
}
