package io.github.gerarc.arqueo.domain.movement.api;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import java.util.UUID;

/** Tells how the balance of an account moved over a range of days. */
public interface GetBalanceHistoryServicePort {

    BalanceHistory getBalanceHistory(UUID accountId, DateRange range);
}
