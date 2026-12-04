package io.github.gerarc.arqueo.domain.transfer.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * A movement the matcher may pair.
 *
 * @param movementId     the movement
 * @param accountId      its account
 * @param date           booking date
 * @param amount         signed amount
 * @param descriptionKey normalised description key of the movement
 */
public record TransferCandidate(UUID movementId, UUID accountId, LocalDate date, Money amount,
        String descriptionKey) {

    public TransferCandidate {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(descriptionKey, "descriptionKey");
    }
}
