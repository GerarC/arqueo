package io.github.gerarc.arqueo.application.portfolio.usecase;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.utils.PortfolioCalculator;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Builds the portfolio from the reconciled portfolio snapshots of the brokerage accounts. */
public final class GetPortfolioUseCase implements GetPortfolioServicePort {

    private final StatementQueryPort statements;

    public GetPortfolioUseCase(StatementQueryPort statements) {
        this.statements = Objects.requireNonNull(statements, "statements");
    }

    @Override
    public Optional<Portfolio> getPortfolio() {
        Set<String> read = new HashSet<>();
        List<PortfolioSnapshot> snapshots = new ArrayList<>();
        for (StatementOverview overview : statements.findOverviews()) {
            boolean usable = overview.account().kind() == AccountKind.BROKERAGE
                    && overview.reconciliation() == ReconciliationStatus.RECONCILED;
            // A document may hold several statements: it is read once.
            if (usable && read.add(overview.sha256())) {
                statements.findBySha256(overview.sha256()).stream()
                        .filter(PortfolioSnapshot.class::isInstance).map(PortfolioSnapshot.class::cast)
                        .forEach(snapshots::add);
            }
        }
        return PortfolioCalculator.calculate(snapshots);
    }
}
