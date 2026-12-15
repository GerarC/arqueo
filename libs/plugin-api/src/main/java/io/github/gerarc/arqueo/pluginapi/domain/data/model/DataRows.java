package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.List;
import java.util.Map;

/**
 * The rows a query returned.
 *
 * @param rows      each row maps a field name (or aggregate alias) to its value; absent values are left out
 * @param truncated whether more rows matched than were returned
 */
public record DataRows(List<Map<String, Object>> rows, boolean truncated) {

    public DataRows {
        rows = List.copyOf(rows);
    }
}
