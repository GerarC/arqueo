package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/**
 * A row of the portfolio_position table, as stored. Quantity, unit price and acquisition date are null when the
 * document does not print them; the unit price is an amount in the currency of the row.
 */
public record PositionRow(
        String id,
        String statementId,
        int ordinal,
        String kind,
        String label,
        String quantity,
        String unitPrice,
        String costPrice,
        String acquiredOn,
        String amount,
        String currency,
        int page,
        int line) {
}
