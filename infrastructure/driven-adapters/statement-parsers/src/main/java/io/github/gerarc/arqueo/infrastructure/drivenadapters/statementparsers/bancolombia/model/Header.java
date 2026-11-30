package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

// ---------------------------------------------------------------- summary box

/** What the page header and the figures under it print: account, period, unit value, return and fee. */
public record Header(Account account, StatementPeriod period, SourcedDecimal unitValue,
        SourcedDecimal netReturn, SourcedDecimal annualFee) {
}
