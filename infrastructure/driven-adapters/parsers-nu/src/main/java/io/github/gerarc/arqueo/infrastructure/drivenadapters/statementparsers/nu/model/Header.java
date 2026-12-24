package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

public record Header(StatementPeriod period, int page, Term dueDate) {
}
