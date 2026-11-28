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
        String sourceCopyValue) {
}
