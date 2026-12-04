package io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter;

import io.github.gerarc.arqueo.domain.export.exception.ExportException;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.export.spi.TableExportPort;
import io.github.gerarc.arqueo.domain.export.utils.constants.ExportExceptionConstants;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.utils.constants.XlsxTableExportAdapterConstants.COLUMN_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.utils.constants.XlsxTableExportAdapterConstants.SHEET;

/**
 * Writes a table as an XLSX workbook with one sheet. Every cell is written as text, never as a formula, so an
 * imported description that starts with = can never run; the header row is bold. Column widths are fixed (no font
 * measuring, which needs a display).
 */
public final class XlsxTableExportAdapter implements TableExportPort {

    private final System.Logger log = System.getLogger(XlsxTableExportAdapter.class.getName());

    @Override
    public void write(Path target, TabularExport table) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                OutputStream out = Files.newOutputStream(target, StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            Sheet sheet = workbook.createSheet(SHEET);
            Font bold = workbook.createFont();
            bold.setBold(true);
            CellStyle header = workbook.createCellStyle();
            header.setFont(bold);
            fill(sheet.createRow(0), table.headers(), header);
            int index = 1;
            for (List<String> row : table.rows()) {
                fill(sheet.createRow(index++), row, null);
            }
            for (int column = 0; column < table.headers().size(); column++) {
                sheet.setColumnWidth(column, COLUMN_WIDTH);
            }
            workbook.write(out);
            log.log(System.Logger.Level.INFO, "XLSX export finished: {0} rows", table.rows().size());
        } catch (IOException e) {
            log.log(System.Logger.Level.ERROR, "XLSX export failed: {0}", e.getClass().getSimpleName());
            throw new ExportException(ExportExceptionConstants.WRITE_FAILED, e);
        }
    }

    private static void fill(Row row, List<String> cells, CellStyle style) {
        for (int i = 0; i < cells.size(); i++) {
            var cell = row.createCell(i);
            cell.setCellValue(cells.get(i) == null ? "" : cells.get(i));
            if (style != null) {
                cell.setCellStyle(style);
            }
        }
    }
}
