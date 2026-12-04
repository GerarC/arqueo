package io.github.gerarc.arqueo.infrastructure.drivenadapters.export.table.adapter;

import io.github.gerarc.arqueo.domain.export.exception.ExportException;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.export.utils.constants.ExportExceptionConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvTableExportAdapterTest {

    @TempDir
    Path directory;

    private String written(Path file) throws IOException {
        return Files.readString(file, StandardCharsets.UTF_8);
    }

    @Test
    void writesAByteOrderMarkTheHeaderAndTheRowsWithCrLf() throws IOException {
        Path file = directory.resolve("out.csv");

        new CsvTableExportAdapter().write(file, new TabularExport(List.of("Date", "Amount"),
                List.of(List.of("2025-01-05", "-20.50"), List.of("2025-01-06", "100.00"))));

        assertThat(written(file)).isEqualTo("﻿Date,Amount\r\n2025-01-05,-20.50\r\n2025-01-06,100.00\r\n");
    }

    @Test
    void quotesCellsWithCommasQuotesAndLineBreaks() {
        assertThat(CsvTableExportAdapter.cell("Shop, Inc")).isEqualTo("\"Shop, Inc\"");
        assertThat(CsvTableExportAdapter.cell("say \"hi\"")).isEqualTo("\"say \"\"hi\"\"\"");
        assertThat(CsvTableExportAdapter.cell("two\nlines")).isEqualTo("\"two\nlines\"");
        assertThat(CsvTableExportAdapter.cell("plain")).isEqualTo("plain");
    }

    @Test
    void marksTextThatAFormulaWouldRunButLeavesNumbersAlone() {
        assertThat(CsvTableExportAdapter.cell("=SUM(A1:A9)")).isEqualTo("'=SUM(A1:A9)");
        assertThat(CsvTableExportAdapter.cell("@cmd")).isEqualTo("'@cmd");
        assertThat(CsvTableExportAdapter.cell("-Refund shop")).isEqualTo("'-Refund shop");
        assertThat(CsvTableExportAdapter.cell("-1234.50")).isEqualTo("-1234.50");
        assertThat(CsvTableExportAdapter.cell("+10")).isEqualTo("+10");
    }

    @Test
    void replacesAnExistingFileAndReportsAFailureAsAnExportException() throws IOException {
        Path file = directory.resolve("out.csv");
        Files.writeString(file, "old content that is longer than the new one");

        new CsvTableExportAdapter().write(file, new TabularExport(List.of("A"), List.of()));

        assertThat(written(file)).isEqualTo("﻿A\r\n");
        assertThatThrownBy(() -> new CsvTableExportAdapter().write(directory.resolve("missing").resolve("x.csv"),
                new TabularExport(List.of("A"), List.of())))
                .isInstanceOfSatisfying(ExportException.class,
                        e -> assertThat(e.code()).isEqualTo(ExportExceptionConstants.WRITE_FAILED));
    }

    @Test
    void refusesARowWithTheWrongNumberOfCells() {
        assertThatThrownBy(() -> new TabularExport(List.of("A", "B"), List.of(List.of("only one"))))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
