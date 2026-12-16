package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

public record HeaderValues(String accountNumber, StatementPeriod period) {
}
