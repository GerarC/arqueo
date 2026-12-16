package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.presenter.GetAuditReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;

import java.util.List;
import java.util.Set;
import java.util.UUID;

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
                ui.openTransfers(), this::reported);
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(
                new UiViewSlot(DOCUMENTS_VIEW, views::documentsRoot),
                new UiViewSlot(RECONCILIATION_VIEW, views::reconciliationRoot),
                new UiViewSlot(AUDIT_VIEW, views::auditRoot));
    }

    @Override
    public void start() {
        views.start();
    }

    @Override
    public void load(DateRange range, Set<UUID> accounts) {
        presenter.load(range, accounts);
    }

    @Override
    public void refresh() {
        presenter.refresh();
    }

    private void reported(AuditVm report) {
        int alerts = report.alerts();
        ui.health().accept(alerts, report.severe());
        ui.badge().accept(AUDIT_VIEW, alerts == 0 ? null : String.valueOf(alerts));
        ui.badge().accept(DOCUMENTS_VIEW, String.valueOf(report.documents().size()));
    }
}
