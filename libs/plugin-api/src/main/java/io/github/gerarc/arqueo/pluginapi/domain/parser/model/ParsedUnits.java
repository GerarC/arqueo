package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * The units of an investment fund (contract 4).
 *
 * @param openingUnits     units held at the start of the period
 * @param openingAt        where they were read
 * @param closingUnits     units held at the end
 * @param closingAt        where they were read
 * @param unitValue        value of one unit at the end, with the printed precision
 * @param unitValueAt      where it was read
 * @param netReturnPercent net return of the period, when printed
 * @param annualFeePercent yearly commission, when printed
 */
public record ParsedUnits(BigDecimal openingUnits, Position openingAt, BigDecimal closingUnits, Position closingAt,
        BigDecimal unitValue, Position unitValueAt, Optional<ParsedPercent> netReturnPercent,
        Optional<ParsedPercent> annualFeePercent) {

    public ParsedUnits {
        Objects.requireNonNull(openingUnits, "openingUnits");
        Objects.requireNonNull(openingAt, "openingAt");
        Objects.requireNonNull(closingUnits, "closingUnits");
        Objects.requireNonNull(closingAt, "closingAt");
        Objects.requireNonNull(unitValue, "unitValue");
        Objects.requireNonNull(unitValueAt, "unitValueAt");
        Objects.requireNonNull(netReturnPercent, "netReturnPercent");
        Objects.requireNonNull(annualFeePercent, "annualFeePercent");
    }
}
