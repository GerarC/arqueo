package io.github.gerarc.arqueo.application.plugin.plugin;

import io.github.gerarc.arqueo.application.plugin.usecase.NotifyViewOpenedUseCase;
import io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** System plugin "view-events": builds the use cases of the feature and offers them as services. */
public final class ViewEventsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("view-events", "1", "View-events");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(NotifyViewOpenedServicePort.class)
                .with(NotifyViewOpenedUseCase.class);
    }
}
