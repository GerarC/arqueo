package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.UUID;

/** A movement in a top list. */
public record RankedMovement(UUID movementId, UUID accountId, LocalDate date, Money amount, String description) {
}
