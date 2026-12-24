package io.github.gerarc.arqueo.application.shared.utils.models;

import java.util.List;
import java.util.function.Consumer;

/** Something a plugin does while starting, with what it needs for it. */
public record Step(List<Class<?>> needs, Consumer<List<Object>> action) {
}
