package io.github.gerarc.arqueo.pluginapi.domain.data.model;

/**
 * Compares one field with a value.
 *
 * @param field    the field
 * @param operator how to compare
 * @param value    the value ({@code IN}: a collection; {@code IS_NULL}: ignored). Text comparisons ignore case; dates
 *                 and decimals may be given as text ({@code 2025-01-31}, {@code 12.50})
 */
public record CompareFilter(String field, Operator operator, Object value) implements QueryFilter {
}
