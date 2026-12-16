package io.github.gerarc.arqueo.kernelapi.plugin.api;

import io.github.gerarc.arqueo.kernelapi.extension.model.ExtensionPoint;
import io.github.gerarc.arqueo.kernelapi.extension.spi.ContributionListener;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Everything a plugin may do with the kernel while it runs. Whatever it registers here is removed when it stops.
 */
public interface PluginContext {

    /** The descriptor of the plugin this context belongs to. */
    PluginDescriptor descriptor();

    /** Offers a service (an interface) to the plugins that name this plugin in their descriptor. One provider per type. */
    <T> void provide(Class<T> type, T service);

    /** A service of a plugin named in this plugin's descriptor; fails when there is none or it is not declared. */
    <T> T service(Class<T> type);

    /** The same, empty when no running plugin provides it. */
    <T> Optional<T> findService(Class<T> type);

    /** Adds something to an extension point owned by another plugin. */
    <T> void contribute(ExtensionPoint<T> point, T contribution);

    /** What is contributed to the point now. */
    <T> List<T> contributions(ExtensionPoint<T> point);

    /** Learns about contributions to a point this plugin owns, those that exist now first. */
    <T> void onContributions(ExtensionPoint<T> point, ContributionListener<T> listener);

    /** Receives every published event of this type (or a subtype). */
    <E> void subscribe(Class<E> eventType, Consumer<E> listener);

    /** Gives an event to every subscriber; a failing subscriber never affects the publisher. */
    void publish(Object event);
}
