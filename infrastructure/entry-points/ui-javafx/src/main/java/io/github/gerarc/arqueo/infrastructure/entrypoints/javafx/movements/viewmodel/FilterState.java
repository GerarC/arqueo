package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel;

import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * The filters the user has chosen, kept by the presenter so a rebuilt window can show them again. Empty dates
 * mean the whole year; an empty account means all accounts.
 */
public record FilterState(
        String text,
        MovementDirection direction,
        Optional<LocalDate> from,
        Optional<LocalDate> to,
        Optional<UUID> accountId) {

    public static FilterState none() {
        return new FilterState("", MovementDirection.ALL, Optional.empty(), Optional.empty(), Optional.empty());
    }
}
