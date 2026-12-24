package io.github.gerarc.arqueo.application.shared.utils.models;

import java.util.List;
import java.util.function.Function;

/** How one type of a plugin is built. */
public record Recipe<T>(Class<T> type, List<Class<?>> needs, Function<List<Object>, ? extends T> factory,
        boolean exported) {
}
