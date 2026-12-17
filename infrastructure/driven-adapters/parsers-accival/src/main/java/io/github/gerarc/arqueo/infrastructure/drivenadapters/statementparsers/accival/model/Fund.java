package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.List;
import java.util.Map;

/** Everything one fund page prints that the parser needs. */
public record Fund(Account account, StatementPeriod period, SourcedDecimal unitValue, SourcedDecimal netReturn,
        SourcedDecimal annualFee, Map<String, Concept> concepts, List<Row> rows) {
}
