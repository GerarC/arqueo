package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A row of a top list. */
public record RankedVm(java.util.UUID movementId, java.util.UUID accountId, LocalDate date, String dateText,
        String accountLabel, String description, BigDecimal amount) {
}
