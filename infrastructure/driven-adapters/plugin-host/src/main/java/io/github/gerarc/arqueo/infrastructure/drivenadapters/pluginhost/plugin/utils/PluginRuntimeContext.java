package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.Dependencies;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.ScopedPortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils.EventChain;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityChanged;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.SettingsContribution;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.StatusItemContribution;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.PluginService;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.CALLBACK_TIMEOUT_SECONDS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.CUT_OFF_FAILURES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.CUT_OFF_TIMEOUT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.MAX_CONSECUTIVE_FAILURES;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The context one plugin gets. It collects the contributions while the plugin registers (later calls fail) and hands
 * out a port only when the plugin declared the permission that goes with it. A port, and the plugin's settings, are
 * handed out behind a proxy, so when the plugin is stopped {@link #revoke} makes every later call through them fail,
 * even from a reference the plugin kept.
 */
public final class PluginRuntimeContext implements PluginContext {

    private final Set<PluginPermission> declared;
    private final String pluginId;
    private final Set<String> scopes;
    private final Map<Class<?>, PortGrant> grants;
    private final Map<Class<?>, ScopedPortGrant> scopedGrants;
    private final PluginSettings settings;
    private final List<Contribution> contributions = new ArrayList<>();
    private boolean open = true;
    private volatile boolean revoked;
    private final System.Logger log = System.getLogger(PluginRuntimeContext.class.getName());
    /** The plugin's one thread for callbacks and for the work it hands to {@link #executor()}. */
    private final ExecutorService worker = Executors.newSingleThreadExecutor(runnable -> daemon(runnable, "worker"));
    /** Watches the callbacks for the time limit. */
    private final ScheduledExecutorService watchdog =
            Executors.newSingleThreadScheduledExecutor(runnable -> daemon(runnable, "watchdog"));
    private final AtomicInteger failures = new AtomicInteger();
    private final AtomicInteger timeouts = new AtomicInteger();
    private final Map<String, PluginService> services = new java.util.concurrent.ConcurrentHashMap<>();
    private final Dependencies dependencies;
    private final PluginServices registry;
    private final PluginMessagesFile messages;
    private final List<Long> noticeTimes = new ArrayList<>();

    public PluginRuntimeContext(Set<PluginPermission> declared, Map<Class<?>, PortGrant> grants,
            PluginSettings settings) {
        this(declared, "plugin", Set.of(), grants, Map.of(), settings);
    }

    public PluginRuntimeContext(Set<PluginPermission> declared, String pluginId, Set<String> scopes,
            Map<Class<?>, PortGrant> grants,
            Map<Class<?>, ScopedPortGrant> scopedGrants, PluginSettings settings) {
        this(declared, pluginId, scopes, grants, scopedGrants, settings, Dependencies.NONE, new PluginServices(),
                Path.of("."));
    }

    /**
     * @param dependencies the plugins this one named in its manifest
     * @param registry     where running plugins can be found by id
     * @param folder       the plugin's own folder (its texts are in {{@code i18n}})
     */
    public PluginRuntimeContext(Set<PluginPermission> declared, String pluginId, Set<String> scopes,
            Map<Class<?>, PortGrant> grants, Map<Class<?>, ScopedPortGrant> scopedGrants, PluginSettings settings,
            Dependencies dependencies, PluginServices registry, Path folder) {
        this.dependencies = dependencies;
        this.registry = registry;
        this.messages = new PluginMessagesFile(folder);
        this.declared = Set.copyOf(declared);
        this.pluginId = pluginId;
        this.scopes = Set.copyOf(scopes);
        this.grants = grants;
        this.scopedGrants = scopedGrants;
        this.settings = revocable(PluginSettings.class, settings);
    }

    @Override
    public void contribute(Contribution contribution) {
        if (!open) {
            throw new IllegalStateException("A plugin can only contribute while it registers");
        }
        contributions.add(Objects.requireNonNull(contribution, "contribution"));
    }

    @Override
    public Set<PluginPermission> granted() {
        return declared;
    }

    @Override
    public Executor executor() {
        return command -> {
            if (revoked) {
                throw stopped(Executor.class);
            }
            guarded(command);
        };
    }

    @Override
    public Set<String> grantedScopes() {
        return scopes;
    }

    @Override
    public <T> T port(Class<T> type) {
        if (revoked) {
            throw stopped(type);
        }
        ScopedPortGrant scoped = scopedGrants.get(type);
        if (scoped != null) {
            if (scopes.stream().noneMatch(scope -> scope.startsWith(scoped.scopePrefix()))) {
                throw new PluginPermissionException(type.getName() + " needs a scope starting with " + scoped.scopePrefix());
            }
            return revocable(type, scoped.factory().apply(pluginId, scopes));
        }
        PortGrant grant = grants.get(type);
        if (grant == null) {
            throw new PluginPermissionException("The application does not offer " + type.getName() + " to plugins");
        }
        if (!declared.contains(grant.permission())) {
            throw new PluginPermissionException(type.getName() + " needs the permission " + grant.permission());
        }
        return revocable(type, grant.port());
    }

    @Override
    public PluginSettings settings() {
        if (revoked) {
            throw stopped(PluginSettings.class);
        }
        return settings;
    }

    @Override
    public void provide(String name, PluginService service) {
        if (!open) {
            throw new IllegalStateException("A plugin can only offer services while it registers");
        }
        if (!name.matches("[a-z0-9.-]{1,60}")) {
            throw new IllegalArgumentException("A service name has lowercase letters, digits, dots and hyphens");
        }
        services.put(name, Objects.requireNonNull(service, "service"));
    }

    /** Whether the plugin offers at least one service (a plugin that only offers services contributes nothing). */
    public boolean offersServices() {
        return !services.isEmpty();
    }

    /** Makes the services of this plugin callable by the plugins that depend on it. */
    public void publish() {
        registry.add(pluginId, this);
    }

    @Override
    public Map<String, Object> call(String providerId, String service, Map<String, Object> request) {
        if (revoked) {
            throw stopped(PluginContext.class);
        }
        if (!dependencies.mentions(providerId)) {
            throw new PluginPermissionException("The plugin did not declare " + providerId + " in requires or optional");
        }
        PluginRuntimeContext provider = registry.provider(providerId).orElseThrow(
                () -> new PluginPermissionException(providerId + " is not running"));
        return provider.serve(service, request);
    }

    private Map<String, Object> serve(String name, Map<String, Object> request) {
        PluginService service = services.get(name);
        if (service == null || revoked) {
            throw new PluginPermissionException("The plugin " + pluginId + " offers no service " + name);
        }
        Future<Map<String, Object>> answer = worker.submit(() -> service.call(Map.copyOf(request)));
        try {
            return Map.copyOf(answer.get(CALLBACK_TIMEOUT_SECONDS, TimeUnit.SECONDS));
        } catch (TimeoutException e) {
            answer.cancel(true);
            failed(e);
            throw new IllegalStateException("The service took too long");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (java.util.concurrent.ExecutionException | RuntimeException e) {
            // Only that it failed travels: the message of a plugin is not for the caller.
            throw new IllegalStateException("The service failed");
        }
    }

    @Override
    public void notify(String message, io.github.gerarc.arqueo.pluginapi.domain.plugin.model.NoticeLevel level) {
        if (revoked) {
            throw stopped(PluginContext.class);
        }
        long now = System.currentTimeMillis();
        synchronized (noticeTimes) {
            noticeTimes.removeIf(time -> now - time > 60_000);
            if (noticeTimes.size() >= 5) {
                return;
            }
            noticeTimes.add(now);
        }
        String text = message.length() > 200 ? message.substring(0, 200) : message;
        registry.notice(new io.github.gerarc.arqueo.domain.plugin.model.PluginNotice(pluginId, text, level.name()));
    }

    @Override
    public String text(String key, Object... arguments) {
        if (revoked) {
            throw stopped(PluginContext.class);
        }
        return messages.text(key, arguments);
    }

    /** Ends the registration: the collected contributions, and no more can be added. */
    public List<Contribution> close() {
        open = false;
        // A widget is handed to the host with the data port of this plugin, so its query runs with this plugin's scopes.
        return contributions.stream().map(this::bound).toList();
    }

    private Contribution bound(Contribution contribution) {
        if (contribution instanceof SettingsContribution section) {
            return new BoundSettings(pluginId, section, settings::get, settings::put);
        }
        if (contribution instanceof StatusItemContribution item) {
            return new BoundStatusItem(item, item.query().isPresent() ? port(QueryDataServicePort.class)::query : null);
        }
        if (contribution instanceof WidgetContribution widget) {
            return new BoundWidget(widget, port(QueryDataServicePort.class)::query);
        }
        if (contribution instanceof EventSubscription<?> subscription) {
            return guarded(subscription);
        }
        return contribution;
    }

    /**
     * The subscription as the application calls it: the event is handed to this plugin's own thread, never run on the
     * thread that published it, so a slow or broken plugin cannot hold up an import. A plugin is not told about a change
     * it made itself.
     */
    private <E extends ArqueoEvent> EventSubscription<E> guarded(EventSubscription<E> subscription) {
        return new EventSubscription<>(subscription.id(), subscription.type(), event -> {
            if (event instanceof EntityChanged changed && changed.actor().equals(pluginId)) {
                return;
            }
            int depth = EventChain.deliveringDepth();
            guarded(() -> EventChain.running(depth, () -> subscription.listener().on(event)));
        });
    }

    /** Runs a callback of the plugin on its thread with a time limit; a plugin that keeps failing gets nothing more. */
    private void guarded(Runnable callback) {
        if (revoked) {
            return;
        }
        Future<?> running = worker.submit(() -> {
            try {
                callback.run();
                failures.set(0);
                timeouts.set(0);
            } catch (Throwable e) {
                failed(e);
            }
        });
        watchdog.schedule(() -> {
            if (!running.isDone()) {
                running.cancel(true);
                failed(new TimeoutException("A plugin callback took more than " + CALLBACK_TIMEOUT_SECONDS + " s"));
            }
        }, CALLBACK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    private void failed(Throwable cause) {
        log.log(System.Logger.Level.WARNING, "A plugin callback failed (" + pluginId + ")", cause);
        if (cause instanceof TimeoutException) {
            timeouts.incrementAndGet();
        }
        if (failures.incrementAndGet() >= MAX_CONSECUTIVE_FAILURES && !revoked) {
            log.log(System.Logger.Level.WARNING, "Plugin {0} failed {1} times in a row and is cut off", pluginId,
                    MAX_CONSECUTIVE_FAILURES);
            // Timeouts count as the reason when they were most of the failures.
            String reason = timeouts.get() * 2 >= MAX_CONSECUTIVE_FAILURES ? CUT_OFF_TIMEOUT : CUT_OFF_FAILURES;
            revoke();
            registry.cutOff(pluginId, reason);
        }
    }

    private static Thread daemon(Runnable runnable, String role) {
        Thread thread = new Thread(runnable, "arqueo-plugin-" + role);
        thread.setDaemon(true);
        return thread;
    }

    /** Withdraws every port handed out: later calls through them, and later requests, fail. */
    public void revoke() {
        open = false;
        revoked = true;
        registry.remove(pluginId, this);
        worker.shutdownNow();
        watchdog.shutdownNow();
    }

    /** The target behind a proxy that refuses every call once the plugin is stopped. */
    private <T> T revocable(Class<T> type, Object target) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type},
                (proxy, method, args) -> call(type, target, proxy, method, args)));
    }

    private Object call(Class<?> type, Object target, Object proxy, Method method, Object[] args) throws Throwable {
        if (method.getDeclaringClass() == Object.class) {
            return switch (method.getName()) {
                case "equals" -> proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                default -> type.getName();
            };
        }
        if (revoked) {
            throw stopped(type);
        }
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static PluginPermissionException stopped(Class<?> type) {
        return new PluginPermissionException(type.getName() + " was withdrawn: the plugin was stopped");
    }
}
