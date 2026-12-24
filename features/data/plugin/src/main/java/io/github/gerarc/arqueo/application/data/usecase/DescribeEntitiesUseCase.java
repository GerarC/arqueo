package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.extension.EntitySource;
import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;

import java.util.List;

/** Tells which entities, and which fields of each, can be asked about. */
public final class DescribeEntitiesUseCase implements DescribeEntitiesServicePort {

    private final List<EntitySource> sources;

    public DescribeEntitiesUseCase(List<EntitySource> sources) {
        // Kept as given, not copied: it is a live view of what the plugins contribute, and plugins that start after
        // this one must still be seen.
        this.sources = java.util.Objects.requireNonNull(sources, "sources");
    }

    @Override
    public List<EntityDescriptor> describeEntities() {
        return sources.stream().map(EntitySource::descriptor).toList();
    }
}
