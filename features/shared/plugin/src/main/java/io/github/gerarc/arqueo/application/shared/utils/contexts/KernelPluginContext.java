package io.github.gerarc.arqueo.application.shared.utils.contexts;

import io.github.gerarc.arqueo.application.shared.handler.EventBus;
import io.github.gerarc.arqueo.application.shared.handler.ExtensionRegistry;
import io.github.gerarc.arqueo.application.shared.utils.models.Provided;
import io.github.gerarc.arqueo.application.shared.handler.ServiceRegistry;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;
import io.github.gerarc.arqueo.domain.shared.spi.ContributionListener;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.TrustLevel;
import io.github.gerarc.arqueo.domain.shared.spi.ServicePolicy;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.application.shared.utils.constants.KernelConstants.HOST_ID;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_DENIED;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_MISSING;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_NOT_DECLARED;

/** The context one plugin gets: the typed gateway to services, extension points and events, tagged with its id. */
public final class KernelPluginContext implements PluginContext {

    private final PluginDescriptor descriptor;
    private final ServiceRegistry services;
    private final ExtensionRegistry extensions;
    private final EventBus events;
    private final Map<TrustLevel, ServicePolicy> policies;

    public KernelPluginContext(PluginDescriptor descriptor, ServiceRegistry services, ExtensionRegistry extensions,
                        EventBus events, Map<TrustLevel, ServicePolicy> policies) {
        this.descriptor = descriptor;
        this.services = services;
        this.extensions = extensions;
        this.events = events;
        this.policies = policies;
    }

    @Override
    public PluginDescriptor descriptor() {
        return descriptor;
    }

    @Override
    public <T> void provide(Class<T> type, T service) {
        services.register(descriptor.id(), type, service);
    }

    @Override
    public <T> T service(Class<T> type) {
        return findService(type).orElseThrow(() -> new KernelException(SERVICE_MISSING, type.getName()));
    }

    @Override
    public <T> Optional<T> findService(Class<T> type) {
        Optional<Provided> provided = services.find(type);
        if (provided.isEmpty()) {
            return Optional.empty();
        }
        String provider = provided.get().pluginId();
        boolean declared = provider.equals(descriptor.id()) || provider.equals(HOST_ID) || descriptor.requires().contains(provider)
                || descriptor.optional().contains(provider);
        if (!declared) {
            throw new KernelException(SERVICE_NOT_DECLARED, descriptor.id() + " does not name " + provider + " for " + type.getName());
        }
        T service = type.cast(provided.get().service());
        ServicePolicy policy = policies.get(descriptor.trust());
        if (policy != null) {
            return Optional.of(policy.apply(descriptor, type, service));
        }
        // No policy set: bundled plugins get the service itself; any other level is denied until a policy is set.
        if (descriptor.trust() == TrustLevel.SYSTEM) {
            return Optional.of(service);
        }
        throw new KernelException(SERVICE_DENIED, "no policy for " + descriptor.trust() + " plugins");
    }

    @Override
    public <T> void contribute(ExtensionPoint<T> point, T contribution) {
        extensions.contribute(descriptor.id(), point, contribution);
    }

    @Override
    public <T> List<T> contributions(ExtensionPoint<T> point) {
        return extensions.contributions(point);
    }

    @Override
    public <T> void onContributions(ExtensionPoint<T> point, ContributionListener<T> listener) {
        extensions.listen(descriptor.id(), point, listener);
    }

    @Override
    public <E> void subscribe(Class<E> eventType, Consumer<E> listener) {
        events.subscribe(descriptor.id(), eventType, listener);
    }

    @Override
    public void publish(Object event) {
        events.publish(event);
    }
}
