package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.row;

/** A tax entry as the table stores it (every value as text). */
public record TaxEntryRecord(String id, int year, String block, String concept, String amount, String currency,
        String reference) {
}
