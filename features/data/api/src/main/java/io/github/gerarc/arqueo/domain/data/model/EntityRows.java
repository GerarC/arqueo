package io.github.gerarc.arqueo.domain.data.model;

import java.util.List;
import java.util.Map;

/**
 * What a query returns.
 *
 * @param rows      the rows, each a field name (or aggregate alias) with its value: text, whole number, decimal, date
 *                  or boolean, or nothing when the value is absent
 * @param truncated whether more rows matched than were returned
 */
public record EntityRows(List<Map<String, Object>> rows, boolean truncated) {

    public EntityRows {
        rows = List.copyOf(rows);
    }
}
