package io.github.gerarc.arqueo.domain.movement.model;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * How the balance of an account moved over a range of days.
 *
 * @param accountId the account
 * @param points    balance points sorted by date, at most one per day
 */
public record BalanceHistory(UUID accountId, List<BalancePoint> points) {

    public BalanceHistory {
        Objects.requireNonNull(accountId, "accountId");
        points = List.copyOf(points);
    }
}
