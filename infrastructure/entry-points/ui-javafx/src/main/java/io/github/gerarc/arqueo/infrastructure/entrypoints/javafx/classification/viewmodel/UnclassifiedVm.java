package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel;

import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** One movement without an effective type or category; the movement is kept for the dialogs. */
public record UnclassifiedVm(
        UUID movementId,
        LocalDate date,
        String dateText,
        BigDecimal amount,
        String amountText,
        String accountLabel,
        String description,
        UnclassifiedMovement movement) {
}
