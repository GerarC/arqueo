package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller;

import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.QueryEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.mapper.DataQueryMapper;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;

import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.utils.CallLimiter;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * What one plugin sees of the data catalog. It is built for the scopes the plugin declared and checks every call: an
 * entity needs {@code data:<entity>:read}, a sensitive field also {@code data:<entity>.<field>:read}. A plugin without
 * the scope of a sensitive field never gets the field back, not even through a filter, a grouping or a sort.
 */
public final class QueryDataController implements QueryDataServicePort {

    private final DescribeEntitiesServicePort describe;
    private final QueryEntitiesServicePort query;
    private final Set<String> scopes;

    private final CallLimiter limiter;

    public QueryDataController(DescribeEntitiesServicePort describe, QueryEntitiesServicePort query, Set<String> scopes) {
        this(describe, query, scopes, new CallLimiter(Integer.MAX_VALUE));
    }

    /** @param limiter shared by every port of the same plugin, so asking for a new port does not reset the limit */
    public QueryDataController(DescribeEntitiesServicePort describe, QueryEntitiesServicePort query, Set<String> scopes,
            CallLimiter limiter) {
        this.limiter = limiter;
        this.describe = describe;
        this.query = query;
        this.scopes = Set.copyOf(scopes);
    }

    @Override
    public List<EntityInfo> entities() {
        return describe.describeEntities().stream().filter(this::readable)
                .map(entity -> DataQueryMapper.toContract(entity, visibleFields(entity))).toList();
    }

    @Override
    public DataRows query(DataQuery request) {
        if (!limiter.tryAcquire()) {
            throw new DataQueryFailedException("data.rateLimited", "too many queries");
        }
        EntityDescriptor entity = describe.describeEntities().stream()
                .filter(candidate -> candidate.name().equals(request.entity())).findFirst()
                .orElseThrow(() -> new DataQueryFailedException("data.unknownEntity", request.entity()));
        if (!readable(entity)) {
            throw new PluginPermissionException("The plugin has no scope data:" + entity.name() + ":read");
        }
        EntityQuery domain = DataQueryMapper.toDomain(request);
        for (String name : domain.referencedFields()) {
            Optional<FieldDescriptor> field = entity.field(name);
            if (field.isPresent() && !visible(entity, field.get())) {
                throw new PluginPermissionException(
                        "The plugin has no scope data:" + entity.name() + "." + name + ":read");
            }
        }
        if (domain.fields().isEmpty() && domain.groupBy().isEmpty() && domain.aggregates().isEmpty()) {
            domain = new EntityQuery(domain.entity(), domain.filter(),
                    visibleFields(entity).stream().map(FieldDescriptor::name).toList(), domain.groupBy(),
                    domain.aggregates(), domain.sort(), domain.limit(), domain.offset());
        }
        try {
            return DataQueryMapper.toContract(this.query.queryEntities(domain));
        } catch (DataQueryException e) {
            throw new DataQueryFailedException(e.code(), e.getMessage());
        }
    }

    private boolean readable(EntityDescriptor entity) {
        return scopes.contains("data:" + entity.name() + ":read");
    }

    private boolean visible(EntityDescriptor entity, FieldDescriptor field) {
        return !field.sensitive() || scopes.contains("data:" + entity.name() + "." + field.name() + ":read");
    }

    private List<FieldDescriptor> visibleFields(EntityDescriptor entity) {
        return entity.fields().stream().filter(field -> visible(entity, field)).toList();
    }
}
