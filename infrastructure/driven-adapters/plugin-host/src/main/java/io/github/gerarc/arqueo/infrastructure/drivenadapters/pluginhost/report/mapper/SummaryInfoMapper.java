package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.report.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.FlowTotals;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.pluginapi.domain.report.model.MonthInfo;
import io.github.gerarc.arqueo.pluginapi.domain.report.model.SummaryInfo;

import java.util.List;

/** Turns the summary report into what a plugin sees. */
public final class SummaryInfoMapper {

    private SummaryInfoMapper() {
    }

    public static SummaryInfo toContract(SummaryReport report) {
        FlowTotals totals = report.totals();
        List<MonthInfo> months = report.monthly().stream().map(SummaryInfoMapper::month).toList();
        return new SummaryInfo(report.currency().getCurrencyCode(), totals.income().amount(),
                totals.expense().amount(), totals.net().amount(), months);
    }

    private static MonthInfo month(MonthlyFlow flow) {
        return new MonthInfo(flow.month(), flow.totals().income().amount(), flow.totals().expense().amount(),
                flow.totals().net().amount());
    }
}
