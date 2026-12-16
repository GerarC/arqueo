package io.github.gerarc.arqueo.application.plugin.plugin;

import io.github.gerarc.arqueo.application.plugin.usecase.NotifyViewOpenedUseCase;
import io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "view-events": builds the use cases of the feature and offers them as services. */
public final class ViewEventsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("view-events", "1", "View-events").requiring("events");
    }

    @Override
    public void start(PluginContext context) {
        EventPublisherPort eventPublisherPort = context.service(EventPublisherPort.class);
        NotifyViewOpenedServicePort notifyViewOpenedServicePort = new NotifyViewOpenedUseCase(eventPublisherPort);
        context.provide(NotifyViewOpenedServicePort.class, notifyViewOpenedServicePort);
    }
}
