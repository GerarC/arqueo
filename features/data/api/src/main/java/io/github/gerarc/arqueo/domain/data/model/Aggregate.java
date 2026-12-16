package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;
import java.util.Optional;

/**
 * One value computed for every group.
 *
 * @param function what to compute
 * @param field    the field it reads ({@code COUNT} needs none)
 * @param alias    the name of the value in the result
 */
public record Aggregate(AggregateFunction function, Optional<String> field, String alias) {

    public Aggregate {
        Objects.requireNonNull(function, "function");
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(alias, "alias");
    }
}
