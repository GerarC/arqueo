package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper;

import io.github.gerarc.arqueo.domain.profile.model.NetWorthPoint;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.BalanceVm;
import io.github.gerarc.arqueo.domain.analytics.model.*;
import io.github.gerarc.arqueo.domain.analytics.model.AccountPosition;
import io.github.gerarc.arqueo.domain.analytics.model.DailyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.KindVolume;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.RankedMovement;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;

import java.math.BigDecimal;
import java.time.LocalDate;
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
    private final DateTimeFormatter shortMonth;
    private final DateTimeFormatter monthWithYear;

    public SummaryMapper(Messages messages, DisplayFormats formats, Function<UUID, Optional<String>> accountLabel) {
        this.messages = messages;
        this.formats = formats;
        this.accountLabel = accountLabel;
        this.shortMonth = DateTimeFormatter.ofPattern("MMM", formats.formatLocale());
        this.monthWithYear = DateTimeFormatter.ofPattern("MMM yy", formats.formatLocale());
    }

    public SummaryVm map(SummaryReport report) {
        return map(report, Optional.empty(), Optional.empty());
    }

    public SummaryVm map(SummaryReport report, Optional<NetWorthPoint> position, Optional<LocalDate> completeUntil) {
        boolean empty = report.monthly().isEmpty() && report.daily().isEmpty() && report.internalCount() == 0
                && report.volumeByKind().isEmpty();
        return new SummaryVm(report.currency(), empty, report.totals().income().amount(),
                report.totals().expense().amount().abs(), report.totals().net().amount(), report.internalCount(),
                report.monthly().stream().map(flow -> month(flow, singleYear(report), completeUntil.orElse(null))).toList(),
                report.daily().stream().map(this::day).toList(),
                report.positions().stream().map(this::position).toList(),
                report.topOutflows().stream().map(this::ranked).toList(),
                report.topInflows().stream().map(this::ranked).toList(),
                report.volumeByKind().stream().map(this::kind).toList(),
                new InsightsVm(percent(report.savingsRate()),
                        report.lastComparison(completeUntil.orElse(null)).map(this::change).orElse(null)),
                position.map(point -> new BalanceVm(point.netWorth().amount(), point.assets().amount(),
                        point.debts().amount())).orElse(null));
    }

    private MonthChangeVm change(MonthComparison months) {
        FlowTotals last = months.last().totals();
        FlowTotals previous = months.previous().totals();
        return new MonthChangeVm(shortMonth.format(months.last().month().atDay(1)),
                shortMonth.format(months.previous().month().atDay(1)),
                last.income().amount(), previous.income().amount(),
                last.expense().amount().abs(), previous.expense().amount().abs(),
                last.net().amount(), previous.net().amount());
    }

    private static Double percent(Optional<BigDecimal> fraction) {
        return fraction.map(value -> value.movePointRight(2).doubleValue()).orElse(null);
    }

    /** The months of a single year are labelled by name only: the year is already in the title of the chart. */
    private static boolean singleYear(SummaryReport report) {
        return report.monthly().stream().map(flow -> flow.month().getYear()).distinct().count() <= 1;
    }

    /** A month the statements do not cover to its end is marked, so it does not read as a drop. */
    private MonthVm month(MonthlyFlow flow, boolean singleYear, LocalDate completeUntil) {
        String name = (singleYear ? shortMonth : monthWithYear).format(flow.month().atDay(1));
        boolean partial = completeUntil != null && flow.month().atEndOfMonth().isAfter(completeUntil);
        return new MonthVm(flow.month(), partial ? name + " *" : name,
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
