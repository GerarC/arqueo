package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.viewmodel;

import java.time.LocalDate;
import java.util.UUID;

/** One internal transfer as the screen shows it; the texts are already formatted. */
public record InternalTransferVm(
        UUID matchId,
        LocalDate date,
        String dateText,
        String amountText,
        String fromAccount,
        String toAccount,
        String descriptionOut,
        String descriptionIn) {
}
