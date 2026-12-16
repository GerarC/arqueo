package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public record Movements(List<Transaction> transactions, BigDecimal credits, BigDecimal debits,
        BigDecimal tax, Optional<SourcedMoney> yield) {
}
