package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * The movements that come back and what the balance would be if they keep coming back.
 *
 * @param currency        the currency of the ledger
 * @param payments        the recurring movements, the most frequent first
 * @param changes         what changed in the recurring charges, newest first
 * @param asOf            the day the projection starts from: the last movement of the range
 * @param startingBalance the balance of the savings accounts at their latest statements
 * @param projection      the projected balance for each of the days after {@code asOf}
 */
public record RecurringReport(Currency currency, List<RecurringPayment> payments, LocalDate asOf,
        Money startingBalance, List<ProjectionPoint> projection, List<RecurringChange> changes) {

    public RecurringReport {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(asOf, "asOf");
        Objects.requireNonNull(startingBalance, "startingBalance");
        payments = List.copyOf(payments);
        projection = List.copyOf(projection);
        changes = List.copyOf(changes);
    }
}
