package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.InsightsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.uikit.component.atom.DeltaChip;
import io.github.gerarc.arqueo.uikit.component.atom.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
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
        ResponsiveGrid row = new ResponsiveGrid(KPI_MIN_WIDTH, GAP);
        row.getChildren().addAll(
                amountTile("summary.kpi.income", summary.income(), currency, insights.incomeChangePercent(), true),
                amountTile("summary.kpi.expense", summary.expense(), currency, insights.expenseChangePercent(), false),
                amountTile("summary.kpi.net", summary.net(), currency, insights.netChangePercent(), true),
                savingsRateTile(insights.savingsRatePercent()),
                internalTile(summary.internalCount()));
        return row;
    }

    /** An amount with, beside it, how much it changed in the last month against the one before (when known). */
    private Card amountTile(String labelKey, BigDecimal value, Currency currency, Double changePercent,
            boolean upIsGood) {
        MoneyParts parts = money.parts(value, currency);
        Figure figure = new Figure(messages.get(labelKey), parts.whole(), parts.fraction()).compact();
        if (changePercent != null) {
            DeltaChip chip = new DeltaChip(String.format(formats.formatLocale(), "%+.1f %%", changePercent),
                    changeTone(changePercent, upIsGood));
            QuickTooltip.install(chip, messages.get("summary.change.tooltip"));
            figure.setTrailing(chip);
        }
        return new Card(null, figure);
    }

    private static Tone changeTone(double changePercent, boolean upIsGood) {
        if (changePercent == 0) {
            return Tone.NEUTRAL;
        }
        return (changePercent > 0) == upIsGood ? Tone.SUCCESS : Tone.DANGER;
    }

    private Card savingsRateTile(Double ratePercent) {
        String text = ratePercent == null ? "-" : String.format(formats.formatLocale(), "%.1f %%", ratePercent);
        Card card = new Card(null, new Figure(messages.get("summary.kpi.savingsRate"), text).compact());
        QuickTooltip.install(card, messages.get("summary.savingsRate.tooltip"));
        return card;
    }

    private Card internalTile(int count) {
        Card card = new Card(null, new Figure(messages.get("summary.kpi.internal"), String.valueOf(count)).compact());
        QuickTooltip.install(card, messages.get("summary.internal.tooltip"));
        return card;
    }
}
