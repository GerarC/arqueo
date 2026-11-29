package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.Objects;

/** One row of the income-tax table: from this many UVT of taxable income the marginal rate applies. */
public record TaxBracket(BigDecimal fromUvt, BigDecimal marginalPercent) {

    public TaxBracket {
        Objects.requireNonNull(fromUvt, "fromUvt");
        Objects.requireNonNull(marginalPercent, "marginalPercent");
    }
}
