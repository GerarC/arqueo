package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.viewmodel.DocumentsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

/** What the screen must be able to show. */
public interface View {

    void showLoading();

    void showDocuments(DocumentsVm documents);

    void showError(ErrorVm error);
}
