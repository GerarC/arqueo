package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.ScopedPortGrant;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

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

    public PluginRuntimeContext(Set<PluginPermission> declared, Map<Class<?>, PortGrant> grants,
            PluginSettings settings) {
        this(declared, "plugin", Set.of(), grants, Map.of(), settings);
    }

    public PluginRuntimeContext(Set<PluginPermission> declared, String pluginId, Set<String> scopes,
            Map<Class<?>, PortGrant> grants,
            Map<Class<?>, ScopedPortGrant> scopedGrants, PluginSettings settings) {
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

    /** Ends the registration: the collected contributions, and no more can be added. */
    public List<Contribution> close() {
        open = false;
        // A widget is handed to the host with the data port of this plugin, so its query runs with this plugin's scopes.
        return contributions.stream().map(contribution -> contribution instanceof WidgetContribution widget
                ? (Contribution) new BoundWidget(widget, port(QueryDataServicePort.class)::query) : contribution).toList();
    }

    /** Withdraws every port handed out: later calls through them, and later requests, fail. */
    public void revoke() {
        open = false;
        revoked = true;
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
