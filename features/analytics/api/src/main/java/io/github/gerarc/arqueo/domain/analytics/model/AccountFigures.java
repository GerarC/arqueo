package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * What the newest statement of an account says about it, besides its movements.
 *
 * @param asOf           the last day of that statement
 * @param averageBalance the average balance, when the statement prints it
 * @param rates          the rates it pays, when the statement prints them
 */
public record AccountFigures(LocalDate asOf, Optional<Money> averageBalance, List<AccountRate> rates) {

    public AccountFigures {
        rates = List.copyOf(rates);
    }
}
