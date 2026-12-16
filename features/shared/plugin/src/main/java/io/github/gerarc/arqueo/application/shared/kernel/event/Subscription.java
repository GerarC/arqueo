package io.github.gerarc.arqueo.application.shared.kernel.event;

import java.util.function.Consumer;

/** One subscriber: the plugin, the event type it wants and what to call. */
public record Subscription(String pluginId, Class<?> type, Consumer<Object> listener) {
}
