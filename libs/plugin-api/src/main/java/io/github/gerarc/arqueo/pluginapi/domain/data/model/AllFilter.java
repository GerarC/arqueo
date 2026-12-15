package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.List;

/** Holds when every one of the conditions holds. */
public record AllFilter(List<QueryFilter> filters) implements QueryFilter {

    public AllFilter {
        filters = List.copyOf(filters);
    }
}
