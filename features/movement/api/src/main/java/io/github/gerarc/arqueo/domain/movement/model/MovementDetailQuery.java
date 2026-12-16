package io.github.gerarc.arqueo.domain.movement.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Asks for the detail of one movement. The account and the booking date are known to whoever shows the movement and
 * let the store find it without scanning everything.
 *
 * @param movementId the movement
 * @param accountId  its account
 * @param date       its booking date
 */
public record MovementDetailQuery(UUID movementId, UUID accountId, LocalDate date) {

    public MovementDetailQuery {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
    }
}
