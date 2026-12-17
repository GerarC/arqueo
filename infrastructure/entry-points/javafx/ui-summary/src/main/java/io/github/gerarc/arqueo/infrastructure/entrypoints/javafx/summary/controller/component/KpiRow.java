package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.BalanceVm;
import java.util.ArrayList;
import java.util.List;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.InsightsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.uikit.component.atom.DeltaChip;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.MetricTile;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.Node;

import java.math.BigDecimal;
import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.KPI_MIN_WIDTH;

/** The row of key figures at the top of the summary: income, expense, net, savings rate and internal movements. */
public final class KpiRow {

    private final Messages messages;
    private final DisplayFormats formats;
    private final MoneyFormat money;

    public KpiRow(Messages messages, DisplayFormats formats, MoneyFormat money) {
        this.messages = messages;
        this.formats = formats;
        this.money = money;
    }

    public Node build(SummaryVm summary) {
        Currency currency = summary.currency();
        InsightsVm insights = summary.insights();
        List<Card> tiles = new ArrayList<>();
        if (summary.balance() != null) {
            tiles.add(balanceTile(summary.balance(), currency));
        }
        tiles.addAll(List.of(
                amountTile("summary.kpi.income", summary.income(), currency, insights.incomeChangePercent(), true),
                amountTile("summary.kpi.expense", summary.expense(), currency, insights.expenseChangePercent(), false),
                amountTile("summary.kpi.net", summary.net(), currency, insights.netChangePercent(), true),
                savingsRateTile(insights.savingsRatePercent()),
                internalTile(summary.internalCount())));
        return MetricTile.row(KPI_MIN_WIDTH, GAP, tiles.toArray(Card[]::new));
    }

    /** What the selected accounts hold at the end of the range, a card in debt subtracting. */
    private Card balanceTile(BalanceVm balance, Currency currency) {
        MoneyParts parts = money.parts(balance.net(), currency);
        String tooltip = messages.get("summary.balance.tooltip", money.format(balance.assets(), currency),
                money.format(balance.debts(), currency));
        return MetricTile.amount(messages.get("summary.kpi.balance"), parts.whole(), parts.fraction(), null, tooltip);
    }

    /** An amount with, beside it, how much it changed in the last month against the one before (when known). */
    private Card amountTile(String labelKey, BigDecimal value, Currency currency, Double changePercent,
            boolean upIsGood) {
        MoneyParts parts = money.parts(value, currency);
        Node trailing = null;
        if (changePercent != null) {
            DeltaChip chip = new DeltaChip(String.format(formats.formatLocale(), "%+.1f %%", changePercent),
                    changeTone(changePercent, upIsGood));
            QuickTooltip.install(chip, messages.get("summary.change.tooltip"));
            trailing = chip;
        }
        return MetricTile.amount(messages.get(labelKey), parts.whole(), parts.fraction(), trailing, null);
    }

    private static Tone changeTone(double changePercent, boolean upIsGood) {
        if (changePercent == 0) {
            return Tone.NEUTRAL;
        }
        return (changePercent > 0) == upIsGood ? Tone.SUCCESS : Tone.DANGER;
    }

    private Card savingsRateTile(Double ratePercent) {
        String text = ratePercent == null ? "-" : String.format(formats.formatLocale(), "%.1f %%", ratePercent);
        return MetricTile.text(messages.get("summary.kpi.savingsRate"), text, messages.get("summary.savingsRate.tooltip"));
    }

    private Card internalTile(int count) {
        return MetricTile.text(messages.get("summary.kpi.internal"), String.valueOf(count),
                messages.get("summary.internal.tooltip"));
    }
}
