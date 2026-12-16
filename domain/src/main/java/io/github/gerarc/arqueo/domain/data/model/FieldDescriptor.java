package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;
import java.util.Optional;

/**
 * One field of an entity of the catalog.
 *
 * @param name          the field name, as queries refer to it
 * @param type          the type of its values
 * @param sensitive     whether it needs its own permission (it may name people or hold tax data)
 * @param currencyField for an amount, the field that holds its currency: amounts of different currencies are never
 *                      added together, so an aggregate of an amount is always split by that field
 */
public record FieldDescriptor(String name, FieldType type, boolean sensitive, Optional<String> currencyField) {

    public FieldDescriptor {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(currencyField, "currencyField");
    }

    public static FieldDescriptor of(String name, FieldType type) {
        return new FieldDescriptor(name, type, false, Optional.empty());
    }

    public static FieldDescriptor sensitive(String name, FieldType type) {
        return new FieldDescriptor(name, type, true, Optional.empty());
    }

    public static FieldDescriptor amount(String name, String currencyField) {
        return new FieldDescriptor(name, FieldType.DECIMAL, false, Optional.of(currencyField));
    }
}
