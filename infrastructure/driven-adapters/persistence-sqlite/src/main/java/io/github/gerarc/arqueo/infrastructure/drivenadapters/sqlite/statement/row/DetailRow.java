package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row;

/** A row of the {@code movement_detail} table; every column but the source id is null when not printed. */
public record DetailRow(
        String sourceId,
        Integer installment,
        Integer installments,
        String pendingAmount,
        String pendingCurrency,
        String monthlyRate,
        String annualRate) {
}
