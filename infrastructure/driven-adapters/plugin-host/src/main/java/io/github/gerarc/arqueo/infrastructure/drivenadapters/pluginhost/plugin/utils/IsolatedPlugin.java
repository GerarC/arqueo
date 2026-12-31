package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.WidgetContribution;
import io.github.gerarc.arqueo.pluginrunner.protocol.Json;
import io.github.gerarc.arqueo.pluginrunner.protocol.Messages;
import io.github.gerarc.arqueo.pluginrunner.protocol.RecordCodec;
import io.github.gerarc.arqueo.pluginrunner.runner.PluginRunner;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.ISOLATED_MAX_HEAP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.ISOLATED_START_TIMEOUT_SECONDS;

/**
 * Runs a plugin in a child JVM of its own and stands in for it in this process. The child gets the plugin JAR, the
 * contract and the runner on its class path, an empty environment, a private working folder, a heap limit and no way to
 * reach the database or the domain: the only thing it can do is send JSON messages, and Arqueo answers the data calls
 * with the plugin's own scopes. Widgets are the only contribution it can make. The child ends when this process
 * closes the pipe, says stop, or dies.
 */
final class IsolatedPlugin implements ArqueoPlugin {

    private final Path jar;
    private final String entry;
    private Process process;
    private Path workDir;
    private BufferedWriter toChild;

    IsolatedPlugin(Path jar, String entry) {
        this.jar = jar;
        this.entry = entry;
    }

    // S5443: the JDK creates temporary files and folders readable by their owner only.
    @SuppressWarnings("java:S5443")
    @Override
    public void register(PluginContext context) {
        List<WidgetContribution> widgets = new CopyOnWriteArrayList<>();
        CompletableFuture<Void> registered = new CompletableFuture<>();
        try {
            workDir = Files.createTempDirectory("arqueo-isolated-");
            ProcessBuilder builder = new ProcessBuilder(command()).directory(workDir.toFile())
                    .redirectError(ProcessBuilder.Redirect.DISCARD);
            builder.environment().clear();
            process = builder.start();
            toChild = new BufferedWriter(new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8));
        } catch (IOException | URISyntaxException e) {
            throw new IllegalStateException("The isolated plugin could not start", e);
        }
        Thread.ofVirtual().name("arqueo-isolated-reader").start(() -> read(context, widgets, registered));
        List<String> permissions = context.granted().stream().map(Enum::name).sorted().toList();
        send(Map.of(Messages.METHOD, Messages.HELLO, Messages.PERMISSIONS, permissions,
                Messages.SCOPES, context.grantedScopes().stream().sorted().toList()));
        try {
            registered.get(ISOLATED_START_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (Exception e) {
            unregister();
            throw new IllegalStateException("The isolated plugin did not register", e);
        }
        widgets.forEach(context::contribute);
    }

    @Override
    public void unregister() {
        if (process == null) {
            return;
        }
        try {
            send(Map.of(Messages.METHOD, Messages.STOP));
            toChild.close();
        } catch (IOException | RuntimeException _) {
            // the child may be gone already
        }
        try {
            if (!process.waitFor(2, TimeUnit.SECONDS)) {
                process.destroyForcibly();
            }
        } catch (InterruptedException _) {
            Thread.currentThread().interrupt();
            process.destroyForcibly();
        }
        deleteWorkDir();
    }

    /** Whether the child is still running. */
    boolean alive() {
        return process != null && process.isAlive();
    }

    private List<String> command() throws URISyntaxException {
        String classPath = String.join(java.io.File.pathSeparator, locationOf(ArqueoPlugin.class),
                locationOf(PluginRunner.class), jar.toAbsolutePath().toString());
        return List.of(Path.of(System.getProperty("java.home"), "bin", "java").toString(), ISOLATED_MAX_HEAP,
                "-XX:+ExitOnOutOfMemoryError", "-Dfile.encoding=UTF-8", "-Djava.io.tmpdir=" + workDir,
                "-Duser.home=" + workDir, "-cp", classPath, PluginRunner.class.getName(), entry);
    }

    private static String locationOf(Class<?> type) throws URISyntaxException {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    }

    private void read(PluginContext context, List<WidgetContribution> widgets, CompletableFuture<Void> registered) {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) Json.parse(line);
                handle(context, widgets, registered, message);
            }
        } catch (IOException | RuntimeException _) {
            // a broken line from the child is treated like the child going away
        } finally {
            registered.completeExceptionally(new IllegalStateException("The isolated plugin ended"));
        }
    }

    private void handle(PluginContext context, List<WidgetContribution> widgets, CompletableFuture<Void> registered,
            Map<String, Object> message) {
        String method = String.valueOf(message.get(Messages.METHOD));
        Object params = message.get(Messages.PARAMS);
        switch (method) {
            case Messages.CONTRIBUTE -> widgets.add(RecordCodec.decode(params, WidgetContribution.class));
            case Messages.REGISTERED -> registered.complete(null);
            case Messages.FAILED -> registered.completeExceptionally(new IllegalStateException("register failed"));
            case Messages.ENTITIES, Messages.QUERY, Messages.SAVE -> answer(context, message, method, params);
            default -> {
                // an unknown message is ignored
            }
        }
    }

    private void answer(PluginContext context, Map<String, Object> message, String method, Object params) {
        Map<String, Object> reply = new LinkedHashMap<>();
        reply.put(Messages.ID, message.get(Messages.ID));
        try {
            // The plugin's own port: its scopes are checked here, in this process, on every call.
            Object result = switch (method) {
                case Messages.ENTITIES -> context.port(QueryDataServicePort.class).entities();
                case Messages.QUERY -> context.port(QueryDataServicePort.class).query(
                        RecordCodec.<DataQuery>decode(params, DataQuery.class));
                default -> context.port(SaveDataServicePort.class).save(
                        RecordCodec.<SaveRequest>decode(params, SaveRequest.class));
            };
            reply.put(Messages.RESULT, RecordCodec.encode(result));
        } catch (RuntimeException e) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put(Messages.ERROR_TYPE, e.getClass().getSimpleName());
            error.put(Messages.ERROR_MESSAGE, String.valueOf(e.getMessage()));
            if (e instanceof DataQueryFailedException failed) {
                error.put(Messages.ERROR_CODE, failed.code());
            } else if (!(e instanceof PluginPermissionException)) {
                // Only the contract's own errors keep their message: anything else could carry data of the user.
                error.put(Messages.ERROR_TYPE, "Error");
                error.put(Messages.ERROR_MESSAGE, "internal error");
            }
            reply.put(Messages.ERROR, error);
        }
        send(reply);
    }

    private synchronized void send(Map<String, Object> message) {
        try {
            toChild.write(Json.write(message));
            toChild.newLine();
            toChild.flush();
        } catch (IOException _) {
            // the child is gone; its reader reports it
        }
    }

    private void deleteWorkDir() {
        if (workDir == null) {
            return;
        }
        try (Stream<Path> files = Files.walk(workDir)) {
            for (Path file : files.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(file);
            }
        } catch (IOException _) {
            // a temp folder that stays is harmless
        }
    }
}
