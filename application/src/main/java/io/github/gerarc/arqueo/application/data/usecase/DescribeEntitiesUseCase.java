package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;

import java.util.List;

/** Tells which entities, and which fields of each, can be asked about. */
public final class DescribeEntitiesUseCase implements DescribeEntitiesServicePort {

    private final List<EntitySource> sources;

    public DescribeEntitiesUseCase(List<EntitySource> sources) {
        this.sources = List.copyOf(sources);
    }

    @Override
    public List<EntityDescriptor> describeEntities() {
        return sources.stream().map(EntitySource::descriptor).toList();
    }
}
