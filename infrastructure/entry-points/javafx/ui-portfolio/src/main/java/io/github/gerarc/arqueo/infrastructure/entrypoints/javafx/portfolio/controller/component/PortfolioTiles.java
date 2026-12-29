package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.uikit.component.molecule.MetricTile;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.viewmodel.PortfolioVm;
import javafx.scene.Node;

import java.math.BigDecimal;
import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.DASH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.utils.constants.PortfolioControllerConstants.TILE_MIN_WIDTH;

/** The row of key figures of the portfolio: the total, each kind of position and the gain of the shares. */
public final class PortfolioTiles {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public PortfolioTiles(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public Node row(PortfolioVm portfolio) {
        Currency currency = portfolio.currency();
        return MetricTile.row(TILE_MIN_WIDTH, GAP,
                amount("portfolio.kpi.total", portfolio.total(), currency),
                amount("portfolio.kpi.equity", portfolio.equity(), currency),
                amount("portfolio.kpi.funds", portfolio.funds(), currency),
                amount("portfolio.kpi.cash", portfolio.cash(), currency),
                gain(portfolio));
    }

    private Node amount(String labelKey, BigDecimal value, Currency currency) {
        MoneyParts parts = money.headline(value, currency);
        return MetricTile.amount(messages.get(labelKey), parts.whole(), parts.fraction(), null, null);
    }

    /** The gain of the shares with its percentage, or a dash when no share has a cost. */
    private Node gain(PortfolioVm portfolio) {
        String label = messages.get("portfolio.kpi.gain");
        if (portfolio.equityGain() == null) {
            return MetricTile.text(label, DASH, null);
        }
        MoneyParts parts = money.headline(portfolio.equityGain(), portfolio.currency());
        String percent = portfolio.equityGainPercent() == null ? ""
                : " (" + HoldingsTable.percent(formats, portfolio.equityGainPercent()) + ")";
        return MetricTile.amount(label, parts.whole(), parts.fraction() + percent, null,
                money.format(portfolio.equityGain(), portfolio.currency()));
    }
}
