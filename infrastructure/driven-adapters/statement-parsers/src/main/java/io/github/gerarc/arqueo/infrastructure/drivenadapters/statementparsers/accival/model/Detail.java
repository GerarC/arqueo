package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;

import java.util.List;
import java.util.Map;

public record Detail(Map<Section, SourcedMoney> totals, CashAccount cash, List<PortfolioPosition> equities,
        List<FundRow> funds) {
}
