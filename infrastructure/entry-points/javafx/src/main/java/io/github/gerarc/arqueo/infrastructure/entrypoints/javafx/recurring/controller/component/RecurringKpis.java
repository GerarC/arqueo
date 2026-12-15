package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.uikit.component.atom.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.math.BigDecimal;
import java.util.Currency;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringControllerConstants.KPI_MIN_WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.L;

/** The four tiles on top of the Recurring view: payments found, starting balance, minimum and days below zero. */
public final class RecurringKpis {

    private final Messages messages;
    private final MoneyFormat money;

    public RecurringKpis(Messages messages, MoneyFormat money) {
        this.messages = messages;
        this.money = money;
    }

    public ResponsiveGrid build(RecurringVm recurring, ProjectionVm projection) {
        Currency currency = recurring.currency();
        ResponsiveGrid grid = new ResponsiveGrid(KPI_MIN_WIDTH, L);
        grid.getChildren().addAll(
                new Card(null, new Figure(messages.get("recurring.kpi.count"),
                        String.valueOf(recurring.payments().size())).compact()),
                amount("recurring.kpi.starting", recurring.startingBalance(), currency),
                amount("recurring.kpi.minimum", projection.minimum(), currency),
                new Card(null, new Figure(messages.get("recurring.kpi.negativeDays"),
                        String.valueOf(projection.negativeDays())).compact(),
                        projection.negativeDays() == 0 ? Tone.SUCCESS : Tone.DANGER));
        return grid;
    }

    private Card amount(String labelKey, BigDecimal value, Currency currency) {
        MoneyParts parts = money.parts(value, currency);
        return new Card(null, new Figure(messages.get(labelKey), parts.whole(), parts.fraction()).compact());
    }
}
