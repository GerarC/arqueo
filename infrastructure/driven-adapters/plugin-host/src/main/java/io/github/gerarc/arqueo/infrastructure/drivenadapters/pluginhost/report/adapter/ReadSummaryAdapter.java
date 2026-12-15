package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.report.adapter;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.report.adapter.ReadSummaryAdapter;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.pluginapi.domain.report.api.ReadSummaryServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.report.model.SummaryInfo;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.report.mapper.SummaryInfoMapper;

import java.time.LocalDate;
import java.util.Currency;

/** What a plugin sees of the computed reports. */
public final class ReadSummaryAdapter implements ReadSummaryServicePort {

    private final GetSummaryReportServicePort summary;

    public ReadSummaryAdapter(GetSummaryReportServicePort summary) {
        this.summary = summary;
    }

    @Override
    public SummaryInfo summary(String currency, LocalDate from, LocalDate to) {
        return SummaryInfoMapper.toContract(summary.getSummaryReport(
                new SummaryQuery(Currency.getInstance(currency), new DateRange(from, to))));
    }
}
