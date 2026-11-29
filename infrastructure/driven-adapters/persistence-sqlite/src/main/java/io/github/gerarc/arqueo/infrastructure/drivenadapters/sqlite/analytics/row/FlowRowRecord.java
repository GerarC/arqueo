package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.analytics.row;

/** A live movement as the analytics read it: the effective type and category (null when none) and the description of the primary source. */
public record FlowRowRecord(String movementId, String accountId, String bookingDate, String amount,
        String currency, String type, boolean inTransfer, String description, String categoryId) {
}
