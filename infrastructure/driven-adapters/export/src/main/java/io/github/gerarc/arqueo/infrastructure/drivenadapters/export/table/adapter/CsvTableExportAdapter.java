package io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.utils.constants.CsvTableExportAdapterConstants.BOM;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.utils.constants.CsvTableExportAdapterConstants.LINE_END;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.utils.constants.CsvTableExportAdapterConstants.PLAIN_NUMBER;

import io.github.gerarc.arqueo.domain.export.exception.ExportException;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.export.spi.TableExportPort;
import io.github.gerarc.arqueo.domain.export.utils.constants.ExportExceptionConstants;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * Writes a table as a CSV file: UTF-8 with a byte order mark (so Excel reads the accents), commas, CRLF line ends and
 * double quotes around the cells that need them (RFC 4180). A text cell that a spreadsheet would take for a formula
 * (it starts with =, +, - or @ and is not a plain number) gets a leading apostrophe, so an imported description can
 * never run as a formula.
 */
public final class CsvTableExportAdapter implements TableExportPort {

    private final System.Logger log = System.getLogger(CsvTableExportAdapter.class.getName());

    @Override
    public void write(Path target, TabularExport table) {
        try (BufferedWriter out = Files.newBufferedWriter(target, StandardCharsets.UTF_8, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            out.write(BOM);
            line(out, table.headers());
            for (List<String> row : table.rows()) {
                line(out, row);
            }
            log.log(System.Logger.Level.INFO, "CSV export finished: {0} rows", table.rows().size());
        } catch (IOException e) {
            log.log(System.Logger.Level.ERROR, "CSV export failed: {0}", e.getClass().getSimpleName());
            throw new ExportException(ExportExceptionConstants.WRITE_FAILED, e);
        }
    }

    private static void line(BufferedWriter out, List<String> cells) throws IOException {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                out.write(',');
            }
            out.write(cell(cells.get(i)));
        }
        out.write(LINE_END);
    }

    static String cell(String value) {
        String text = value == null ? "" : value;
        if (!text.isEmpty() && "=+-@".indexOf(text.charAt(0)) >= 0 && !PLAIN_NUMBER.matcher(text).matches()) {
            text = "'" + text;
        }
        boolean quote = text.indexOf(',') >= 0 || text.indexOf('"') >= 0 || text.indexOf('\n') >= 0
                || text.indexOf('\r') >= 0;
        return quote ? '"' + text.replace("\"", "\"\"") + '"' : text;
    }
}
