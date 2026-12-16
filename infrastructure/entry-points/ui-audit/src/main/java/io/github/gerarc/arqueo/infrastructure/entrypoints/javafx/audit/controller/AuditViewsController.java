package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.component.AuditPages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.presenter.GetAuditReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.component.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import javafx.scene.control.ScrollPane;

import java.util.List;
import java.util.function.Consumer;

/**
 * The three views fed by the audit report: Documents, Reconciliation and Audit. They share one presenter (one
 * load serves all three and the health pill); each view has its own scroll pane as root.
 */
public final class AuditViewsController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final AuditMapper mapper;
    private final GetAuditReportPresenter presenter;
    private final AuditPages pages;
    private final Consumer<AuditVm> onReport;
    private final ReportPage documents = new ReportPage();
    private final ReportPage reconciliation = new ReportPage();
    private final ReportPage audit = new ReportPage();

    public AuditViewsController(Messages messages, AuditMapper mapper, GetAuditReportPresenter presenter,
            Runnable openTransfers, Consumer<AuditVm> onReport) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        this.pages = new AuditPages(messages, openTransfers);
        this.onReport = onReport;
    }

    public ScrollPane documentsRoot() {
        return documents.root();
    }

    public ScrollPane reconciliationRoot() {
        return reconciliation.root();
    }

    public ScrollPane auditRoot() {
        return audit.root();
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    @Override
    public void showLoading() {
        for (ReportPage page : List.of(documents, reconciliation, audit)) {
            page.showLoading(messages.get("app.loading"));
        }
    }

    @Override
    public void showError(ErrorVm error) {
        String text = messages.get("audit.loadError", codes.describe(error.code(), error.params()));
        for (ReportPage page : List.of(documents, reconciliation, audit)) {
            page.showError(text);
        }
    }

    @Override
    public void showReport(AuditVm report) {
        for (ReportPage page : List.of(documents, reconciliation, audit)) {
            page.ready();
        }
        documents.content().getChildren().setAll(pages.documents(report));
        reconciliation.content().getChildren().setAll(pages.reconciliation(report));
        audit.content().getChildren().setAll(pages.audit(report));
        onReport.accept(report);
    }
}
