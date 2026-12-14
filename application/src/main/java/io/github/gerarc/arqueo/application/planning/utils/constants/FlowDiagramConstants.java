package io.github.gerarc.arqueo.application.planning.utils.constants;

import java.math.BigDecimal;

/** Constants of the flow diagram. */
public final class FlowDiagramConstants {

    /** A category below this share of its side's total is grouped into "other" (3 %). */
    public static final BigDecimal MIN_SHARE = new BigDecimal("0.03");

    public static final String TOTAL_KEY = "total";
    public static final String SAVING_KEY = "saving";
    public static final String DEFICIT_KEY = "deficit";
    public static final String OTHER_INCOME_KEY = "income:other";
    public static final String OTHER_SPENDING_KEY = "spending:other";
    public static final String INCOME_PREFIX = "income:";
    public static final String SPENDING_PREFIX = "spending:";
    /** The key suffix of the movements that have no category. */
    public static final String NO_CATEGORY = "none";

    private FlowDiagramConstants() {
    }
}
