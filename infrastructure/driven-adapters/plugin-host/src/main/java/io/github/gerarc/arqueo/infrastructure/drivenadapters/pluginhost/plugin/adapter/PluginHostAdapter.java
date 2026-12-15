package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginCatalogPort;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.LoadedPlugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PluginLoadResult;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.ApprovalFile;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.ContractPorts;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.FileHashes;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginJarLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.JAR_SUFFIX;

/**
 * Reads the plugins folder. With no folder (demo mode, tests) there are no plugins and nothing external can run.
 * The folder is looked at once, by {@link #load}; {@link #plugins} reports that result with the approvals as they are
 * now. The ports plugins may receive are registered with {@link #offer} and are looked up when a plugin asks, so they
 * can be added after the plugins were loaded.
 */
public final class PluginHostAdapter implements PluginCatalogPort {

    private final System.Logger log = System.getLogger(PluginHostAdapter.class.getName());

    private final Optional<Path> directory;
    private final Map<Class<?>, PortGrant> grants = new HashMap<>();
    private List<PluginInfo> found = List.of();

    public PluginHostAdapter(Optional<Path> directory) {
        this.directory = directory;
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
        grants.put(type, new PortGrant(PluginPermission.valueOf(required.value().name()), port));
    }

    /**
     * Looks at the plugins folder once and loads the approved, compatible plugins.
     *
     * @param reservedIds ids a plugin may not use, per kind of contribution (for example the built-in parsers)
     */
    public synchronized PluginLoadResult load(Map<String, Set<String>> reservedIds) {
        if (directory.isEmpty() || !Files.isDirectory(directory.get())) {
            found = List.of();
            return PluginLoadResult.empty();
        }
        Map<String, String> approved = new ApprovalFile(directory.get()).read();
        PluginJarLoader loader = new PluginJarLoader(reservedIds, grants);
        List<Contribution> contributions = new ArrayList<>();
        List<PluginInfo> infos = new ArrayList<>();
        for (Path jar : jars(directory.get())) {
            try {
                String sha256 = FileHashes.sha256(jar);
                LoadedPlugin plugin = loader.load(jar, sha256, approved.containsKey(sha256));
                contributions.addAll(plugin.contributions());
                infos.add(plugin.info());
                log.log(System.Logger.Level.INFO, "Plugin {0}: {1}", plugin.info().fileName(), plugin.info().status());
            } catch (IOException e) {
                log.log(System.Logger.Level.WARNING, "Plugin {0} could not be read", jar.getFileName());
            }
        }
        found = List.copyOf(infos);
        return new PluginLoadResult(contributions, infos);
    }

    @Override
    public synchronized List<PluginInfo> plugins() {
        if (directory.isEmpty()) {
            return List.of();
        }
        Map<String, String> approved = new ApprovalFile(directory.get()).read();
        return found.stream().map(info -> info.withApproved(approved.containsKey(info.sha256()))).toList();
    }

    private static List<Path> jars(Path directory) {
        try (Stream<Path> files = Files.list(directory)) {
            return files.filter(Files::isRegularFile)
                    .filter(file -> file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(JAR_SUFFIX))
                    .sorted(Comparator.comparing(file -> file.getFileName().toString()))
                    .toList();
        } catch (IOException _) {
            return List.of();
        }
    }
}
