package io.github.gerarc.arqueo.domain.portfolio.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * The portfolio at the date of one statement, split by kind of position, in the currency of the portfolio.
 *
 * @param date   the date of the statement
 * @param equity shares
 * @param funds  collective investment funds
 * @param cash   cash held at the broker
 * @param total  the three added up
 */
public record PortfolioPoint(LocalDate date, BigDecimal equity, BigDecimal funds, BigDecimal cash, BigDecimal total) {

    public PortfolioPoint {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(equity, "equity");
        Objects.requireNonNull(funds, "funds");
        Objects.requireNonNull(cash, "cash");
        Objects.requireNonNull(total, "total");
    }
}
