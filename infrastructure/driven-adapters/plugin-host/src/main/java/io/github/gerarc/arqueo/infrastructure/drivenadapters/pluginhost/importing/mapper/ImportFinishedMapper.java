package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.mapper;

import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportFinished;

/** Turns the report of an import into the event plugins see: only its counts. */
public final class ImportFinishedMapper {

    private ImportFinishedMapper() {
    }

    public static ImportFinished toEvent(ImportReport report) {
        return new ImportFinished(report.importedCount(), report.alreadyImportedCount(), report.failedCount(),
                report.unsupportedCount());
    }
}
