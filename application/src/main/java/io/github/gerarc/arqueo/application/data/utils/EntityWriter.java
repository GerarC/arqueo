package io.github.gerarc.arqueo.application.data.utils;

import java.util.Map;
import java.util.Set;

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
}
