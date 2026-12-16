package io.github.gerarc.arqueo.application.portfolio.usecase;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.utils.PortfolioCalculator;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Builds the portfolio from the reconciled snapshots of the brokerage accounts and the statements of the funds. */
public final class GetPortfolioUseCase implements GetPortfolioServicePort {

    private final StatementQueryPort statements;
    private final AccountQueryPort accounts;

    public GetPortfolioUseCase(StatementQueryPort statements, AccountQueryPort accounts) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.accounts = Objects.requireNonNull(accounts, "accounts");
    }

    @Override
    public Optional<Portfolio> getPortfolio() {
        Set<String> read = new HashSet<>();
        List<PortfolioSnapshot> snapshots = new ArrayList<>();
        List<FundStatement> funds = new ArrayList<>();
        for (StatementOverview overview : statements.findOverviews()) {
            AccountKind kind = overview.account().kind();
            boolean usable = (kind == AccountKind.BROKERAGE || kind == AccountKind.INVESTMENT_FUND)
                    && overview.reconciliation() == ReconciliationStatus.RECONCILED;
            // A document may hold several statements: it is read once.
            if (usable && read.add(overview.sha256())) {
                for (Statement statement : statements.findBySha256(overview.sha256())) {
                    if (statement.reconciliation() != ReconciliationStatus.RECONCILED) {
                        continue;
                    }
                    if (statement instanceof PortfolioSnapshot snapshot) {
                        snapshots.add(snapshot);
                    } else if (statement instanceof FundStatement fund) {
                        funds.add(fund);
                    }
                }
            }
        }
        return PortfolioCalculator.calculate(snapshots, funds, accounts.findAliases());
    }
}
