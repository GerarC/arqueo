package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.time.LocalDate;
import java.util.UUID;

/** The light read of one live movement. The description is the primary source's; empty when none. */
public record FlowRow(UUID movementId, UUID accountId, LocalDate date, Money amount, TransactionType type,
        boolean inInternalTransfer, String description) {
}
