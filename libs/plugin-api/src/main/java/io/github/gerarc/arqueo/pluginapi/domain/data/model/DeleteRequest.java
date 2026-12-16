package io.github.gerarc.arqueo.pluginapi.domain.data.model;

/**
 * A request to delete one row of an editable entity.
 *
 * @param entity the entity name
 * @param id     the row
 */
public record DeleteRequest(String entity, String id) {
}
