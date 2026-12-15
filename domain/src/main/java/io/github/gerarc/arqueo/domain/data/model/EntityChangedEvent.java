package io.github.gerarc.arqueo.domain.data.model;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

/**
 * A row of an editable entity was changed through the data layer.
 *
 * @param entity    the entity
 * @param entityId  the row
 * @param operation what was done
 * @param actor     {@code app} or the id of a plugin
 */
public record EntityChangedEvent(String entity, String entityId, ChangeOperation operation, String actor)
        implements DomainEvent {
}
