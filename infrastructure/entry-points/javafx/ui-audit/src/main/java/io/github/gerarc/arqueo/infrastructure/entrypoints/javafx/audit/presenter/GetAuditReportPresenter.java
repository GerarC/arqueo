package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.presenter;

import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the audit report of a range off the UI thread and keeps the last answer. */
public final class GetAuditReportPresenter {

    private final GetAuditReportServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private AuditMapper mapper;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private AuditReport last;
    private long request;
    private boolean inFlight;

    public GetAuditReportPresenter(GetAuditReportServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, AuditMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showReport(mapper.map(last));
        }
    }

    /** Loads the audit of the range, limited to the accounts (empty: every account). */
    public void load(DateRange newRange, Set<UUID> newAccounts) {
        Set<UUID> copy = Set.copyOf(newAccounts);
        // The window asks on every change of the scope; the same question is not worth reading again.
        boolean same = newRange.equals(range) && copy.equals(accounts) && (last != null || inFlight);
        this.range = newRange;
        this.accounts = copy;
        if (!same) {
            run();
        }
    }

    /** Loads the same range again (after an import or a change of transfer matches). */
    public void refresh() {
        run();
    }

    private void run() {
        long mine = ++request;
        if (view == null || range == null) {
            return;
        }
        DateRange asked = range;
        Set<UUID> askedAccounts = accounts;
        inFlight = true;
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.getAuditReport(asked, askedAccounts), report -> {
            if (mine == request) {
                inFlight = false;
                last = report;
                view.showReport(mapper.map(report));
            }
        }, error -> {
            if (mine == request) {
                inFlight = false;
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }
}
