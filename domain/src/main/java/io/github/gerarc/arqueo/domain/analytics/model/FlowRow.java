package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The light read of one live movement. The type and the category are the effective ones. The description is the
 * primary source's; empty when none.
 */
public record FlowRow(UUID movementId, UUID accountId, LocalDate date, Money amount, TransactionType type,
        boolean inInternalTransfer, String description, Optional<UUID> categoryId) {

    public FlowRow {
        Objects.requireNonNull(categoryId, "categoryId");
    }

    /** A row with no category. */
    public FlowRow(UUID movementId, UUID accountId, LocalDate date, Money amount, TransactionType type,
            boolean inInternalTransfer, String description) {
        this(movementId, accountId, date, amount, type, inInternalTransfer, description, Optional.empty());
    }
}
