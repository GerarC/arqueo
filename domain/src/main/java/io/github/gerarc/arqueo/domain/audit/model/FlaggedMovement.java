package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * A movement the audit lists: it has no type yet, or none of its sources is live.
 *
 * @param accountId   the account
 * @param date        booking date
 * @param amount      signed amount
 * @param type        its type
 * @param description description (empty when no source is live)
 */
public record FlaggedMovement(UUID accountId, LocalDate date, Money amount, TransactionType type,
        String description) {

    public FlaggedMovement {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(description, "description");
    }
}
