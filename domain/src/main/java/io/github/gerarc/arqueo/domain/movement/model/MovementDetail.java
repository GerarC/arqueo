package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Everything known about one movement, including every place it appears (ADR 0018: the primary source first).
 *
 * @param movementId       the movement
 * @param accountId        its account
 * @param date             booking date
 * @param amount           signed amount
 * @param type             its type, {@code UNCLASSIFIED} until classification exists
 * @param kind             how the analytics count it: income, expense, internal or investment
 * @param internalTransfer whether it is one side of an active internal transfer
 * @param sources          the statements it appears in, the primary one first
 * @param categoryId       its effective category, when it has one
 */
public record MovementDetail(UUID movementId, UUID accountId, LocalDate date, Money amount, TransactionType type,
        FlowKind kind, boolean internalTransfer, List<MovementSourceDetail> sources,
        Optional<UUID> categoryId) {

    public MovementDetail {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(categoryId, "categoryId");
        sources = List.copyOf(sources);
    }

    /** A movement with no category. */
    public MovementDetail(UUID movementId, UUID accountId, LocalDate date, Money amount, TransactionType type,
            FlowKind kind, boolean internalTransfer, List<MovementSourceDetail> sources) {
        this(movementId, accountId, date, amount, type, kind, internalTransfer, sources, Optional.empty());
    }
}
