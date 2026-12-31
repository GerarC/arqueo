package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter;

import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.profile.model.NetWorthPoint;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.SummaryAnswer;
import java.util.Optional;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.SummaryMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.View;

import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import java.util.Currency;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the summary report of one currency and range off the UI thread and keeps the last answer. */
public final class GetSummaryReportPresenter {

    private final GetSummaryReportServicePort service;
    private final GetFinancialProfileServicePort profile;
    private final GetCoverageReportServicePort coverage;
    private final Executor background;
    private final Executor ui;
    private View view;
    private SummaryMapper mapper;
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private SummaryAnswer last;
    private long request;
    private SummaryQuery inFlight;

    public GetSummaryReportPresenter(GetSummaryReportServicePort service, GetFinancialProfileServicePort profile,
            GetCoverageReportServicePort coverage, Executor background, Executor ui) {
        this.coverage = Objects.requireNonNull(coverage, "coverage");
        this.service = Objects.requireNonNull(service, "service");
        this.profile = profile;
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, SummaryMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showSummary(mapper.map(last.report(), last.position(), last.completeUntil()));
        }
    }

    /** Loads the summary of the currency (null: none chosen) and range. */
    public void load(Currency newCurrency, DateRange newRange, Set<UUID> newAccounts) {
        this.accounts = Set.copyOf(newAccounts);
        this.currency = newCurrency;
        this.range = newRange;
        // The scope often changes twice in a row to the same value while the first answer is still on its way.
        if (currency != null && range != null && view != null
                && new SummaryQuery(currency, range, accounts).equals(inFlight)) {
            return;
        }
        run();
    }

    /** Loads the same currency and range again (after an import or a change of transfer matches). */
    public void refresh() {
        run();
    }

    /** The report and, without failing the summary if it cannot be had, the position at the end of the range. */
    private SummaryAnswer answer(SummaryQuery query) {
        SummaryReport report = service.getSummaryReport(query);
        Optional<NetWorthPoint> position = Optional.empty();
        if (profile != null) {
            try {
                position = profile.getFinancialProfile(query).latest();
            } catch (RuntimeException _) {
                position = Optional.empty();
            }
        }
        return new SummaryAnswer(report, position, coverage.getCoverageReport().completeUntil());
    }

    private void run() {
        long mine = ++request;
        if (view == null) {
            return;
        }
        if (currency == null || range == null) {
            last = null;
            inFlight = null;
            view.showNoCurrency();
            return;
        }
        SummaryQuery query = new SummaryQuery(currency, range, accounts);
        inFlight = query;
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> answer(query), report -> {
            if (mine == request) {
                inFlight = null;
                last = report;
                view.showSummary(mapper.map(report.report(), report.position(), report.completeUntil()));
            }
        }, error -> {
            if (mine == request) {
                inFlight = null;
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }
}
