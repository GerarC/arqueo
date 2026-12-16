package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;

import java.util.Map;
import java.util.Set;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_EDITABLE;

/**
 * Writes one editable entity by calling the use case that owns its rules (never SQL), and reads the editable state
 * back so a change can be logged and undone. A new editable entity is one more writer.
 */
public interface EntityWriter {

    String entity();

    /** The fields a plugin may set. */
    Set<String> editableFields();

    /** Whether the row exists. */
    boolean exists(String id);

    /** The editable fields of the row now, as text; empty when none is set. */
    Map<String, String> current(String id);

    /** Sets the editable fields to exactly these values; empty values remove what the writer holds. */
    void apply(String id, Map<String, String> values);

    /** Whether new rows can be created. */
    default boolean creatable() {
        return false;
    }

    /** Creates a row from these values (the fields the writer lists) and returns its id. */
    default String create(Map<String, String> values) {
        throw new DataQueryException(NOT_EDITABLE, entity());
    }

    /** Whether rows can be deleted. */
    default boolean deletable() {
        return false;
    }

    /** Deletes the row. */
    default void delete(String id) {
        throw new DataQueryException(NOT_EDITABLE, entity());
    }
}
