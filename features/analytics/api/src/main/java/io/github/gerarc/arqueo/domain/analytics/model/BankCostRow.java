package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.account.model.Account;

import java.util.Currency;
import java.util.Optional;

/**
 * What one account earned and was charged in one year and currency. Charges are negative. Empty means nothing
 * says it, never zero.
 */
public record BankCostRow(
        int year,
        Account account,
        Currency currency,
        Optional<Money> interestEarned,
        Optional<Money> investmentReturn,
        Optional<Money> interestCharged,
        Optional<Money> fees,
        Optional<Money> taxes) {
}
