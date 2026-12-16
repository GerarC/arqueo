package io.github.gerarc.arqueo.domain.data.model;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * One change made through the data layer, kept so it can be listed and undone. Only the editable fields are kept,
 * never text of the documents (descriptions).
 *
 * @param id        the change
 * @param at        when it was made
 * @param actor     who made it: {@code app}, or the id of a plugin
 * @param entity    the entity changed
 * @param entityId  the row changed
 * @param operation what was done
 * @param before    the editable fields before (empty for a creation)
 * @param after     the editable fields after
 * @param undone    whether it was undone since
 */
public record ChangeRecord(UUID id, Instant at, String actor, String entity, String entityId, ChangeOperation operation,
        Map<String, String> before, Map<String, String> after, boolean undone) {

    public ChangeRecord {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(entityId, "entityId");
        Objects.requireNonNull(operation, "operation");
        before = Map.copyOf(before);
        after = Map.copyOf(after);
    }
}
