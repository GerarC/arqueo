package io.github.gerarc.arqueo.domain.data.model;

import java.util.Objects;

/**
 * A request to delete one row of an editable entity.
 *
 * @param entity the entity
 * @param id     the row
 * @param actor  who asks: {@code app}, or the id of a plugin
 */
public record DeleteEntityCommand(String entity, String id, String actor) {

    public DeleteEntityCommand {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(actor, "actor");
    }
}
