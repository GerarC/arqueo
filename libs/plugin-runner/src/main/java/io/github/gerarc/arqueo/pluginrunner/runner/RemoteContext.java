package io.github.gerarc.arqueo.pluginrunner.runner;

import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginrunner.protocol.Json;
import io.github.gerarc.arqueo.pluginrunner.protocol.Messages;
import io.github.gerarc.arqueo.pluginrunner.protocol.RecordCodec;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

/**
 * The {@link PluginContext} an isolated plugin sees: ports that forward every call to Arqueo, where the scopes are
 * checked, and no way to add anything but widgets (declarative UI only). It has no settings and no events: those need
 * callbacks, which do not cross a process boundary.
 */
final class RemoteContext implements PluginContext {

    private final PrintStream wire;
    private final Map<Long, CompletableFuture<Object>> pending = new ConcurrentHashMap<>();
    private final AtomicLong ids = new AtomicLong();
    private final CountDownLatch hello = new CountDownLatch(1);
    private final Executor executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "arqueo-isolated-plugin");
        thread.setDaemon(true);
        return thread;
    });
    private volatile Set<PluginPermission> permissions = Set.of();
    private volatile Set<String> scopes = Set.of();

    RemoteContext(PrintStream wire) {
        this.wire = wire;
    }

    /** Reads what Arqueo sends until the pipe closes or Arqueo says stop; failing every call still waiting. */
    void read(BufferedReader in) {
        try {
            String line;
            while ((line = in.readLine()) != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) Json.parse(line);
                Object method = message.get(Messages.METHOD);
                if (Messages.STOP.equals(method)) {
                    break;
                }
                if (Messages.HELLO.equals(method)) {
                    permissions = permissionsOf(message.get(Messages.PERMISSIONS));
                    scopes = Set.copyOf(strings(message.get(Messages.SCOPES)));
                    hello.countDown();
                    continue;
                }
                Object id = message.get(Messages.ID);
                CompletableFuture<Object> waiting = id == null ? null : pending.remove(((BigDecimal) id).longValue());
                if (waiting != null) {
                    if (message.containsKey(Messages.ERROR)) {
                        waiting.completeExceptionally(error(message.get(Messages.ERROR)));
                    } else {
                        waiting.complete(message.get(Messages.RESULT));
                    }
                }
            }
        } catch (IOException | RuntimeException _) {
            // the pipe is gone or the message was not ours: end the process
        } finally {
            pending.values().forEach(call -> call.completeExceptionally(new IllegalStateException("Arqueo went away")));
            hello.countDown();
        }
    }

    void awaitHello() throws InterruptedException {
        hello.await();
    }

    void registered() {
        send(Map.of(Messages.METHOD, Messages.REGISTERED));
    }

    void failed(Throwable error) {
        send(Map.of(Messages.METHOD, Messages.FAILED, Messages.ERROR_MESSAGE, error.getClass().getName()));
    }

    @Override
    public void contribute(Contribution contribution) {
        if (!(contribution instanceof WidgetContribution)) {
            throw new UnsupportedOperationException(
                    "An isolated plugin can only add widgets: other contributions need callbacks");
        }
        send(Map.of(Messages.METHOD, Messages.CONTRIBUTE, Messages.PARAMS, RecordCodec.encode(contribution)));
    }

    @Override
    public Set<PluginPermission> granted() {
        return permissions;
    }

    @Override
    public Executor executor() {
        return executor;
    }

    @Override
    public Set<String> grantedScopes() {
        return scopes;
    }

    @Override
    public <T> T port(Class<T> type) {
        if (type == QueryDataServicePort.class) {
            return type.cast(proxy(type, (method, args) -> switch (method) {
                case "entities" -> RecordCodec.<List<EntityInfo>>decode(call(Messages.ENTITIES, null),
                        QueryDataServicePort.class.getMethod("entities").getGenericReturnType());
                case "query" -> RecordCodec.<DataRows>decode(call(Messages.QUERY, args[0]), DataRows.class);
                default -> throw new UnsupportedOperationException(method);
            }));
        }
        if (type == SaveDataServicePort.class) {
            return type.cast(proxy(type, (method, args) -> RecordCodec.<String>decode(call(Messages.SAVE, args[0]),
                    String.class)));
        }
        throw new PluginPermissionException("An isolated plugin can read and write data, nothing else");
    }

    @Override
    public PluginSettings settings() {
        throw new UnsupportedOperationException("An isolated plugin has no settings");
    }

    private interface Call {

        Object invoke(String method, Object[] args) throws Exception;
    }

    private static Object proxy(Class<?> type, Call call) {
        return Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, (self, method, args) -> {
            try {
                return call.invoke(method.getName(), args);
            } catch (java.lang.reflect.InvocationTargetException e) {
                throw e.getCause();
            }
        });
    }

    private Object call(String method, Object argument) throws Exception {
        long id = ids.incrementAndGet();
        CompletableFuture<Object> answer = new CompletableFuture<>();
        pending.put(id, answer);
        Map<String, Object> message = new java.util.LinkedHashMap<>();
        message.put(Messages.ID, id);
        message.put(Messages.METHOD, method);
        message.put(Messages.PARAMS, RecordCodec.encode(argument));
        send(message);
        try {
            return answer.get();
        } catch (ExecutionException e) {
            throw e.getCause() instanceof Exception cause ? cause : e;
        }
    }

    private synchronized void send(Map<String, Object> message) {
        wire.println(Json.write(message));
    }

    private static RuntimeException error(Object tree) {
        Map<?, ?> error = (Map<?, ?>) tree;
        String message = String.valueOf(error.get(Messages.ERROR_MESSAGE));
        if (PluginPermissionException.class.getSimpleName().equals(error.get(Messages.ERROR_TYPE))) {
            return new PluginPermissionException(message);
        }
        if (DataQueryFailedException.class.getSimpleName().equals(error.get(Messages.ERROR_TYPE))) {
            return new DataQueryFailedException(String.valueOf(error.get(Messages.ERROR_CODE)), message);
        }
        return new IllegalStateException(message);
    }

    private static Set<PluginPermission> permissionsOf(Object tree) {
        Set<PluginPermission> out = EnumSet.noneOf(PluginPermission.class);
        strings(tree).forEach(name -> out.add(PluginPermission.valueOf(name)));
        return out;
    }

    private static List<String> strings(Object tree) {
        return tree == null ? List.of() : ((List<?>) tree).stream().map(String::valueOf).toList();
    }
}
