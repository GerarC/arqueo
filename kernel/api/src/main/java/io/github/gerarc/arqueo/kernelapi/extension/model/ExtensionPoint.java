package io.github.gerarc.arqueo.kernelapi.extension.model;

import java.util.Objects;

/**
 * A place where plugins add things. The plugin that owns the concept publishes the constant (for example the
 * statement parser point of the statements plugin) and decides what a contribution may do; the kernel only connects
 * contributors and owner.
 *
 * @param id   unique name of the point (for example {@code statement.parser})
 * @param type what a contribution looks like
 * @param <T>  the type of a contribution
 */
public record ExtensionPoint<T>(String id, Class<T> type) {

    public ExtensionPoint {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        Objects.requireNonNull(type, "type");
    }
}
