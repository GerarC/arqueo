package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;

/** Holds when the condition does not. */
public record FilterNot(DataFilter filter) implements DataFilter {

    public FilterNot {
        Objects.requireNonNull(filter, "filter");
    }
}
