package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.presenter.GetAuditReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiPendingItem;
import io.github.gerarc.arqueo.uikit.theme.Tone;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditUiModuleConstants.AUDIT_VIEW;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditUiModuleConstants.DOCUMENTS_VIEW;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditUiModuleConstants.RECONCILIATION_VIEW;

/** The audit views of one window: three views fed by one report, plus the health pill and the badges of the menu. */
public final class AuditUiModule implements UiModule {

    /** The audit reads every document, so it has its own thread and the other views do not wait for it. */
    private static final java.util.concurrent.Executor AUDIT_THREAD = java.util.concurrent.Executors
            .newSingleThreadExecutor(task -> {
                Thread thread = new Thread(task, "arqueo-audit");
                thread.setDaemon(true);
                return thread;
            });

    private final UiContext ui;
    private final GetAuditReportPresenter presenter;
    private final AuditViewsController views;
    private int alerts;
    private boolean severe;

    public AuditUiModule(GetAuditReportServicePort report, UiContext ui) {
        this.ui = ui;
        this.presenter = new GetAuditReportPresenter(report, AUDIT_THREAD, ui.ui());
        this.views = new AuditViewsController(ui.messages(),
                new AuditMapper(ui.messages(), ui.formats(), ui.labels(), ui.accountLabel()), presenter,
                () -> ui.host().open("transfers"), this::reported);
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(
                new UiViewSlot(DOCUMENTS_VIEW, ui.messages().get("view.mode.documents"), Icon.DOCUMENTS, 60, views::documentsRoot),
                new UiViewSlot(RECONCILIATION_VIEW, ui.messages().get("view.mode.reconciliation"), Icon.RECONCILIATION, 70, views::reconciliationRoot),
                new UiViewSlot(AUDIT_VIEW, ui.messages().get("view.mode.audit"), Icon.AUDIT, 80, views::auditRoot));
    }

    /** The audit feeds the health pill and the badges, so it reads on every change of the scope. */
    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void start() {
        views.start();
    }

    @Override
    public void load(UiScope scope) {
        presenter.load(scope.range(), scope.accounts());
    }

    @Override
    public void refresh() {
        presenter.refresh();
    }

    @Override
    public List<UiPendingItem> pending() {
        return alerts == 0 ? List.of() : List.of(new UiPendingItem(severe ? Tone.DANGER : Tone.WARNING,
                ui.messages().get("audit.pending", alerts), ui.messages().get("audit.pending.action"),
                () -> ui.host().showView(AUDIT_VIEW)));
    }

    private void reported(AuditVm report) {
        alerts = report.alerts();
        severe = report.severe();
        ui.host().health(alerts, report.severe());
        ui.host().badge(AUDIT_VIEW, alerts == 0 ? null : String.valueOf(alerts));
    }
}
