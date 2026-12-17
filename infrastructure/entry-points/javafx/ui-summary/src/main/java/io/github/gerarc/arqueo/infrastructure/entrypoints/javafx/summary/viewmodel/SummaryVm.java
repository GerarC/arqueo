package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.BalanceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.*;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

/**
 * What the summary view shows for one currency and range. Chart values are plain doubles (the charts need them); the
 * amounts of the cards and tables stay {@link BigDecimal} so the view formats them with its own formats.
 */
public record SummaryVm(Currency currency, boolean empty, BigDecimal income, BigDecimal expense, BigDecimal net,
        int internalCount, List<MonthVm> months, List<DayVm> days, List<PositionVm> positions,
        List<RankedVm> outflows, List<RankedVm> inflows, List<KindVm> kinds, InsightsVm insights, BalanceVm balance) {

    public SummaryVm {
        months = List.copyOf(months);
        days = List.copyOf(days);
        positions = List.copyOf(positions);
        outflows = List.copyOf(outflows);
        inflows = List.copyOf(inflows);
        kinds = List.copyOf(kinds);
    }
}
