package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.presenter;

import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the audit report of a range off the UI thread and keeps the last answer. */
public final class GetAuditReportPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showLoading();

        void showReport(AuditVm report);

        void showError(ErrorVm error);
    }

    private final GetAuditReportServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private AuditMapper mapper;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private AuditReport last;
    private long request;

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
        this.range = newRange;
        this.accounts = Set.copyOf(newAccounts);
        run();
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
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.getAuditReport(asked, askedAccounts), report -> {
            if (mine == request) {
                last = report;
                view.showReport(mapper.map(report));
            }
        }, error -> {
            if (mine == request) {
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }
}
