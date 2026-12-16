package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginCatalogPort;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginRuntimePort;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.Dependencies;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginServices;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.Found;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.LoadedPlugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PluginLoadResult;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.ScopedPortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.ApprovalFile;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.ContractPorts;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.FileHashes;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginJarLoader;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginSettingsFile;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.DATA_FOLDER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.SETTINGS_FILE;

/**
 * Reads the plugins folder and runs the approved plugins. With no folder (demo mode, tests) there are no plugins and
 * nothing external can run. {@link #load} looks at the folder the first time; after that plugins are started and
 * stopped one by one ({@link #activate}, {@link #deactivate}) and the folder can be looked at again ({@link #rescan}),
 * all without a restart. After every change the listeners are told, so the application can take the contributions in
 * use again from {@link #contributions}. The ports plugins may receive are registered with {@link #offer} and are
 * looked up when a plugin asks, so they can be added after the plugins were loaded.
 */
public final class PluginHostAdapter implements PluginCatalogPort, PluginRuntimePort {

    private final System.Logger log = System.getLogger(PluginHostAdapter.class.getName());

    private final Optional<Path> directory;
    private final Map<Class<?>, PortGrant> grants = new HashMap<>();
    private final Map<Class<?>, ScopedPortGrant> scopedGrants = new HashMap<>();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    /** What was found, by file name (so the plugins keep the folder order). */
    private final SortedMap<String, Found> found = new TreeMap<>();
    private final PluginServices services = new PluginServices();
    private Map<String, Set<String>> reservedIds = Map.of();

    public PluginHostAdapter(Optional<Path> directory) {
        this.directory = directory;
        services.onCutOff(this::cutOff);
    }

    /**
     * Offers a port to the plugins that declare its permission. The port of the contract it serves, and the permission
     * that port needs, are read from the port itself.
     *
     * @throws IllegalArgumentException when the object serves no port of the contract, or more than one
     */
    public synchronized void offer(Object port) {
        Class<?> type = ContractPorts.portOf(port);
        RequiresPermission required = type.getAnnotation(RequiresPermission.class);
        grants.put(type, new PortGrant(required.value(), port));
    }

    /**
     * Offers a port whose answers depend on the scopes of the plugin that asks: every plugin that declared a scope
     * starting with the prefix gets its own instance, built by the factory from its id and the scopes it declared.
     */
    public synchronized <T> void offerScoped(Class<T> type, String scopePrefix,
            BiFunction<String, Set<String>, T> factory) {
        scopedGrants.put(type, new ScopedPortGrant(scopePrefix, factory::apply));
    }

    /** Where the notices plugins ask to show go (on the thread of the plugin that sent them). */
    public void onNotice(java.util.function.Consumer<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice> sink) {
        services.onNotice(Objects.requireNonNull(sink, "sink"));
    }

    /** Called after plugins were started or stopped, on the thread that changed them. */
    public void addListener(Runnable listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Looks at the plugins folder for the first time and loads the approved, compatible plugins.
     *
     * @param reservedIds ids a plugin may not use, per kind of contribution (for example the built-in parsers); its
     *                    keys are the kinds the application has a place for, any other kind makes a plugin fail
     */
    public PluginLoadResult load(Map<String, Set<String>> reservedIds) {
        synchronized (this) {
            this.reservedIds = Map.copyOf(reservedIds);
            scan();
        }
        changed();
        return new PluginLoadResult(contributions(), plugins());
    }

    /** What the running plugins contribute now, in plugin file order. */
    public synchronized List<Contribution> contributions() {
        return found.values().stream().flatMap(entry -> entry.plugin().contributions().stream()).toList();
    }

    @Override
    public synchronized List<PluginInfo> plugins() {
        if (directory.isEmpty()) {
            return List.of();
        }
        Map<String, String> approved = new ApprovalFile(directory.get()).read();
        return found.values().stream()
                .map(entry -> entry.plugin().info().withApproved(approved.containsKey(entry.plugin().info().sha256())))
                .toList();
    }

    @Override
    public void activate(String sha256) {
        boolean started = false;
        synchronized (this) {
            for (Map.Entry<String, Found> entry : List.copyOf(found.entrySet())) {
                Found plugin = entry.getValue();
                if (plugin.plugin().info().sha256().equals(sha256) && plugin.plugin().running().isEmpty()) {
                    LoadedPlugin loaded = new PluginJarLoader(takenIds(), grants, scopedGrants, reservedIds.keySet(), this::settingsOf, services).load(plugin.jar(), sha256, true);
                    found.put(entry.getKey(), new Found(plugin.jar(), loaded));
                    logStatus(loaded);
                    started = true;
                }
            }
        }
        if (started) {
            changed();
        }
    }

    @Override
    public void deactivate(String sha256) {
        boolean stopped = false;
        synchronized (this) {
            for (Map.Entry<String, Found> entry : List.copyOf(found.entrySet())) {
                Found plugin = entry.getValue();
                if (plugin.plugin().info().sha256().equals(sha256)) {
                    found.put(entry.getKey(), new Found(plugin.jar(), stopped(plugin.plugin())));
                    stopped |= plugin.plugin().running().isPresent();
                }
            }
            stopped |= stopOrphans();
        }
        if (stopped) {
            changed();
        }
    }

    /**
     * A plugin was cut off for failing or for taking too long: it is stopped for good (its code is unloaded) and listed as
     * failed with the reason, still approved, so the user can start it again from Settings.
     */
    private void cutOff(String pluginId, String reason) {
        // On a thread of its own: the plugin's own threads are shut down while it is stopped.
        Thread thread = new Thread(() -> {
            boolean stopped = false;
            synchronized (this) {
                for (Map.Entry<String, Found> entry : List.copyOf(found.entrySet())) {
                    LoadedPlugin plugin = entry.getValue().plugin();
                    if (plugin.info().fileName().equals(pluginId) && plugin.running().isPresent()) {
                        PluginJarLoader.stop(plugin.running().get());
                        PluginInfo info = plugin.info();
                        log.log(System.Logger.Level.WARNING, "Plugin {0}: cut off ({1})", pluginId, reason);
                        found.put(entry.getKey(), new Found(entry.getValue().jar(), new LoadedPlugin(new PluginInfo(
                                info.fileName(), info.sha256(), info.name(), info.version(), PluginStatus.FAILED, true,
                                info.permissions(), List.of(), Optional.of(reason)))));
                        stopped = true;
                    }
                }
            }
            if (stopped) {
                changed();
            }
        }, "arqueo-plugin-cutoff");
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    public void rescan() {
        synchronized (this) {
            scan();
        }
        changed();
    }

    /**
     * Keeps the files that are still there unchanged, stops the ones that went away or changed, and loads the new
     * ones. With no folder every plugin is stopped.
     */
    private void scan() {
        Map<String, Path> jars = new HashMap<>();
        Map<String, String> hashes = new HashMap<>();
        if (directory.isPresent() && Files.isDirectory(directory.get())) {
            for (Path jar : folders(directory.get())) {
                try {
                    String name = jar.getFileName().toString();
                    hashes.put(name, FileHashes.sha256(jar));
                    jars.put(name, jar);
                } catch (IOException e) {
                    log.log(System.Logger.Level.WARNING, "Plugin {0} could not be read", jar.getFileName());
                }
            }
        }
        for (String name : List.copyOf(found.keySet())) {
            Found plugin = found.get(name);
            if (!plugin.plugin().info().sha256().equals(hashes.get(name))) {
                stopped(plugin.plugin());
                found.remove(name);
            }
        }
        stopOrphans();
        Map<String, String> approved = directory.map(folder -> new ApprovalFile(folder).read()).orElse(Map.of());
        PluginJarLoader loader = new PluginJarLoader(takenIds(), grants, scopedGrants, reservedIds.keySet(), this::settingsOf, services);
        for (Map.Entry<String, Path> jar : loadOrder(jars)) {
            if (!found.containsKey(jar.getKey())) {
                String sha256 = hashes.get(jar.getKey());
                LoadedPlugin loaded = loader.load(jar.getValue(), sha256, approved.containsKey(sha256));
                found.put(jar.getKey(), new Found(jar.getValue(), loaded));
                logStatus(loaded);
            }
        }
    }

    /**
     * The folders in the order to load them: a plugin comes after the ones it names in {@code requires} or
     * {@code optional}, otherwise by id. A cycle or a missing dependency does not reorder anything: the plugin that
     * needs a missing one fails when it loads.
     */
    private static List<Map.Entry<String, Path>> loadOrder(Map<String, Path> folders) {
        List<Map.Entry<String, Path>> ordered = new java.util.ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (Map.Entry<String, Path> entry : new TreeMap<>(folders).entrySet()) {
            visit(entry, folders, visited, ordered);
        }
        return ordered;
    }

    private static void visit(Map.Entry<String, Path> entry, Map<String, Path> folders, Set<String> visited,
            List<Map.Entry<String, Path>> ordered) {
        if (!visited.add(entry.getKey())) {
            return;
        }
        Dependencies dependencies = PluginJarLoader.dependenciesOf(entry.getValue());
        Stream.concat(dependencies.required().stream(), dependencies.optional().stream()).sorted()
                .filter(folders::containsKey)
                .forEach(id -> visit(Map.entry(id, folders.get(id)), folders, visited, ordered));
        ordered.add(entry);
    }

    /** Stops the running plugins whose required plugins are no longer running; true when any stopped. */
    private boolean stopOrphans() {
        boolean any = false;
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Map.Entry<String, Found> entry : List.copyOf(found.entrySet())) {
                Found plugin = entry.getValue();
                if (plugin.plugin().running().isPresent() && PluginJarLoader.dependenciesOf(plugin.jar()).required()
                        .stream().anyMatch(id -> !services.isRunning(id))) {
                    found.put(entry.getKey(), new Found(plugin.jar(), stopped(plugin.plugin())));
                    changed = true;
                    any = true;
                }
            }
        }
        return any;
    }

    /**
     * The settings of the plugin with that id, in its own folder of the data folder next to the plugins folder, so two
     * plugins can never share them. They survive a new version of the plugin.
     */
    private PluginSettings settingsOf(String id) {
        return new PluginSettingsFile(directory.orElseThrow().toAbsolutePath().getParent().resolve(DATA_FOLDER)
                .resolve(id).resolve(SETTINGS_FILE));
    }

    /** The ids that are taken now: the reserved ones and those of the running plugins. */
    private Map<String, Set<String>> takenIds() {
        Map<String, Set<String>> taken = new HashMap<>();
        reservedIds.forEach((kind, ids) -> taken.put(kind, new HashSet<>(ids)));
        found.values().forEach(entry -> entry.plugin().contributions().forEach(contribution ->
                taken.computeIfAbsent(contribution.kind(), kind -> new HashSet<>()).add(contribution.id())));
        return taken;
    }

    /** Stops the plugin if it runs; what is left is listed as waiting for approval. */
    private LoadedPlugin stopped(LoadedPlugin plugin) {
        if (plugin.running().isEmpty()) {
            return plugin;
        }
        PluginJarLoader.stop(plugin.running().get());
        PluginInfo info = plugin.info();
        log.log(System.Logger.Level.INFO, "Plugin {0}: stopped", info.fileName());
        return new LoadedPlugin(new PluginInfo(info.fileName(), info.sha256(), info.name(), info.version(),
                PluginStatus.PENDING_APPROVAL, false, info.permissions(), List.of(), Optional.empty()));
    }

    private void logStatus(LoadedPlugin plugin) {
        log.log(System.Logger.Level.INFO, "Plugin {0}: {1}", plugin.info().fileName(), plugin.info().status());
    }

    private void changed() {
        for (Runnable listener : listeners) {
            try {
                listener.run();
            } catch (RuntimeException e) {
                log.log(System.Logger.Level.WARNING, "A plugin change listener failed", e);
            }
        }
    }

    /** The plugin folders: every folder directly inside the plugins folder. */
    private static List<Path> folders(Path directory) {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(Files::isDirectory)
                    .sorted(Comparator.comparing(file -> file.getFileName().toString()))
                    .toList();
        } catch (IOException _) {
            return List.of();
        }
    }
}
