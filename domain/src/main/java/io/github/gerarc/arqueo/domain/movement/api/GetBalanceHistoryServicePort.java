package io.github.gerarc.arqueo.domain.movement.api;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;

import java.util.List;
import java.util.UUID;

/** Tells how the balance of an account moved over a range of days. */
public interface GetBalanceHistoryServicePort {

    /**
     * One balance history per currency the account has statements in for the range, ordered by currency code;
     * empty when it has none. A single-currency account gets one entry.
     */
    List<BalanceHistory> getBalanceHistory(UUID accountId, DateRange range);
}
