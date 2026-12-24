package io.github.gerarc.arqueo.application.data.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Events;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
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
    public void configure(Registry registry) {
        registry.provide(EventPublisherPort.class)
                .from(Events.class, events -> events::publish);
    }
}
