package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import java.util.function.Consumer;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.BalanceVm;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.ChangeText;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.MonthChangeVm;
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
    private final ChangeText changeText;
    private final Consumer<FlowKind> openKind;
    private final Runnable openAccounts;

    public KpiRow(Messages messages, DisplayFormats formats, MoneyFormat money, Consumer<FlowKind> openKind,
            Runnable openAccounts) {
        this.openKind = openKind;
        this.openAccounts = openAccounts;
        this.messages = messages;
        this.formats = formats;
        this.money = money;
        this.changeText = new ChangeText(messages, formats);
    }

    public Node build(SummaryVm summary) {
        Currency currency = summary.currency();
        InsightsVm insights = summary.insights();
        List<Card> tiles = new ArrayList<>();
        if (summary.balance() != null) {
            tiles.add(balanceTile(summary.balance(), currency)
                    .opens(openAccounts, messages.get("summary.kpi.openAccounts")));
        }
        MonthChangeVm change = insights.change();
        tiles.addAll(List.of(
                opens(amountTile("summary.kpi.income", summary.income(), currency,
                        chip(change, MonthChangeVm::income, MonthChangeVm::previousIncome, currency, true)),
                        FlowKind.INCOME),
                opens(amountTile("summary.kpi.expense", summary.expense(), currency,
                        chip(change, MonthChangeVm::expense, MonthChangeVm::previousExpense, currency, false)),
                        FlowKind.EXPENSE),
                amountTile("summary.kpi.net", summary.net(), currency,
                        chip(change, MonthChangeVm::net, MonthChangeVm::previousNet, currency, true)),
                savingsRateTile(insights.savingsRatePercent()),
                internalTile(summary.internalCount())));
        return MetricTile.row(KPI_MIN_WIDTH, GAP, tiles.toArray(Card[]::new));
    }

    private Card opens(Card tile, FlowKind kind) {
        return tile.opens(() -> openKind.accept(kind), messages.get("summary.kpi.openMovements"));
    }

    /** What the selected accounts hold at the end of the range, a card in debt subtracting. */
    private Card balanceTile(BalanceVm balance, Currency currency) {
        MoneyParts parts = money.headline(balance.net(), currency);
        String tooltip = messages.get("summary.balance.tooltip", money.format(balance.assets(), currency),
                money.format(balance.debts(), currency));
        return MetricTile.amount(messages.get("summary.kpi.balance"), parts.whole(), parts.fraction(), null, tooltip);
    }

    /** An amount with, beside it, how much the last complete month moved against the one before (when known). */
    private Card amountTile(String labelKey, BigDecimal value, Currency currency, Node trailing) {
        MoneyParts parts = money.headline(value, currency);
        return MetricTile.amount(messages.get(labelKey), parts.whole(), parts.fraction(), trailing,
                money.format(value, currency));
    }

    private Node chip(MonthChangeVm change, Function<MonthChangeVm, BigDecimal> last,
            Function<MonthChangeVm, BigDecimal> previous, Currency currency, boolean upIsGood) {
        if (change == null) {
            return null;
        }
        BigDecimal now = last.apply(change);
        BigDecimal before = previous.apply(change);
        return changeText.describe(now, before, currency).map(text -> {
            DeltaChip chip = new DeltaChip(text,
                    (now.compareTo(before) > 0) == upIsGood ? Tone.SUCCESS : Tone.DANGER);
            QuickTooltip.install(chip,
                    messages.get("summary.change.tooltip", change.month(), change.previous()));
            return chip;
        }).orElse(null);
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
