package io.github.gerarc.arqueo.domain.importing.model;

import java.util.List;

/**
 * Outcome of one import run.
 *
 * @param results one entry per file considered, in the order they were read
 */
public record ImportReport(List<FileImportResult> results) {

    public ImportReport {
        results = List.copyOf(results);
    }

    public int importedCount() {
        return count(FileImportResult.Imported.class);
    }

    public int alreadyImportedCount() {
        return count(FileImportResult.AlreadyImported.class);
    }

    public int failedCount() {
        return count(FileImportResult.Failed.class);
    }

    public int unsupportedCount() {
        return count(FileImportResult.Unsupported.class);
    }

    private int count(Class<? extends FileImportResult> type) {
        return (int) results.stream().filter(type::isInstance).count();
    }
}
