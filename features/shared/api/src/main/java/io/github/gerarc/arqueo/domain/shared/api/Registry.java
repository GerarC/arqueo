package io.github.gerarc.arqueo.domain.shared.api;

import java.util.function.Consumer;
import io.github.gerarc.arqueo.domain.shared.spi.ContributionListener;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;


/**
 * Where a plugin declares what it offers and what it is made of. Nothing is built while declaring: the kernel reads the
 * declarations of every plugin first, checks them and then builds in dependency order. Whatever a plugin declares is
 * removed when it stops.
 */
public interface Registry {

    /** A service (an interface) other plugins may need. One provider per type. */
    <T> Binding<T> provide(Class<T> type);

    /** A part private to this plugin. */
    <T> Binding<T> bind(Class<T> type);

    /**
     * Hands this plugin's constructors the live contributions to the point, wherever one asks for a list of the point's
     * type. Declare it before the classes that need it.
     */
    <T> void collect(ExtensionPoint<T> point);

    /** Something added to an extension point. */
    <T> Binding<T> contribute(ExtensionPoint<T> point);

    default <T> void contribute(ExtensionPoint<T> point, T contribution) {
        contribute(point).instance(contribution);
    }

    /**
     * Learns about the contributions to a point this plugin owns, those that exist now first. Plugins that contribute to
     * it start after this one.
     */
    <T> void listen(ExtensionPoint<T> point, ContributionListener<T> listener);

    /** Runs once everything the plugin declares is in place. */
    <A> void onStart(Class<A> type, Consumer<? super A> action);
}
