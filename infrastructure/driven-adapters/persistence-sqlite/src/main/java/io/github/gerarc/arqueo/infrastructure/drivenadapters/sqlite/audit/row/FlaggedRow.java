package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.audit.row;

/** A movement the audit lists, as stored; the description is empty when no source is live. */
public record FlaggedRow(String accountId, String bookingDate, String amount, String currency, String type,
        String description) {
}
