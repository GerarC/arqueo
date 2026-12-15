package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showReport(AuditVm report);

    void showError(ErrorVm error);
}
