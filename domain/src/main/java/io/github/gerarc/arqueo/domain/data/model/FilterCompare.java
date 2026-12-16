package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;

/**
 * Compares one field with a value.
 *
 * @param field    the field
 * @param operator how to compare
 * @param value    the value ({@code IN}: a collection of values; {@code IS_NULL}: ignored; text comparisons ignore case)
 */
public record FilterCompare(String field, CompareOperator operator, Object value) implements DataFilter {

    public FilterCompare {
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(operator, "operator");
    }
}
