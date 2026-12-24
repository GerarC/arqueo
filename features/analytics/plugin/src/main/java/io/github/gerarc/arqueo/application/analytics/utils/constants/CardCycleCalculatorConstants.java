package io.github.gerarc.arqueo.application.analytics.utils.constants;

import java.math.BigDecimal;

/** Constants of the card cycle calculator. */
public final class CardCycleCalculatorConstants {

    private CardCycleCalculatorConstants() {
    }

    /** Days a statement may start after the cut before it and still be the next one. */
    public static final int NEXT_CUT_GAP_DAYS = 5;

    /** A payment this close above the minimum is a minimum payment. */
    public static final BigDecimal MINIMUM_MARGIN = BigDecimal.ONE;

    /** Cuts shown per card. */
    public static final int CYCLES_SHOWN = 12;
}
