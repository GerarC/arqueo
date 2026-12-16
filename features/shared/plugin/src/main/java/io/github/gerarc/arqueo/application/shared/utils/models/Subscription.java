package io.github.gerarc.arqueo.application.shared.utils.models;

import java.util.function.Consumer;

/** One subscriber: the plugin, the event type it wants and what to call. */
public record Subscription(String pluginId, Class<?> type, Consumer<Object> listener) {
}
