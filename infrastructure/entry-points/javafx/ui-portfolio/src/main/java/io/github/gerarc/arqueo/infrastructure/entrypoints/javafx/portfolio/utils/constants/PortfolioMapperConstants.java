package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Constants of PortfolioMapper. */
public final class PortfolioMapperConstants {

    private PortfolioMapperConstants() {
    }

    public static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    public static final int PERCENT_SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
}
