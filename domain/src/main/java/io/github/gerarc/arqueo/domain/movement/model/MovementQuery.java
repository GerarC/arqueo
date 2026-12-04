package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A request for the movements of one account, or of all accounts, in a range of days.
 *
 * @param accountId the account, or empty for all accounts
 * @param range     inclusive days; a movement belongs to the range by its own date
 * @param filter    extra narrowing
 */
public record MovementQuery(Optional<UUID> accountId, DateRange range, MovementFilter filter) {

    public MovementQuery {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(range, "range");
        Objects.requireNonNull(filter, "filter");
    }
}
