package io.github.gerarc.arqueo.infrastructure.drivenadapters.export.plugin;

import io.github.gerarc.arqueo.domain.export.spi.TableExportPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.CsvTableExportAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter.XlsxTableExportAdapter;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;
import java.util.Locale;

/** System plugin "export": writes a table to a CSV or XLSX file. */
public final class ExportPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("export", "1", "Table export (CSV, XLSX)");
    }

    @Override
    public void start(PluginContext context) {
        CsvTableExportAdapter csv = new CsvTableExportAdapter();
        XlsxTableExportAdapter xlsx = new XlsxTableExportAdapter();
        // The extension the user chose decides the writer; the two adapters do not know each other.
        context.provide(TableExportPort.class, (target, table) -> {
            if (target.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
                xlsx.write(target, table);
            } else {
                csv.write(target, table);
            }
        });
    }
}
