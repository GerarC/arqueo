package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.presenter;

import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper.BehaviourMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.Currency;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the behaviour report of one currency and range off the UI thread and keeps the last answer. */
public final class GetBehaviourReportPresenter {

    private final GetBehaviourReportServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private BehaviourMapper mapper;
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private BehaviourReport last;
    private long request;
    private SummaryQuery inFlight;

    public GetBehaviourReportPresenter(GetBehaviourReportServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, BehaviourMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showBehaviour(mapper.map(last));
        }
    }

    /** Loads the behaviour of the currency (null: none chosen) and range. */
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
        BackgroundCalls.run(background, ui, () -> service.getBehaviourReport(query), report -> {
            if (mine == request) {
                inFlight = null;
                last = report;
                view.showBehaviour(mapper.map(report));
            }
        }, error -> {
            if (mine == request) {
                inFlight = null;
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }
}
