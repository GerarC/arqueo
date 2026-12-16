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

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditUiModuleConstants.AUDIT_VIEW;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditUiModuleConstants.DOCUMENTS_VIEW;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.utils.constants.AuditUiModuleConstants.RECONCILIATION_VIEW;

/** The audit views of one window: three views fed by one report, plus the health pill and the badges of the menu. */
public final class AuditUiModule implements UiModule {

    private final UiContext ui;
    private final GetAuditReportPresenter presenter;
    private final AuditViewsController views;

    public AuditUiModule(GetAuditReportServicePort report, UiContext ui) {
        this.ui = ui;
        this.presenter = new GetAuditReportPresenter(report, ui.background(), ui.ui());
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

    private void reported(AuditVm report) {
        int alerts = report.alerts();
        ui.host().health(alerts, report.severe());
        ui.host().badge(AUDIT_VIEW, alerts == 0 ? null : String.valueOf(alerts));
        ui.host().badge(DOCUMENTS_VIEW, String.valueOf(report.documents().size()));
    }
}
