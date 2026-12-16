package io.github.gerarc.arqueo.application.shared.handler;

import io.github.gerarc.arqueo.application.shared.utils.models.Provided;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_DUPLICATE;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_NOT_INTERFACE;

/** The services the running plugins provide, by interface. One provider per interface. */
public final class ServiceRegistry {

    private final Map<Class<?>, Provided> byType = new HashMap<>();

    /** Registers a service of a plugin; the type must be an interface nobody provides yet (policies wrap interfaces). */
    public synchronized <T> void register(String pluginId, Class<T> type, T service) {
        if (!type.isInterface()) {
            throw new KernelException(SERVICE_NOT_INTERFACE, type.getName());
        }
        registerAny(pluginId, type, service);
    }

    /** Registers a service of the host program, which may be of any type (a value such as where the database is). */
    public synchronized <T> void registerHost(String hostId, Class<T> type, T service) {
        registerAny(hostId, type, service);
    }

    private <T> void registerAny(String pluginId, Class<T> type, T service) {
        Provided existing = byType.get(type);
        if (existing != null) {
            throw new KernelException(SERVICE_DUPLICATE, type.getName() + " is already provided by " + existing.pluginId());
        }
        byType.put(type, new Provided(pluginId, service));
    }

    /** The provider of a type, if one is running. */
    public synchronized Optional<Provided> find(Class<?> type) {
        return Optional.ofNullable(byType.get(type));
    }

    /** Forgets every service of a plugin. */
    public synchronized void removeAll(String pluginId) {
        List<Class<?>> mine = new ArrayList<>();
        byType.forEach((type, provided) -> {
            if (provided.pluginId().equals(pluginId)) {
                mine.add(type);
            }
        });
        mine.forEach(byType::remove);
    }
}
