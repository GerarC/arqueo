package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Imports a file with an importer a plugin contributed, off the UI thread. The file is only read, never touched. */
public final class ImportPluginFilePresenter {

    private final ImportFileServicePort service;
    private final Executor background;
    private final Executor ui;

    public ImportPluginFilePresenter(ImportFileServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void importFile(String importerId, Path file, Consumer<FileImportResult> onDone,
            Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui, () -> {
            try {
                return service.importFile(importerId, Files.readAllBytes(file));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }, onDone,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
