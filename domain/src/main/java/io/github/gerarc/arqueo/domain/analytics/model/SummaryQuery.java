package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.Currency;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * A request for an analytics report of one currency in a range of days, optionally limited to some accounts.
 *
 * @param currency the currency of the ledger
 * @param range    the days to look at
 * @param accounts the accounts to look at; empty means every account
 */
public record SummaryQuery(Currency currency, DateRange range, Set<UUID> accounts) {

    public SummaryQuery {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(range, "range");
        accounts = Set.copyOf(accounts);
    }

    /** A request for every account. */
    public SummaryQuery(Currency currency, DateRange range) {
        this(currency, range, Set.of());
    }

    /** Whether the account is inside the request. */
    public boolean includes(UUID accountId) {
        return accounts.isEmpty() || accounts.contains(accountId);
    }
}
