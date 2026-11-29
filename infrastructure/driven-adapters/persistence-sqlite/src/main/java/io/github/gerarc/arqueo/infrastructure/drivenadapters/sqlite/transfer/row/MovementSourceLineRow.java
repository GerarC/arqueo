package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.row;

/** One live source of a movement; the movement columns repeat on every row. */
public record MovementSourceLineRow(String movementId, String accountId, String bookingDate, String amount,
        String currency, String description, String balanceAfter, String balanceCurrency, String sha256, int page,
        int line) {
}
