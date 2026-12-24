package io.github.gerarc.arqueo.application.importing.service;

import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;

import java.util.List;

/** The log lines of a batch. Start times are {@link System#nanoTime()} values. */
public interface ImportLog {

    void started(int files, int sources);

    void fileFinished(int number, int total, FileImportResult result, long startNanos);

    void finished(List<FileImportResult> results, long startNanos);
}
