package io.github.gerarc.arqueo.domain.statement.model;

/**
 * A periodic statement issued by an institution. More kinds (cards, funds, portfolio) are added to the
 * {@code permits} clause together with their parsers.
 */
public sealed interface Statement extends SourceDocument permits AccountStatement {

    StatementPeriod period();

    ReconciliationStatus reconciliation();
}
