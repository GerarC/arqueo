package io.github.gerarc.arqueo.application.shared.kernel.plugin;

import io.github.gerarc.arqueo.application.shared.kernel.event.EventBus;
import io.github.gerarc.arqueo.application.shared.kernel.extension.ExtensionRegistry;
import io.github.gerarc.arqueo.application.shared.kernel.service.PassThroughServicePolicy;
import io.github.gerarc.arqueo.application.shared.kernel.service.Provided;
import io.github.gerarc.arqueo.application.shared.kernel.service.ServiceRegistry;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.PluginState;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;
import io.github.gerarc.arqueo.domain.shared.model.TrustLevel;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.domain.shared.spi.ServicePolicy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;

import static io.github.gerarc.arqueo.application.shared.kernel.plugin.utils.constants.KernelConstants.HOST_ID;
import static io.github.gerarc.arqueo.application.shared.kernel.plugin.utils.constants.KernelConstants.LOGGER_NAME;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DEPENDENCY_FAILED;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DUPLICATE_PLUGIN;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.SERVICE_MISSING;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.START_FAILED;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.UNKNOWN_PLUGIN;

/**
 * The microkernel. Plugins are registered, then started in dependency order; each one gets a context through which it
 * provides services, contributes to extension points and listens to events. Stopping or failing a plugin removes
 * everything it registered and stops the plugins that depend on it.
 */
public final class PluginKernel implements AutoCloseable {

    private final System.Logger log = System.getLogger(LOGGER_NAME);
    private final ServiceRegistry services = new ServiceRegistry();
    private final ExtensionRegistry extensions = new ExtensionRegistry(log);
    private final EventBus events = new EventBus(log);
    private final Map<TrustLevel, ServicePolicy> policies = new EnumMap<>(TrustLevel.class);
    private final Map<String, PluginEntry> entries = new LinkedHashMap<>();
    private final List<String> startOrder = new ArrayList<>();
    private final DependencyResolver resolver = new DependencyResolver();

    public PluginKernel() {
        policies.put(TrustLevel.SYSTEM, new PassThroughServicePolicy());
    }

    /** Sets what the kernel puts around the services handed to plugins of one trust level. */
    public synchronized void setServicePolicy(TrustLevel trust, ServicePolicy policy) {
        policies.put(trust, policy);
    }

    /**
     * Offers a service that belongs to the program that owns the kernel (where the database file is, how to ask for a
     * password). Every plugin may use host services without naming a provider.
     */
    public <T> void provideHostService(Class<T> type, T service) {
        services.registerHost(HOST_ID, type, service);
    }

    /** Makes a plugin known to the kernel (stopped until started). */
    public synchronized void register(Plugin plugin) {
        String id = plugin.descriptor().id();
        if (entries.containsKey(id)) {
            throw new KernelException(DUPLICATE_PLUGIN, id);
        }
        entries.put(id, new PluginEntry(plugin));
    }

    /**
     * Registers every plugin the class path declares in {@code META-INF/services} for the {@code Plugin} interface (the
     * bundled system plugins). A provider that cannot be created is logged and skipped.
     *
     * @return how many were registered
     */
    public synchronized int discover(ClassLoader loader) {
        int found = 0;
        Iterator<Plugin> providers = ServiceLoader.load(Plugin.class, loader).iterator();
        while (true) {
            try {
                if (!providers.hasNext()) {
                    return found;
                }
                register(providers.next());
                found++;
            } catch (ServiceConfigurationError | KernelException e) {
                log.log(System.Logger.Level.ERROR, "A plugin declared on the class path was skipped", e);
            }
        }
    }

    /** Resolves and starts every registered plugin that is not running, dependencies first. */
    public synchronized List<PluginStatus> startAll() {
        Map<String, PluginDescriptor> descriptors = new LinkedHashMap<>();
        entries.forEach((id, e) -> descriptors.put(id, e.plugin().descriptor()));
        Resolution resolution = resolver.resolve(descriptors);
        resolution.failures().forEach((id, status) -> {
            if (entries.get(id).status().state() != PluginState.RUNNING) {
                entries.get(id).status(status);
            }
        });
        for (String id : resolution.order()) {
            startOne(entries.get(id));
        }
        return statuses();
    }

    /** Starts one plugin and, first, the plugins it needs. */
    public synchronized PluginStatus start(String id) {
        PluginEntry entry = entry(id);
        return startWithDependencies(entry, new ArrayList<>());
    }

    /** Stops a plugin after every running plugin that depends on it. Returns the plugins stopped, dependents first. */
    public synchronized List<PluginStatus> stop(String id) {
        PluginEntry entry = entry(id);
        List<PluginStatus> stopped = new ArrayList<>();
        stopWithDependents(entry, stopped);
        return stopped;
    }

    /** The exception that made a plugin fail to start, when there was one. */
    public synchronized Optional<Throwable> failureOf(String id) {
        return Optional.ofNullable(entry(id).failure());
    }

    /** The status of every registered plugin, in registration order. */
    public synchronized List<PluginStatus> statuses() {
        return entries.values().stream().map(PluginEntry::status).toList();
    }

    /** The service of a type, for the host that owns the kernel (no dependency check, no policy). */
    public <T> T service(Class<T> type) {
        Provided provided = services.find(type).orElseThrow(() -> new KernelException(SERVICE_MISSING, type.getName()));
        return type.cast(provided.service());
    }

    /** What the plugins contributed to an extension point, for the host that owns the kernel. */
    public <T> List<T> contributions(ExtensionPoint<T> point) {
        return extensions.contributions(point);
    }

    /** Lets the host program listen to events the plugins publish (to bridge them to older machinery). */
    public <E> void subscribe(Class<E> eventType, java.util.function.Consumer<E> listener) {
        events.subscribe(HOST_ID, eventType, listener);
    }

    /** Publishes an event as the host. */
    public void publish(Object event) {
        events.publish(event);
    }

    /** Stops every running plugin, the last started first. */
    @Override
    public synchronized void close() {
        List<String> reversed = new ArrayList<>(startOrder);
        Collections.reverse(reversed);
        for (String id : reversed) {
            PluginEntry entry = entries.get(id);
            if (entry != null && entry.status().state() == PluginState.RUNNING) {
                stopOne(entry);
            }
        }
    }

    private PluginEntry entry(String id) {
        PluginEntry entry = entries.get(id);
        if (entry == null) {
            throw new KernelException(UNKNOWN_PLUGIN, id);
        }
        return entry;
    }

    private PluginStatus startWithDependencies(PluginEntry entry, List<String> visiting) {
        PluginDescriptor d = entry.plugin().descriptor();
        if (entry.status().state() == PluginState.RUNNING) {
            return entry.status();
        }
        if (visiting.contains(d.id())) {
            return entry.status();
        }
        visiting.add(d.id());
        for (String required : d.requires()) {
            PluginEntry dep = entries.get(required);
            if (dep == null || startWithDependencies(dep, visiting).state() != PluginState.RUNNING) {
                PluginStatus failed = PluginStatus.failed(d.id(), DEPENDENCY_FAILED, required);
                entry.status(failed);
                return failed;
            }
        }
        for (String optional : d.optional()) {
            PluginEntry dep = entries.get(optional);
            if (dep != null) {
                startWithDependencies(dep, visiting);
            }
        }
        return startOne(entry);
    }

    private PluginStatus startOne(PluginEntry entry) {
        PluginDescriptor d = entry.plugin().descriptor();
        if (entry.status().state() == PluginState.RUNNING) {
            return entry.status();
        }
        for (String required : d.requires()) {
            PluginEntry dep = entries.get(required);
            if (dep == null || dep.status().state() != PluginState.RUNNING) {
                entry.status(PluginStatus.failed(d.id(), DEPENDENCY_FAILED, required));
                return entry.status();
            }
        }
        KernelPluginContext context = new KernelPluginContext(d, services, extensions, events, policies);
        try {
            entry.plugin().start(context);
            entry.status(PluginStatus.running(d.id()));
            startOrder.remove(d.id());
            startOrder.add(d.id());
        } catch (Exception | LinkageError e) {
            log.log(System.Logger.Level.ERROR, "Plugin " + d.id() + " failed to start", e);
            release(entry);
            entry.failure(e);
            entry.status(PluginStatus.failed(d.id(), START_FAILED, String.valueOf(e.getMessage())));
        }
        return entry.status();
    }

    private void stopWithDependents(PluginEntry entry, List<PluginStatus> stopped) {
        String id = entry.plugin().descriptor().id();
        if (entry.status().state() != PluginState.RUNNING) {
            return;
        }
        for (PluginEntry other : List.copyOf(entries.values())) {
            PluginDescriptor od = other.plugin().descriptor();
            if (other.status().state() == PluginState.RUNNING
                    && (od.requires().contains(id) || od.optional().contains(id))) {
                stopWithDependents(other, stopped);
            }
        }
        stopOne(entry);
        stopped.add(entry.status());
    }

    private void stopOne(PluginEntry entry) {
        release(entry);
        entry.status(PluginStatus.stopped(entry.plugin().descriptor().id()));
        startOrder.remove(entry.plugin().descriptor().id());
    }

    /** Lets the plugin release its own resources and removes everything it registered. */
    private void release(PluginEntry entry) {
        String id = entry.plugin().descriptor().id();
        try {
            entry.plugin().stop();
        } catch (Exception | LinkageError e) {
            log.log(System.Logger.Level.WARNING, "Plugin " + id + " failed to stop cleanly", e);
        }
        services.removeAll(id);
        extensions.removeAll(id);
        events.removeAll(id);
    }
}
