package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.account.model.Account;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

/**
 * One card in one currency as its last statement left it. Empty means the statement does not say (or was read
 * before the app kept that figure), never zero.
 *
 * @param detailsRead false when nothing beyond the movements was read from the statement
 * @param cycles      how each cut was paid, newest first
 * @param deferred    what is still owed by instalments: total debt minus the minimum payment
 */
public record CardSnapshot(
        Account account,
        Currency currency,
        LocalDate cut,
        Optional<LocalDate> dueDate,
        Optional<Money> minimumPayment,
        Optional<Money> totalPayment,
        Optional<Money> creditLimit,
        Optional<Money> creditAvailable,
        boolean detailsRead,
        Optional<Money> deferred,
        List<DeferredPurchase> purchases,
        List<CardCycle> cycles) {

    public CardSnapshot {
        purchases = List.copyOf(purchases);
        cycles = List.copyOf(cycles);
    }
}
