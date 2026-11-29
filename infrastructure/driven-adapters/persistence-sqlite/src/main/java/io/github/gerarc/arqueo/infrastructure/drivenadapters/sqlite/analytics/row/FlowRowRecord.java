package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.row;

/** A live movement as the analytics read it; the description is the primary source's. */
public record FlowRowRecord(String movementId, String accountId, String bookingDate, String amount,
        String currency, String type, boolean inTransfer, String description) {
}
