package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** A live movement whose effective type is still unclassified. The description is the primary source's. */
public record UnclassifiedMovement(UUID movementId, UUID accountId, LocalDate date, Money amount,
        String description) {

    public UnclassifiedMovement {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(description, "description");
    }
}
