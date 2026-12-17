package io.github.gerarc.arqueo.domain.portfolio.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * What the fund statements say about one fund holding.
 *
 * @param units       units held at the date of the snapshot
 * @param unitValue   value of one unit at that date, with the precision the statement prints
 * @param capital     opening balance of the first statement plus the deposits minus the withdrawals of the statements
 *                    read
 * @param gain        the net yield of those statements added up (a loss is negative)
 * @param gainPercent the gain over the capital, in percent; empty when the capital is not positive
 */
public record FundReturn(BigDecimal units, BigDecimal unitValue, Money capital, Money gain, Optional<BigDecimal> gainPercent) {

    public FundReturn {
        Objects.requireNonNull(units, "units");
        Objects.requireNonNull(unitValue, "unitValue");
        Objects.requireNonNull(capital, "capital");
        Objects.requireNonNull(gain, "gain");
        Objects.requireNonNull(gainPercent, "gainPercent");
    }
}
