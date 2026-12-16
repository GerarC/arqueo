package io.github.gerarc.arqueo.kernelapi.plugin.spi;

import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;

/**
 * A unit of the application. Bundled features and third-party plugins implement the same interface; they differ in the
 * trust level of their descriptor.
 */
public interface Plugin {

    /** Who this plugin is and what it needs. */
    PluginDescriptor descriptor();

    /**
     * Starts the plugin: provide services, contribute to extension points, subscribe to events. Anything it registers
     * through the context is removed by the kernel when it stops or fails. Throwing marks the plugin as failed.
     */
    void start(PluginContext context) throws Exception;

    /** Releases what the plugin holds itself (threads, files). Registrations through the context need no cleanup. */
    default void stop() {
    }
}
