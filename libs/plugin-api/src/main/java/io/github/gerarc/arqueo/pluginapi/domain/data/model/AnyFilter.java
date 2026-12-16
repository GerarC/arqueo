package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.List;

/** Holds when at least one of the conditions holds. */
public record AnyFilter(List<QueryFilter> filters) implements QueryFilter {

    public AnyFilter {
        filters = List.copyOf(filters);
    }
}
