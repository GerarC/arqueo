package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.DailySpend;
import io.github.gerarc.arqueo.domain.analytics.model.WeekdaySpend;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm.HeatCellVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm.WeekdayVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.math.BigDecimal;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Turns a behaviour report into the view model of the Behaviour view. */
public final class BehaviourMapper {

    /** The colour steps above "nothing" (the heat map has this many shades of spending). */
    static final int SPENDING_STEPS = 4;

    private final Messages messages;
    private final DisplayFormats formats;

    public BehaviourMapper(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    public BehaviourVm map(BehaviourReport report) {
        List<WeekdayVm> weekdays = report.weekdays().stream().map(this::weekday).toList();
        BigDecimal total = report.firstFortnight().amount().add(report.secondFortnight().amount());
        return new BehaviourVm(report.currency(), report.empty(), weekdays,
                report.firstFortnight().amount().doubleValue(), report.secondFortnight().amount().doubleValue(),
                total.doubleValue(), years(report));
    }

    private WeekdayVm weekday(WeekdaySpend spend) {
        return new WeekdayVm(spend.day().getDisplayName(TextStyle.SHORT, formats.formatLocale()),
                spend.spent().amount().doubleValue(), spend.count());
    }

    private List<YearVm> years(BehaviourReport report) {
        BigDecimal max = report.days().stream().map(day -> day.spent().amount()).max(Comparator.naturalOrder())
                .orElse(BigDecimal.ZERO);
        Map<Integer, List<HeatCellVm>> byYear = new TreeMap<>(Comparator.reverseOrder());
        for (DailySpend day : report.days()) {
            byYear.computeIfAbsent(day.date().getYear(), year -> new ArrayList<>()).add(new HeatCellVm(day.date(),
                    level(day.spent().amount(), max),
                    messages.get("behaviour.tooltip.day", formats.dateWithWeekday(day.date()), formats.money(day.spent()))));
        }
        List<YearVm> years = new ArrayList<>();
        byYear.forEach((year, cells) -> years.add(new YearVm(year, cells)));
        return years;
    }

    /** 1 to {@value #SPENDING_STEPS}: the share of the biggest day, rounded up (a day with spending is never 0). */
    static int level(BigDecimal spent, BigDecimal max) {
        if (max.signum() <= 0) {
            return 1;
        }
        BigDecimal steps = spent.multiply(BigDecimal.valueOf(SPENDING_STEPS)).divide(max, 0,
                java.math.RoundingMode.CEILING);
        return Math.max(1, Math.min(SPENDING_STEPS, steps.intValue()));
    }
}
