package io.github.gerarc.arqueo.domain.data.model;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * A question to one entity of the catalog.
 *
 * <p>Without {@code groupBy} and {@code aggregates} the result is one row per row of the entity, with the chosen
 * fields (all of them when {@code fields} is empty). With them the result is one row per group: the group keys and
 * the aggregates. Aggregates of an amount are split by its currency, which is added to the keys.
 *
 * @param entity     the entity name
 * @param filter     which rows to keep
 * @param fields     the fields to return
 * @param groupBy    the keys to group by
 * @param aggregates the values to compute per group
 * @param sort       how to order the result
 * @param limit      the most rows to return, 0 for the most this server allows
 * @param offset     the rows to skip
 */
public record EntityQuery(String entity, Optional<DataFilter> filter, List<String> fields, List<GroupKey> groupBy,
        List<Aggregate> aggregates, List<SortKey> sort, int limit, int offset) {

    public EntityQuery {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(filter, "filter");
        fields = List.copyOf(fields);
        groupBy = List.copyOf(groupBy);
        aggregates = List.copyOf(aggregates);
        sort = List.copyOf(sort);
        if (limit < 0 || offset < 0) {
            throw new IllegalArgumentException("limit and offset cannot be negative");
        }
    }

    /** Every row of an entity. */
    public static EntityQuery all(String entity) {
        return new EntityQuery(entity, Optional.empty(), List.of(), List.of(), List.of(), List.of(), 0, 0);
    }

    /**
     * Every field of the entity the query reads, in its filter, projection, grouping, aggregates and sort. Names that
     * belong to the result (an aggregate alias) are not fields and may show up here; callers look each one up in the
     * entity's fields.
     */
    public Set<String> referencedFields() {
        Set<String> names = new LinkedHashSet<>();
        filter.ifPresent(condition -> collect(condition, names));
        names.addAll(fields);
        groupBy.forEach(key -> names.add(key.field()));
        aggregates.forEach(aggregate -> aggregate.field().ifPresent(names::add));
        Set<String> aliases = new LinkedHashSet<>();
        aggregates.forEach(aggregate -> aliases.add(aggregate.alias()));
        sort.stream().map(SortKey::field).filter(name -> !aliases.contains(name)).forEach(names::add);
        return names;
    }

    private static void collect(DataFilter condition, Set<String> names) {
        switch (condition) {
            case FilterCompare compare -> names.add(compare.field());
            case FilterAll all -> all.filters().forEach(inner -> collect(inner, names));
            case FilterAny any -> any.filters().forEach(inner -> collect(inner, names));
            case FilterNot not -> collect(not.filter(), names);
        }
    }
}
