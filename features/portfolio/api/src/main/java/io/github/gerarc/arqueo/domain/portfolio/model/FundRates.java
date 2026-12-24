package io.github.gerarc.arqueo.domain.portfolio.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * The returns the newest statement of a fund prints, as printed: nothing is computed or compared here.
 *
 * @param label        the name of the fund
 * @param from         first day of the statement
 * @param to           last day of the statement
 * @param periodReturn net return of that period, in percent
 * @param windows      returns over longer windows, percent effective annual
 */
public record FundRates(String label, LocalDate from, LocalDate to, Optional<BigDecimal> periodReturn,
        List<FundWindowReturn> windows) {

    public FundRates {
        windows = List.copyOf(windows);
    }
}
