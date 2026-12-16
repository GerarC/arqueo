package io.github.gerarc.arqueo.pluginapi.domain.data.model;

/** A condition on the rows of an entity. */
public sealed interface QueryFilter permits CompareFilter, AllFilter, AnyFilter, NotFilter {
}
