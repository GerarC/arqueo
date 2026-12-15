package io.github.gerarc.arqueo.domain.data.model;

import java.util.List;

/** Holds when every one of the conditions holds. */
public record FilterAll(List<DataFilter> filters) implements DataFilter {

    public FilterAll {
        filters = List.copyOf(filters);
    }
}
