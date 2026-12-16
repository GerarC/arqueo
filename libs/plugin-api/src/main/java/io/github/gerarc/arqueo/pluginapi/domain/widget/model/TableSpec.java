package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;

import java.util.List;

/**
 * The rows of a query as a table.
 *
 * @param query   the question
 * @param columns the fields to show, in order (all the fields of the first row when empty)
 */
public record TableSpec(DataQuery query, List<String> columns) implements WidgetSpec {

    public TableSpec {
        columns = List.copyOf(columns);
    }
}
