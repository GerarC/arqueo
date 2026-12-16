package io.github.gerarc.arqueo.application.planning.utils.constants;

import java.math.BigDecimal;

/** Constants of the budget evaluation. */
public final class BudgetCalculatorConstants {

    /** From this share of the cap a budget is in alert (80 %). */
    public static final BigDecimal ALERT_FROM = new BigDecimal("0.8");

    /** Decimals of a share (0.8000 is 80 %). */
    public static final int SHARE_SCALE = 4;

    private BudgetCalculatorConstants() {
    }
}
