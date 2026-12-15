package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.List;
import java.util.Optional;

/**
 * A question to one entity. Without {@code groupBy} and {@code aggregates} the result has one row per row of the entity
 * with the chosen fields (all the fields the plugin may see when empty); with them it has one row per group.
 *
 * @param entity     the entity name
 * @param filter     which rows to keep
 * @param fields     the fields to return
 * @param groupBy    the keys to group by
 * @param aggregates the values to compute per group
 * @param sort       the order of the result
 * @param limit      the most rows to return (0: as many as allowed)
 * @param offset     the rows to skip
 */
public record DataQuery(String entity, Optional<QueryFilter> filter, List<String> fields, List<GroupBy> groupBy,
        List<AggregateSpec> aggregates, List<SortBy> sort, int limit, int offset) {

    public DataQuery {
        fields = List.copyOf(fields);
        groupBy = List.copyOf(groupBy);
        aggregates = List.copyOf(aggregates);
        sort = List.copyOf(sort);
    }

    /** Every row of an entity. */
    public static DataQuery all(String entity) {
        return new DataQuery(entity, Optional.empty(), List.of(), List.of(), List.of(), List.of(), 0, 0);
    }
}
