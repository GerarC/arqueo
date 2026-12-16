package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;

import java.util.List;

/** Tells which entities, and which fields of each, can be asked about. */
public interface DescribeEntitiesServicePort {

    List<EntityDescriptor> describeEntities();
}
