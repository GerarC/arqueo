package io.github.gerarc.arqueo.domain.data.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * One logical entity of the catalog (not a table): its name and the fields a query can use.
 *
 * @param name   the entity name, as queries refer to it
 * @param fields its fields, in the order rows show them
 */
public record EntityDescriptor(String name, List<FieldDescriptor> fields) {

    public EntityDescriptor {
        Objects.requireNonNull(name, "name");
        fields = List.copyOf(fields);
    }

    public Optional<FieldDescriptor> field(String fieldName) {
        return fields.stream().filter(field -> field.name().equals(fieldName)).findFirst();
    }
}
