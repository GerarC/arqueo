package io.github.gerarc.arqueo.domain.importing.model;

import java.nio.file.Path;

/**
 * Receives progress while an import runs, so a UI can show each file as it finishes.
 *
 * <p>The path is for display only: implementations must not log it or store it. Exceptions thrown by a listener
 * are ignored by the importer and never stop the batch.
 */
public interface ImportProgressListener {

    /** A listener that ignores everything. */
    ImportProgressListener NONE = new ImportProgressListener() { };

    /** The files were listed; {@code totalFiles} counts every file, also those skipped as duplicates. */
    default void started(int totalFiles) {
    }

    /** One file is done; {@code position} is 1-based. */
    default void fileFinished(int position, Path file, FileImportResult result) {
    }
}
