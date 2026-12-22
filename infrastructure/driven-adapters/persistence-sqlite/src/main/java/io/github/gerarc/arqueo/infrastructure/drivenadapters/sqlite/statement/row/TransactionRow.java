package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A movement source joined with its movement, as read; the balance columns are null when absent. */
public record TransactionRow(
        String bookingDate,
        String amount,
        String currency,
        String type,
        int page,
        int line,
        String description,
        String balanceAfter,
        String balanceCurrency,
        DetailRow detail) {

    public TransactionRow(String bookingDate, String amount, String currency, String type, int page, int line,
            String description, String balanceAfter, String balanceCurrency) {
        this(bookingDate, amount, currency, type, page, line, description, balanceAfter, balanceCurrency, null);
    }
}
