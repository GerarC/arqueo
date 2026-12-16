package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * One line of one stored statement, joined with the movement it recognises. The same movement has one
 * line for every statement that lists it.
 *
 * @param statementId      the statement
 * @param documentId       the document of the statement
 * @param sha256           SHA-256 of the file
 * @param periodFrom       first day of the statement period (orders the statements)
 * @param rowOrdinal       position of the line in the statement, from 0
 * @param movementId       the movement the line belongs to
 * @param accountId        the account
 * @param date             booking date of the movement
 * @param amount           signed amount of the movement
 * @param description      description as this statement prints it
 * @param balanceAfter     balance after the line, when the statement prints one
 * @param source           page and line in the file
 * @param type             type of the movement ({@code UNCLASSIFIED} until classification exists)
 * @param internalTransfer whether the movement is one side of an active internal transfer
 * @param categoryId       effective category of the movement, when it has one
 */
public record StatementLine(
        UUID statementId,
        UUID documentId,
        String sha256,
        LocalDate periodFrom,
        int rowOrdinal,
        UUID movementId,
        UUID accountId,
        LocalDate date,
        Money amount,
        String description,
        Optional<Money> balanceAfter,
        SourceRef source,
        TransactionType type,
        boolean internalTransfer,
        Optional<UUID> categoryId) {

    public StatementLine {
        Objects.requireNonNull(statementId, "statementId");
        Objects.requireNonNull(documentId, "documentId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(periodFrom, "periodFrom");
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(balanceAfter, "balanceAfter");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
    }

    /** A line with a type and no category. */
    public StatementLine(UUID statementId, UUID documentId, String sha256, LocalDate periodFrom, int rowOrdinal,
            UUID movementId, UUID accountId, LocalDate date, Money amount, String description,
            Optional<Money> balanceAfter, SourceRef source, TransactionType type, boolean internalTransfer) {
        this(statementId, documentId, sha256, periodFrom, rowOrdinal, movementId, accountId, date, amount,
                description, balanceAfter, source, type, internalTransfer, Optional.empty());
    }

    /** A line of a movement that is unclassified and not part of an internal transfer. */
    public StatementLine(UUID statementId, UUID documentId, String sha256, LocalDate periodFrom, int rowOrdinal,
            UUID movementId, UUID accountId, LocalDate date, Money amount, String description,
            Optional<Money> balanceAfter, SourceRef source) {
        this(statementId, documentId, sha256, periodFrom, rowOrdinal, movementId, accountId, date, amount,
                description, balanceAfter, source, TransactionType.UNCLASSIFIED, false, Optional.empty());
    }
}
