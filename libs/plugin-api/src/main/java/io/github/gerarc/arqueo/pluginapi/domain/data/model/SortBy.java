package io.github.gerarc.arqueo.pluginapi.domain.data.model;

/** One key of the order of the result: a field, a group key or the alias of an aggregate. */
public record SortBy(String field, boolean descending) {
}
