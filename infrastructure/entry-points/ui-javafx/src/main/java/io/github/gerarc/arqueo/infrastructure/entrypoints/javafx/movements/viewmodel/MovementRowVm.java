package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * One movement row, with the values to sort by (date, amount) and the texts to show. A blank balance text means
 * the statement printed no balance for the row.
 */
public record MovementRowVm(
        UUID movementId,
        UUID accountId,
        String accountLabel,
        LocalDate date,
        BigDecimal amount,
        String amountText,
        String description,
        String balanceText,
        String sourceText,
        String sourceTooltip,
        String sourceCopyValue,
        String typeText,
        boolean internalTransfer,
        boolean anomaly,
        String categoryText) {

    /** A row with every flag and no category text. */
    public MovementRowVm(UUID movementId, UUID accountId, String accountLabel, LocalDate date, BigDecimal amount,
            String amountText, String description, String balanceText, String sourceText, String sourceTooltip,
            String sourceCopyValue, String typeText, boolean internalTransfer, boolean anomaly) {
        this(movementId, accountId, accountLabel, date, amount, amountText, description, balanceText, sourceText,
                sourceTooltip, sourceCopyValue, typeText, internalTransfer, anomaly, "");
    }

    /** A row of an unclassified movement that is neither an internal transfer nor an anomaly. */
    public MovementRowVm(UUID movementId, UUID accountId, String accountLabel, LocalDate date, BigDecimal amount,
            String amountText, String description, String balanceText, String sourceText, String sourceTooltip,
            String sourceCopyValue) {
        this(movementId, accountId, accountLabel, date, amount, amountText, description, balanceText, sourceText,
                sourceTooltip, sourceCopyValue, "", false, false);
    }
}
