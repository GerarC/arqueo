package io.github.gerarc.arqueo.domain.export.model;

import java.util.List;
import java.util.Objects;

/**
 * A table ready to be written to a file: a header line and rows of already formatted text. The texts are the ones the
 * file will hold (translated headers, plain numbers and ISO dates), so the writer only deals with the file format.
 *
 * @param headers the names of the columns
 * @param rows    the rows; each one has as many cells as there are headers
 */
public record TabularExport(List<String> headers, List<List<String>> rows) {

    public TabularExport {
        Objects.requireNonNull(headers, "headers");
        Objects.requireNonNull(rows, "rows");
        headers = List.copyOf(headers);
        rows = rows.stream().map(List::copyOf).toList();
        for (List<String> row : rows) {
            if (row.size() != headers.size()) {
                throw new IllegalArgumentException("a row has " + row.size() + " cells for " + headers.size()
                        + " columns");
            }
        }
    }
}
