package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.mapper;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.FundRatesVm;
import io.github.gerarc.arqueo.domain.portfolio.model.FundRates;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioHolding;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HistoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.HoldingVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.SectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioMapperConstants.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Turns a portfolio into the view model of the Portfolio view, with the kind of each position named. */
public final class PortfolioMapper {

    private final Messages messages;
    private final DisplayFormats formats;

    public PortfolioMapper(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    public PortfolioVm map(Portfolio portfolio) {
        return new PortfolioVm(portfolio.currency(), portfolio.asOf(),
                portfolio.holdings().stream().map(this::holding).toList(), sections(portfolio),
                portfolio.equity().amount(),
                portfolio.funds().amount(), portfolio.cash().amount(), portfolio.total().amount(),
                amount(portfolio.equityGain()), portfolio.equityGainPercent().orElse(null),
                portfolio.history().stream().map(p -> new HistoryVm(p.date(), p.equity().doubleValue(),
                        p.funds().doubleValue(), p.total().doubleValue())).toList(),
                portfolio.fundRates().stream().map(this::rates).toList());
    }

    private FundRatesVm rates(FundRates rates) {
        List<String> parts = new ArrayList<>();
        rates.periodReturn().ifPresent(value ->
                parts.add(messages.get("portfolio.return.period", percent(value))));
        rates.windows().forEach(window -> parts.add(messages.get("portfolio.return.window",
                messages.find("portfolio.return.window." + window.window()).orElse(window.window()),
                percent(window.percent()))));
        return new FundRatesVm(rates.label(),
                messages.get("portfolio.return.dates", formats.date(rates.from()), formats.date(rates.to())),
                String.join("  ·  ", parts));
    }

    private String percent(BigDecimal value) {
        return String.format(formats.formatLocale(), "%.2f", value);
    }

    private HoldingVm holding(PortfolioHolding holding) {
        // A cash account is only known by its masked number, so it also says what it is.
        String label = holding.kind() == PositionKind.CASH_ACCOUNT
                ? kindLabel(holding.kind()) + " " + holding.label() : holding.label();
        return new HoldingVm(kindLabel(holding.kind()), label,
                holding.acquiredOn().orElse(null), holding.quantity().orElse(null),
                amount(holding.costPrice()), holding.unitPrice().orElse(null), holding.value().amount(),
                amount(holding.cost()), amount(holding.gain()), holding.gainPercent().orElse(null), holding.share());
    }

    /** One section per kind that is held, in the order of the holdings. */
    private List<SectionVm> sections(Portfolio portfolio) {
        List<SectionVm> sections = new ArrayList<>();
        for (PositionKind kind : PositionKind.values()) {
            List<PortfolioHolding> ofKind = portfolio.holdings().stream().filter(h -> h.kind() == kind).toList();
            if (ofKind.isEmpty()) {
                continue;
            }
            BigDecimal value = ofKind.stream().map(h -> h.value().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
            List<PortfolioHolding> withGain = ofKind.stream().filter(h -> h.gain().isPresent() && h.cost().isPresent())
                    .toList();
            BigDecimal gain = withGain.stream().map(h -> h.gain().orElseThrow().amount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal invested = withGain.stream().map(h -> h.cost().orElseThrow().amount())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            sections.add(new SectionVm(kind.name(), tabTitle(kind), value, withGain.isEmpty() ? null : gain,
                    withGain.isEmpty() || invested.signum() == 0 ? null
                            : gain.multiply(HUNDRED).divide(invested, PERCENT_SCALE, ROUNDING),
                    ofKind.stream().map(this::holding).toList()));
        }
        return sections;
    }

    private String tabTitle(PositionKind kind) {
        return switch (kind) {
            case EQUITY -> messages.get("portfolio.tab.equity");
            case FUND -> messages.get("portfolio.tab.funds");
            case CASH_ACCOUNT -> messages.get("portfolio.tab.cash");
        };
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
