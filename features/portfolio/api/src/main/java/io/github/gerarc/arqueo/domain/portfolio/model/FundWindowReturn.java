package io.github.gerarc.arqueo.domain.portfolio.model;

import java.math.BigDecimal;

/** A return the fund reports for a window, percent effective annual. */
public record FundWindowReturn(String window, BigDecimal percent) {
}
