package io.github.gerarc.arqueo.kernelapi.service.spi;

import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;

/**
 * What the kernel puts around a service before it hands it to a plugin of one trust level: nothing for bundled plugins,
 * scopes, audit and limits for user plugins. It always returns the same typed interface.
 */
public interface ServicePolicy {

    /**
     * @param caller  the plugin that asks
     * @param type    the service interface
     * @param service the real service
     * @return what the caller gets: the service itself or a guarded stand-in of the same type
     */
    <T> T apply(PluginDescriptor caller, Class<T> type, T service);
}
