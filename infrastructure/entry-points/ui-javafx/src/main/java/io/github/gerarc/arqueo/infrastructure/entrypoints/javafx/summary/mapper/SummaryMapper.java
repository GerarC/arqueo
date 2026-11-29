package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.AccountPosition;
import io.github.gerarc.arqueo.domain.analytics.model.DailyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.KindVolume;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.RankedMovement;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm.DayVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm.KindVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm.MonthVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm.PointVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm.PositionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm.RankedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Turns a summary report into the view model of the summary view. */
public final class SummaryMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final Function<UUID, Optional<String>> accountLabel;
    private final DateTimeFormatter monthFormat;

    public SummaryMapper(Messages messages, DisplayFormats formats, Function<UUID, Optional<String>> accountLabel) {
        this.messages = messages;
        this.formats = formats;
        this.accountLabel = accountLabel;
        this.monthFormat = DateTimeFormatter.ofPattern("MMM yyyy", formats.formatLocale());
    }

    public SummaryVm map(SummaryReport report) {
        boolean empty = report.monthly().isEmpty() && report.daily().isEmpty() && report.internalCount() == 0
                && report.volumeByKind().isEmpty();
        return new SummaryVm(report.currency(), empty, report.totals().income().amount(),
                report.totals().expense().amount(), report.totals().net().amount(), report.internalCount(),
                report.monthly().stream().map(this::month).toList(),
                report.daily().stream().map(this::day).toList(),
                report.positions().stream().map(this::position).toList(),
                report.topOutflows().stream().map(this::ranked).toList(),
                report.topInflows().stream().map(this::ranked).toList(),
                report.volumeByKind().stream().map(this::kind).toList(),
                new SummaryVm.InsightsVm(percent(report.savingsRate()), percent(report.incomeChange()),
                        percent(report.expenseChange()), percent(report.netChange())));
    }

    private static Double percent(Optional<BigDecimal> fraction) {
        return fraction.map(value -> value.movePointRight(2).doubleValue()).orElse(null);
    }

    private MonthVm month(MonthlyFlow flow) {
        return new MonthVm(flow.month(), monthFormat.format(flow.month().atDay(1)),
                flow.totals().income().amount().doubleValue(),
                flow.totals().expense().amount().doubleValue(), flow.totals().net().amount().doubleValue());
    }

    private DayVm day(DailyFlow flow) {
        return new DayVm(flow.date(), flow.income().amount().abs().doubleValue(),
                flow.expense().amount().abs().doubleValue());
    }

    private PositionVm position(AccountPosition position) {
        List<PointVm> points = position.points().stream()
                .map(point -> new PointVm(point.month().atEndOfMonth(), point.cumulativeNet().amount().doubleValue()))
                .toList();
        return new PositionVm(label(position.accountId()), points);
    }

    private RankedVm ranked(RankedMovement movement) {
        return new RankedVm(movement.movementId(), movement.accountId(), movement.date(),
                formats.date(movement.date()), label(movement.accountId()), movement.description(),
                movement.amount().amount());
    }

    private KindVm kind(KindVolume volume) {
        return new KindVm(volume.kind(), kindLabel(volume.kind()), volume.count(),
                volume.volume().amount());
    }

    private String kindLabel(FlowKind kind) {
        return switch (kind) {
            case INCOME -> messages.get("summary.kind.income");
            case EXPENSE -> messages.get("summary.kind.expense");
            case INTERNAL -> messages.get("summary.kind.internal");
            case INVESTMENT -> messages.get("summary.kind.investment");
        };
    }

    private String label(UUID accountId) {
        return accountLabel.apply(accountId).orElseGet(() -> messages.get("transfers.account.unknown"));
    }
}
