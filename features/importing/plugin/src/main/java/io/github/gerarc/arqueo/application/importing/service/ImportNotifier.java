package io.github.gerarc.arqueo.application.importing.service;

import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportProgressListener;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;

import java.nio.file.Path;

/** Tells others about an import and starts what follows it. Nothing here ever fails the import. */
public interface ImportNotifier {

    void started(ImportProgressListener listener, int files);

    /** Publishes the event of one file, if its result has one. */
    void announce(FileImportResult result);

    void fileFinished(ImportProgressListener listener, int number, Path path, FileImportResult result);

    /** Runs once per batch that stored something: transfer detection, then classification. */
    void statementsStored();

    void ended(ImportReport report);
}
