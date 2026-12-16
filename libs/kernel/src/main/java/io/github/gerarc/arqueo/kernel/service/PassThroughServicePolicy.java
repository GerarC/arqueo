package io.github.gerarc.arqueo.kernel.service;

import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.service.spi.ServicePolicy;

/** The policy of bundled plugins: the service itself, with no wrapper. */
public final class PassThroughServicePolicy implements ServicePolicy {

    @Override
    public <T> T apply(PluginDescriptor caller, Class<T> type, T service) {
        return service;
    }
}
