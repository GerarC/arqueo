package io.github.gerarc.arqueo.domain.data.model;

import java.util.List;

/** Holds when at least one of the conditions holds. */
public record FilterAny(List<DataFilter> filters) implements DataFilter {

    public FilterAny {
        filters = List.copyOf(filters);
    }
}
