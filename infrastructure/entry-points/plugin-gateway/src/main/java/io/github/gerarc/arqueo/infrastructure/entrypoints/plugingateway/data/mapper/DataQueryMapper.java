package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.mapper;

import io.github.gerarc.arqueo.domain.data.model.Aggregate;
import io.github.gerarc.arqueo.domain.data.model.AggregateFunction;
import io.github.gerarc.arqueo.domain.data.model.CompareOperator;
import io.github.gerarc.arqueo.domain.data.model.DataFilter;
import io.github.gerarc.arqueo.domain.data.model.DateBucket;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityRows;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FilterAll;
import io.github.gerarc.arqueo.domain.data.model.FilterAny;
import io.github.gerarc.arqueo.domain.data.model.FilterCompare;
import io.github.gerarc.arqueo.domain.data.model.FilterNot;
import io.github.gerarc.arqueo.domain.data.model.GroupKey;
import io.github.gerarc.arqueo.domain.data.model.SortKey;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AggregateSpec;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AllFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.AnyFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.FieldInfo;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.NotFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.QueryFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.ValueType;

import java.util.List;

/** Turns what a plugin asks into a question of the application, and what the application answers into what a plugin sees. */
public final class DataQueryMapper {

    private DataQueryMapper() {
    }

    public static EntityQuery toDomain(DataQuery query) {
        return new EntityQuery(query.entity(), query.filter().map(DataQueryMapper::toDomain), query.fields(),
                query.groupBy().stream().map(key -> new GroupKey(key.field(), DateBucket.valueOf(key.bucket().name()))).toList(),
                query.aggregates().stream().map(DataQueryMapper::toDomain).toList(),
                query.sort().stream().map(key -> new SortKey(key.field(), key.descending())).toList(),
                query.limit(), query.offset());
    }

    private static Aggregate toDomain(AggregateSpec spec) {
        return new Aggregate(AggregateFunction.valueOf(spec.kind().name()), spec.field(), spec.alias());
    }

    private static DataFilter toDomain(QueryFilter filter) {
        return switch (filter) {
            case CompareFilter compare -> new FilterCompare(compare.field(),
                    CompareOperator.valueOf(compare.operator().name()), compare.value());
            case AllFilter all -> new FilterAll(all.filters().stream().map(DataQueryMapper::toDomain).toList());
            case AnyFilter any -> new FilterAny(any.filters().stream().map(DataQueryMapper::toDomain).toList());
            case NotFilter not -> new FilterNot(toDomain(not.filter()));
        };
    }

    public static DataRows toContract(EntityRows rows) {
        return new DataRows(rows.rows(), rows.truncated());
    }

    /** The entity as a plugin sees it, with only the fields in {@code visible}. */
    public static EntityInfo toContract(EntityDescriptor entity, List<FieldDescriptor> visible) {
        return new EntityInfo(entity.name(), visible.stream().map(field -> new FieldInfo(field.name(),
                ValueType.valueOf(field.type().name()), field.sensitive(), field.currencyField())).toList());
    }
}
