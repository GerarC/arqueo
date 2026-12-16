package io.github.gerarc.arqueo.domain.data.model;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A request to create or change one row of an editable entity.
 *
 * @param entity the entity
 * @param id     the row to change, or empty to create one
 * @param values the editable fields to set, as text; a field the request leaves out is left as it is
 * @param actor  who asks: {@code app}, or the id of a plugin
 */
public record SaveEntityCommand(String entity, Optional<String> id, Map<String, String> values, String actor) {

    public SaveEntityCommand {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(actor, "actor");
        values = Map.copyOf(values);
    }
}
