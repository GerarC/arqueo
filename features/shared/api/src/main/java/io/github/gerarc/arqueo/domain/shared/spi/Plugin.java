package io.github.gerarc.arqueo.domain.shared.spi;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;

/**
 * A unit of the application. Bundled features and third-party plugins implement the same interface; they differ in the
 * trust level of their descriptor.
 */
public interface Plugin {

    /** Who this plugin is. */
    PluginDescriptor descriptor();

    /**
     * Declares what the plugin provides, contributes and needs. It must not build anything or touch the outside world:
     * the kernel calls the declared factories later, in dependency order. A failure marks the plugin as failed.
     */
    void configure(Registry registry);

    /** Releases what the plugin holds itself (threads, files). What it declared needs no cleanup. */
    default void stop() {
    }
}
