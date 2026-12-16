package io.github.gerarc.arqueo.plugintestkit;

import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.DeleteDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveAllDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DeleteRequest;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.PluginService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.function.Function;

/**
 * A {@link PluginContext} for tests. Register the plugin with it and look at what it contributed:
 *
 * <pre>{@code
 * FakePluginContext context = new FakePluginContext()
 *         .withScopes("data:movement:read")
 *         .onQuery(query -> new DataRows(List.of(Map.of("n", 3L)), false));
 * new MyPlugin().register(context);
 * assertThat(context.contributions(WidgetContribution.class)).hasSize(1);
 * }</pre>
 *
 * It does not check scopes by itself beyond "some data scope was declared"; scopes are enforced by Arqueo, and the
 * answers of the data port are whatever the test says. Services of other plugins are the ones given to
 * {@link #withService}; a service the plugin provides is reachable with {@link #provided}.
 */
public final class FakePluginContext implements PluginContext {

    private final List<Contribution> contributions = new ArrayList<>();
    private final Set<PluginPermission> permissions = new HashSet<>();
    private final Set<String> scopes = new HashSet<>();
    private final Map<String, PluginService> provided = new HashMap<>();
    private final Map<String, PluginService> others = new HashMap<>();
    private final Map<String, String> texts = new HashMap<>();
    private final Map<String, String> settingsValues = new HashMap<>();
    private final List<SaveRequest> saves = new ArrayList<>();
    private final List<DeleteRequest> deletes = new ArrayList<>();
    private final List<String> notices = new ArrayList<>();
    private Function<DataQuery, DataRows> queries = query -> new DataRows(List.of(), false);

    public FakePluginContext withPermissions(PluginPermission... granted) {
        permissions.addAll(List.of(granted));
        return this;
    }

    public FakePluginContext withScopes(String... granted) {
        scopes.addAll(List.of(granted));
        return this;
    }

    /** What the data port answers to a query. */
    public FakePluginContext onQuery(Function<DataQuery, DataRows> answer) {
        queries = answer;
        return this;
    }

    /** A service another plugin offers, as {@code pluginId/name}. */
    public FakePluginContext withService(String pluginId, String name, PluginService service) {
        others.put(pluginId + "/" + name, service);
        return this;
    }

    /** A value of the plugin's own settings, as if the user had chosen it. */
    public FakePluginContext withSetting(String key, String value) {
        settingsValues.put(key, value);
        return this;
    }

    /** The notices the plugin asked to show, as {@code LEVEL: message}. */
    public List<String> notices() {
        return List.copyOf(notices);
    }

    /** Hands the event to every subscription of the plugin that listens to its type, as Arqueo would. */
    public void deliver(io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent event) {
        contributions(io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription.class)
                .forEach(subscription -> subscription.deliver(event));
    }

    /** A text the plugin will get from {@link #text}. */
    public FakePluginContext withText(String key, String pattern) {
        texts.put(key, pattern);
        return this;
    }

    /** What the plugin contributed so far. */
    public List<Contribution> contributions() {
        return List.copyOf(contributions);
    }

    public <T extends Contribution> List<T> contributions(Class<T> type) {
        return contributions.stream().filter(type::isInstance).map(type::cast).toList();
    }

    /** The services the plugin offered, by name. */
    public Map<String, PluginService> provided() {
        return Map.copyOf(provided);
    }

    /** The writes the plugin asked for. */
    public List<SaveRequest> saves() {
        return List.copyOf(saves);
    }

    /** The deletions the plugin asked for (alone or in a batch). */
    public List<DeleteRequest> deletes() {
        return List.copyOf(deletes);
    }

    /** Registers the plugin and returns what it contributed. */
    public List<Contribution> register(ArqueoPlugin plugin) {
        plugin.register(this);
        return contributions();
    }

    @Override
    public void contribute(Contribution contribution) {
        contributions.add(contribution);
    }

    @Override
    public Set<PluginPermission> granted() {
        return Set.copyOf(permissions);
    }

    @Override
    public Set<String> grantedScopes() {
        return Set.copyOf(scopes);
    }

    @Override
    public Executor executor() {
        return Runnable::run;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T port(Class<T> type) {
        if (type == QueryDataServicePort.class && scopes.stream().anyMatch(scope -> scope.startsWith("data:"))) {
            return (T) new QueryDataServicePort() {
                @Override
                public List<EntityInfo> entities() {
                    return List.of();
                }

                @Override
                public DataRows query(DataQuery query) {
                    return queries.apply(query);
                }
            };
        }
        if (type == SaveDataServicePort.class && scopes.stream().anyMatch(scope -> scope.endsWith(":write"))) {
            return (T) (SaveDataServicePort) request -> {
                saves.add(request);
                return request.id().orElse("new-id");
            };
        }
        if (type == DeleteDataServicePort.class && scopes.stream().anyMatch(scope -> scope.endsWith(":write"))) {
            return (T) (DeleteDataServicePort) deletes::add;
        }
        if (type == SaveAllDataServicePort.class && scopes.stream().anyMatch(scope -> scope.endsWith(":write"))) {
            return (T) (SaveAllDataServicePort) request -> {
                saves.addAll(request.saves());
                deletes.addAll(request.deletes());
                return request.saves().stream().map(save -> save.id().orElse("new-id")).toList();
            };
        }
        throw new PluginPermissionException(type.getName() + " is not available to this test plugin");
    }

    @Override
    public PluginSettings settings() {
        return new PluginSettings() {
            @Override
            public Optional<String> get(String key) {
                return Optional.ofNullable(settingsValues.get(key));
            }

            @Override
            public void put(String key, String value) {
                settingsValues.put(key, value);
            }

            @Override
            public void remove(String key) {
                settingsValues.remove(key);
            }

            @Override
            public Map<String, String> all() {
                return Map.copyOf(settingsValues);
            }
        };
    }

    @Override
    public void provide(String name, PluginService service) {
        provided.put(name, service);
    }

    @Override
    public Map<String, Object> call(String pluginId, String service, Map<String, Object> request) {
        PluginService target = others.get(pluginId + "/" + service);
        if (target == null) {
            throw new PluginPermissionException(pluginId + " offers no service " + service + " in this test");
        }
        return target.call(Map.copyOf(request));
    }

    @Override
    public void notify(String message, io.github.gerarc.arqueo.pluginapi.domain.plugin.model.NoticeLevel level) {
        notices.add(level + ": " + message);
    }

    @Override
    public String text(String key, Object... arguments) {
        String pattern = texts.getOrDefault(key, key);
        return arguments.length == 0 ? pattern : java.text.MessageFormat.format(pattern, arguments);
    }
}
