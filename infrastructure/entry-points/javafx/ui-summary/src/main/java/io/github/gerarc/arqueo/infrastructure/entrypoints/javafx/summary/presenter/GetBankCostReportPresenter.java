package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter;

import io.github.gerarc.arqueo.domain.analytics.api.GetBankCostReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.BankCostMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.BankCostsView;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;

public final class GetBankCostReportPresenter {

    private final GetBankCostReportServicePort service;
    private final BankCostMapper mapper;
    private final Executor background;
    private final Executor ui;
    private BankCostsView view;
    private Optional<SummaryQuery> query = Optional.empty();
    private long request;

    public GetBankCostReportPresenter(GetBankCostReportServicePort service, BankCostMapper mapper,
            Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void attach(BankCostsView newView) {
        this.view = Objects.requireNonNull(newView, "view");
    }

    /** The filters changed; empty while there is no currency or period yet. */
    public void load(Optional<SummaryQuery> newQuery) {
        this.query = newQuery;
        refresh();
    }

    public void refresh() {
        long mine = ++request;
        if (view == null) {
            return;
        }
        if (query.isEmpty()) {
            view.showCosts(List.of());
            return;
        }
        SummaryQuery asked = query.get();
        BackgroundCalls.run(background, ui, () -> service.getBankCostReport(asked), answer -> {
            if (mine == request) {
                view.showCosts(answer.stream().map(mapper::map).toList());
            }
        }, error -> {
            // The summary above reports its own failures; without rows the table is simply not shown.
            if (mine == request) {
                view.showCosts(List.of());
            }
        });
    }
}
