package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardRows;

import java.util.regex.Pattern;

/** Constants of {@link BancolombiaCardRows}. */
public final class BancolombiaCardRowsConstants {

    private BancolombiaCardRowsConstants() {
    }

    // Literals printed in the Bancolombia credit card statement (start of the description of each kind of row);
    // matched ignoring accents, case and spaces.
    public static final String PAYMENT_DESCRIPTION = "ABONO";

    public static final String FEE_DESCRIPTION = "CUOTA DE MANEJO";

    public static final String INTEREST_DESCRIPTION = "INTERESES CORRIENTES";

    // The document cuts these descriptions short ("... SALDO A FAVO"), so only their first two words are matched.
    public static final String MOVED_OUT_DESCRIPTION = "TRASLADO SALDO";

    public static final String MOVED_IN_DESCRIPTION = "APLICACION SALDO";

    public static final String REFUND_DESCRIPTION = "DEVOLUCION SALDO";

    public static final String KEY_PAYMENT = TextNormalizer.key(PAYMENT_DESCRIPTION);

    public static final String KEY_FEE = TextNormalizer.key(FEE_DESCRIPTION);

    public static final String KEY_INTEREST = TextNormalizer.key(INTEREST_DESCRIPTION);

    public static final String KEY_MOVED_OUT = TextNormalizer.key(MOVED_OUT_DESCRIPTION);

    public static final String KEY_MOVED_IN = TextNormalizer.key(MOVED_IN_DESCRIPTION);

    public static final String KEY_REFUND = TextNormalizer.key(REFUND_DESCRIPTION);

    public static final Pattern DATE = Pattern.compile("(\\d{2})/(\\d{2})/(\\d{4})");

    /**
     * An interest rate cell, with or without its percent sign (or the sign alone).
     */
    public static final Pattern RATE = Pattern.compile("\\d[\\d.,]*%?|%");

    /**
     * The date word starts about here; the position varies a little between files, so the range is generous.
     */
    public static final double DATE_MIN_X = 60.0;

    public static final double DATE_MAX_X = 130.0;

    /**
     * At most the authorization number comes before the date.
     */
    public static final int MAX_WORDS_BEFORE_DATE = 1;
}
