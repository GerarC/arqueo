package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.mapper;

import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioHolding;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HistoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HoldingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;

import java.math.BigDecimal;
import java.util.Optional;

/** Turns a portfolio into the view model of the Portfolio view, with the kind of each position named. */
public final class PortfolioMapper {

    private final Messages messages;

    public PortfolioMapper(Messages messages) {
        this.messages = messages;
    }

    public PortfolioVm map(Portfolio portfolio) {
        return new PortfolioVm(portfolio.currency(), portfolio.asOf(),
                portfolio.holdings().stream().map(this::holding).toList(), portfolio.equity().amount(),
                portfolio.funds().amount(), portfolio.cash().amount(), portfolio.total().amount(),
                amount(portfolio.equityGain()), portfolio.equityGainPercent().orElse(null),
                portfolio.history().stream().map(p -> new HistoryVm(p.date(), p.equity().doubleValue(),
                        p.funds().doubleValue(), p.total().doubleValue())).toList());
    }

    private HoldingVm holding(PortfolioHolding holding) {
        return new HoldingVm(kindLabel(holding.kind()), holding.label(),
                holding.acquiredOn().orElse(null), holding.quantity().orElse(null),
                amount(holding.costPrice()), amount(holding.unitPrice()), holding.value().amount(),
                amount(holding.gain()), holding.gainPercent().orElse(null), holding.share());
    }

    private String kindLabel(PositionKind kind) {
        return switch (kind) {
            case EQUITY -> messages.get("portfolio.kind.equity");
            case FUND -> messages.get("portfolio.kind.fund");
            case CASH_ACCOUNT -> messages.get("portfolio.kind.cash");
        };
    }

    private static BigDecimal amount(Optional<Money> money) {
        return money.map(Money::amount).orElse(null);
    }
}
