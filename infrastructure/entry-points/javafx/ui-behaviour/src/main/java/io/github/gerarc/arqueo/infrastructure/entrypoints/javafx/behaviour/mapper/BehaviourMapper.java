package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.DailySpend;
import io.github.gerarc.arqueo.domain.analytics.model.WeekdaySpend;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.HeatCellVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.WeekdayVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.math.BigDecimal;
import java.time.format.TextStyle;
import java.util.*;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourMapperConstants.SPENDING_STEPS;

/** Turns a behaviour report into the view model of the Behaviour view. */
public final class BehaviourMapper {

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
        List<BigDecimal> spending = report.days().stream().map(day -> day.spent().amount())
                .filter(amount -> amount.signum() > 0).sorted().toList();
        Map<Integer, List<HeatCellVm>> byYear = new TreeMap<>(Comparator.reverseOrder());
        for (DailySpend day : report.days()) {
            byYear.computeIfAbsent(day.date().getYear(), year -> new ArrayList<>()).add(new HeatCellVm(day.date(),
                    level(day.spent().amount(), spending),
                    messages.get("behaviour.tooltip.day", formats.dateWithWeekday(day.date()), formats.money(day.spent()))));
        }
        List<YearVm> years = new ArrayList<>();
        byYear.forEach((year, cells) -> years.add(new YearVm(year, cells)));
        return years;
    }

    /**
     * 1 to {@value #SPENDING_STEPS}: the quartile of the day among all the days with spending ({@code sorted}, smallest
     * first), so each shade holds about the same number of days and one very expensive day does not wash out the rest.
     */
    static int level(BigDecimal spent, List<BigDecimal> sorted) {
        if (sorted.isEmpty()) {
            return 1;
        }
        long rank = sorted.stream().filter(amount -> amount.compareTo(spent) <= 0).count();
        int steps = (int) Math.ceil(rank * (double) SPENDING_STEPS / sorted.size());
        return Math.max(1, Math.min(SPENDING_STEPS, steps));
    }
}
