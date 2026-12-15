package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.Map;
import java.util.Optional;

/**
 * A request to change one row of an editable entity.
 *
 * @param entity the entity name
 * @param id     the row to change
 * @param values the editable fields to set, as text (for a movement: {@code type} and {@code categoryId}); a field left
 *               out stays as it is
 */
public record SaveRequest(String entity, Optional<String> id, Map<String, String> values) {

    public SaveRequest {
        values = Map.copyOf(values);
    }

    public static SaveRequest of(String entity, String id, Map<String, String> values) {
        return new SaveRequest(entity, Optional.of(id), values);
    }
}
