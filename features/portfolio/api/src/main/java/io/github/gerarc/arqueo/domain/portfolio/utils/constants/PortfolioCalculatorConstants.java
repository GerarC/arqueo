package io.github.gerarc.arqueo.domain.portfolio.utils.constants;

import io.github.gerarc.arqueo.domain.statement.model.PositionKind;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/** Constants of PortfolioCalculator. */
public final class PortfolioCalculatorConstants {

    private PortfolioCalculatorConstants() {
    }

    public static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    /** Decimals of a percentage. */
    public static final int PERCENT_SCALE = 2;

    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    /** The order of the kinds in the holdings: shares, then funds, then cash. */
    public static final List<PositionKind> KIND_ORDER =
            List.of(PositionKind.EQUITY, PositionKind.FUND, PositionKind.CASH_ACCOUNT);
}
