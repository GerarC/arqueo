package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;

/** One key rows are sorted by (a field, or the name of an aggregate or group key of the result). */
public record SortKey(String field, boolean descending) {

    public SortKey {
        Objects.requireNonNull(field, "field");
    }
}
