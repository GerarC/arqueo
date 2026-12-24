package io.github.gerarc.arqueo.application.shared.service.impl;

import io.github.gerarc.arqueo.application.shared.handler.EventBus;
import io.github.gerarc.arqueo.application.shared.handler.ServiceRegistry;
import io.github.gerarc.arqueo.application.shared.utils.models.Provided;
import io.github.gerarc.arqueo.application.shared.utils.models.Recipe;
import io.github.gerarc.arqueo.domain.shared.api.Events;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.TrustLevel;
import io.github.gerarc.arqueo.domain.shared.spi.ServicePolicy;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DEPENDENCY_CYCLE;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_DENIED;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_MISSING;

/** Builds what one plugin declared and puts it into the kernel. Each type is built once. */
public final class PluginAssembly {

    private final PluginDescriptor descriptor;
    private final DeclaringRegistry declared;
    private final ServiceRegistry services;
    private final Map<TrustLevel, ServicePolicy> policies;
    private final EventBus events;
    private final Map<Class<?>, Object> built = new HashMap<>();
    private final Set<Class<?>> building = new HashSet<>();

    public PluginAssembly(PluginDescriptor descriptor, DeclaringRegistry declared, ServiceRegistry services,
            Map<TrustLevel, ServicePolicy> policies, EventBus events) {
        this.events = events;
        this.descriptor = descriptor;
        this.declared = declared;
        this.services = services;
        this.policies = policies;
    }

    public void start() {
        declared.recipes().values().stream().filter(Recipe::exported).forEach(this::export);
        declared.steps().forEach(step -> step.action().accept(values(step.needs())));
    }

    private <T> void export(Recipe<T> recipe) {
        services.register(descriptor.id(), recipe.type(), recipe.type().cast(value(recipe.type())));
    }

    private List<Object> values(List<Class<?>> types) {
        return types.stream().<Object>map(this::value).toList();
    }

    private Object value(Class<?> type) {
        Recipe<?> recipe = declared.recipes().get(type);
        if (recipe == null) {
            if (type == Events.class) {
                Events allowed = fromOthers(Events.class);
                return new PluginEvents(descriptor.id(), events, allowed::publish);
            }
            return fromOthers(type);
        }
        Object existing = built.get(type);
        if (existing != null) {
            return existing;
        }
        if (!building.add(type)) {
            throw new KernelException(DEPENDENCY_CYCLE, type.getName() + " needs itself in " + descriptor.id());
        }
        Object value = recipe.factory().apply(values(recipe.needs()));
        built.put(type, value);
        return value;
    }

    private <T> T fromOthers(Class<T> type) {
        Provided provided = services.find(type)
                .orElseThrow(() -> new KernelException(SERVICE_MISSING, type.getName()));
        T service = type.cast(provided.service());
        ServicePolicy policy = policies.get(descriptor.trust());
        if (policy != null && !provided.pluginId().equals(descriptor.id())) {
            return policy.apply(descriptor, type, service);
        }
        // No policy set: bundled plugins get the service itself; any other level is denied until a policy is set.
        if (descriptor.trust() == TrustLevel.SYSTEM || provided.pluginId().equals(descriptor.id())) {
            return service;
        }
        throw new KernelException(SERVICE_DENIED, "no policy for " + descriptor.trust() + " plugins");
    }
}
