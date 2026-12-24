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

    /** What the movement counts as. */
    public FlowKind kind() {
        if (inInternalTransfer) {
            return FlowKind.INTERNAL;
        }
        return switch (type) {
            case INTERNAL_TRANSFER, CARD_PAYMENT -> FlowKind.INTERNAL;
            case FUND_DEPOSIT, FUND_WITHDRAWAL -> FlowKind.INVESTMENT;
            case PAYROLL_INCOME -> FlowKind.INCOME;
            // A card refund comes back as a positive amount but it is a smaller expense, never income.
            case WITHHOLDING_TAX, FINANCIAL_TRANSACTION_TAX, MANAGEMENT_FEE, COMMISSION, CARD_INTEREST, CARD_REFUND ->
                    FlowKind.EXPENSE;
            // INTEREST and everything else follow the sign; a zero amount counts as an expense (adds nothing).
            default -> amount.signum() > 0 ? FlowKind.INCOME : FlowKind.EXPENSE;
        };
    }
}
