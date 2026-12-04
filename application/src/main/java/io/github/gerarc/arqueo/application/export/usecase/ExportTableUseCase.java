package io.github.gerarc.arqueo.application.export.usecase;

import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.export.spi.TableExportPort;

import java.nio.file.Path;
import java.util.Objects;

/** Hands a table to the writer of the chosen file. */
public final class ExportTableUseCase implements ExportTableServicePort {

    private final TableExportPort exporter;

    public ExportTableUseCase(TableExportPort exporter) {
        this.exporter = Objects.requireNonNull(exporter, "exporter");
    }

    @Override
    public void exportTable(Path target, TabularExport table) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(table, "table");
        exporter.write(target, table);
    }
}
