package io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class XlsxTableExportAdapterTest {

    @TempDir
    Path directory;

    @Test
    void writesHeaderAndRowsAsTextAndNeverAsAFormula() throws Exception {
        Path file = directory.resolve("out.xlsx");

        new XlsxTableExportAdapter().write(file, new TabularExport(List.of("Item", "Value"),
                List.of(List.of("=1+1", "1234.50"), List.of("plain", ""))));

        try (InputStream in = Files.newInputStream(file); XSSFWorkbook workbook = new XSSFWorkbook(in)) {
            var sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Item");
            assertThat(sheet.getRow(1).getCell(0).getCellType()).isEqualTo(CellType.STRING);
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("=1+1");
            assertThat(sheet.getRow(1).getCell(1).getStringCellValue()).isEqualTo("1234.50");
            assertThat(sheet.getLastRowNum()).isEqualTo(2);
        }
    }
}
