package io.github.gerarc.arqueo.application.data.plugin;

import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/**
 * System plugin "events": the application's way to say that something happened. Events go to the kernel bus, where every
 * plugin that subscribed receives them.
 */
public final class EventsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("events", "1", "Events");
    }

    @Override
    public void start(PluginContext context) {
        context.provide(EventPublisherPort.class, context::publish);
    }
}
