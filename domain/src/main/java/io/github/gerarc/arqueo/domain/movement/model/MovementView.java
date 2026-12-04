package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A movement as a list shows it. Description and balance are those of the primary source.
 *
 * @param movementId       the movement
 * @param accountId        the account
 * @param date             booking date
 * @param amount           signed amount
 * @param description      description of the primary source
 * @param balanceAfter     balance after the movement in the primary source, when it prints one
 * @param sources          every place the movement appears, the primary source first (ADR 0018)
 * @param type             its type ({@code UNCLASSIFIED} until classification exists)
 * @param internalTransfer whether it is one side of an active internal transfer
 * @param anomaly          whether its amount is unusually large for its kind (ADR 0027)
 * @param categoryId       its effective category, when it has one
 */
public record MovementView(
        UUID movementId,
        UUID accountId,
        LocalDate date,
        Money amount,
        String description,
        Optional<Money> balanceAfter,
        List<SourceRef> sources,
        TransactionType type,
        boolean internalTransfer,
        boolean anomaly,
        Optional<UUID> categoryId) {

    public MovementView {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(balanceAfter, "balanceAfter");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
        sources = List.copyOf(sources);
        if (sources.isEmpty()) {
            throw new IllegalArgumentException("a movement has at least one source");
        }
    }

    /** A movement with a type and no category. */
    public MovementView(UUID movementId, UUID accountId, LocalDate date, Money amount, String description,
            Optional<Money> balanceAfter, List<SourceRef> sources, TransactionType type, boolean internalTransfer,
            boolean anomaly) {
        this(movementId, accountId, date, amount, description, balanceAfter, sources, type, internalTransfer, anomaly,
                Optional.empty());
    }

    /** An unclassified movement that is not part of an internal transfer and is not an anomaly. */
    public MovementView(UUID movementId, UUID accountId, LocalDate date, Money amount, String description,
            Optional<Money> balanceAfter, List<SourceRef> sources) {
        this(movementId, accountId, date, amount, description, balanceAfter, sources, TransactionType.UNCLASSIFIED,
                false, false, Optional.empty());
    }

    /** The same movement marked (or not) as an anomaly. */
    public MovementView withAnomaly(boolean value) {
        return new MovementView(movementId, accountId, date, amount, description, balanceAfter, sources, type,
                internalTransfer, value, categoryId);
    }
}
