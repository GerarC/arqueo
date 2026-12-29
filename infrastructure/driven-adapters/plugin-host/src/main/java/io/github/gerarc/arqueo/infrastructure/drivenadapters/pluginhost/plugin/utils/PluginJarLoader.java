package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.domain.plugin.model.PluginStatus;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import io.github.gerarc.arqueo.pluginapi.domain.action.model.ActionContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Platform;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.LoadedPlugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.PortGrant;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.RunningPlugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.ScopedPortGrant;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Stream;
import java.util.jar.Attributes;

import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.ID_CONFLICT;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.INCOMPATIBLE_API;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.LOAD_ERROR;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.MISSING_PERMISSION;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.NO_CONTRIBUTIONS;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.UNKNOWN_CONTRIBUTION;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.UNKNOWN_PERMISSION;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SUPPORTED_API_VERSIONS;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_API;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_ID;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_CLASS;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_NAME;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_PERMISSIONS;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_SCOPES;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SCOPE_DATA_PATTERN;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_VERSION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.CONTRIBUTION_SEPARATOR;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.ID_PATTERN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.JAR_SUFFIX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.MANIFEST_FIELDS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.MANIFEST_FILE;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_ISOLATION;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_OPTIONAL;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ATTRIBUTE_REQUIRES;
import static io.github.gerarc.arqueo.domain.plugin.utils.constants.PluginReasonConstants.MISSING_DEPENDENCY;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model.Dependencies;
import java.util.Arrays;
import java.util.stream.Collectors;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.ISOLATION_PROCESS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PERMISSION_SEPARATOR;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PRIVATE_COPY_PREFIX;

/**
 * Looks at one plugin JAR. Only the manifest is read until the user has approved the file; after that the JAR gets its
 * own class loader (parent: the application's), its entry class is created and registers. A plugin that cannot be
 * used is reported with a reason, it is stopped (see {@link #stop}) and none of its contributions is kept; nothing
 * here throws for a bad plugin.
 */
public final class PluginJarLoader {

    /** The ids already in use, per kind of contribution; grows with every plugin that is loaded. */
    private final Map<String, Set<String>> takenIds = new HashMap<>();
    private final Map<Class<?>, PortGrant> grants;
    private final Map<Class<?>, ScopedPortGrant> scopedGrants;
    private final Set<String> kinds;
    private final Function<String, PluginSettings> settings;
    private final PluginServices services;

    /**
     * @param takenIds the ids already in use, per kind of contribution
     * @param kinds    the kinds of contribution the application has a place for
     * @param settings the settings store of a plugin, by the name of its entry class
     */
    public PluginJarLoader(Map<String, Set<String>> takenIds, Map<Class<?>, PortGrant> grants,
            Map<Class<?>, ScopedPortGrant> scopedGrants, Set<String> kinds,
            Function<String, PluginSettings> settings, PluginServices services) {
        this.services = services;
        takenIds.forEach((kind, ids) -> this.takenIds.put(kind, new HashSet<>(ids)));
        this.grants = grants;
        this.scopedGrants = scopedGrants;
        this.kinds = Set.copyOf(kinds);
        this.settings = settings;
    }

    public LoadedPlugin load(Path jar, String sha256, boolean approved) {
        // "jar" is the plugin folder: plugin.json, the JAR and whatever else the plugin ships.
        String fileName = jar.getFileName().toString();
        Attributes manifest;
        try {
            manifest = manifestOf(jar);
        } catch (IOException | RuntimeException _) {
            return rejected(fileName, sha256, fileName, "", List.of(), List.of(), approved, PluginStatus.FAILED, LOAD_ERROR);
        }
        if (!fileName.equals(manifest.getValue(ATTRIBUTE_ID)) || !fileName.matches(ID_PATTERN)) {
            return rejected(fileName, sha256, fileName, "", List.of(), List.of(), approved, PluginStatus.FAILED,
                    LOAD_ERROR);
        }
        String name = Optional.ofNullable(manifest.getValue(ATTRIBUTE_NAME)).filter(text -> !text.isBlank())
                .orElse(fileName);
        String version = Optional.ofNullable(manifest.getValue(ATTRIBUTE_VERSION)).orElse("");
        if (!supported(manifest.getValue(ATTRIBUTE_API))) {
            return rejected(fileName, sha256, name, version, List.of(), List.of(), approved, PluginStatus.INCOMPATIBLE_API,
                    INCOMPATIBLE_API);
        }
        Optional<List<PluginPermission>> permissions = permissionsOf(manifest.getValue(ATTRIBUTE_PERMISSIONS));
        if (permissions.isEmpty()) {
            return rejected(fileName, sha256, name, version, List.of(), List.of(), approved, PluginStatus.INCOMPATIBLE_API,
                    UNKNOWN_PERMISSION);
        }
        Optional<List<String>> scopes = scopesOf(manifest.getValue(ATTRIBUTE_SCOPES));
        if (scopes.isEmpty()) {
            return rejected(fileName, sha256, name, version, List.of(), List.of(), approved,
                    PluginStatus.INCOMPATIBLE_API, UNKNOWN_PERMISSION);
        }
        String entry = manifest.getValue(ATTRIBUTE_CLASS);
        if (entry == null || entry.isBlank()) {
            return rejected(fileName, sha256, name, version, permissions.get(), scopes.get(), approved, PluginStatus.FAILED,
                    LOAD_ERROR);
        }
        if (!approved) {
            return new LoadedPlugin(new PluginInfo(fileName, sha256, name, version, PluginStatus.PENDING_APPROVAL,
                    false, shown(permissions.get(), scopes.get()), List.of(), Optional.empty()));
        }
        Dependencies dependencies = new Dependencies(idsOf(manifest.getValue(ATTRIBUTE_REQUIRES)),
                idsOf(manifest.getValue(ATTRIBUTE_OPTIONAL)));
        if (dependencies.required().stream().anyMatch(id -> !services.isRunning(id))) {
            return rejected(fileName, sha256, name, version, permissions.get(), scopes.get(), true, PluginStatus.FAILED,
                    MISSING_DEPENDENCY);
        }
        boolean isolated = ISOLATION_PROCESS.equals(manifest.getValue(ATTRIBUTE_ISOLATION));
        return instantiate(jar, fileName, sha256, name, version, entry.strip(), permissions.get(), scopes.get(),
                isolated, dependencies);
    }

    private LoadedPlugin instantiate(Path jar, String fileName, String sha256, String name, String version,
            String entry, List<PluginPermission> permissions, List<String> scopes, boolean isolated,
            Dependencies dependencies) {
        URLClassLoader loader = null;
        ArqueoPlugin plugin = null;
        PluginRuntimeContext context = null;
        Path copy = null;
        try {
            // The bytes that were hashed are the bytes that run: a private copy is verified, then loaded.
            copy = privateCopy(jar, sha256);
            // The parent shows the plugin only the contract and the platform, never the domain.
            if (isolated) {
                // The plugin's code never loads in this process: a child JVM runs it, and only data crosses.
                loader = new URLClassLoader(new URL[0]);
                plugin = new IsolatedPlugin(jarOf(copy), entry);
            } else {
                loader = new URLClassLoader(new URL[] {jarOf(copy).toUri().toURL()},
                        new ContractClassLoader(ArqueoPlugin.class.getClassLoader()));
                Class<?> type = Class.forName(entry, true, loader);
                plugin = (ArqueoPlugin) type.getDeclaredConstructor().newInstance();
            }
            context = new PluginRuntimeContext(new LinkedHashSet<>(permissions), fileName, new LinkedHashSet<>(scopes), grants,
                    scopedGrants, settings.apply(fileName), dependencies, services, copy);
            plugin.register(context);
            List<Contribution> contributions = context.close().stream()
                    .filter(contribution -> contribution.platforms().contains(Platform.DESKTOP))
                    .toList();
            // A malformed shortcut is a bug of the plugin: it fails as a whole (this throws and is caught below).
            contributions.stream().filter(ActionContribution.class::isInstance).map(ActionContribution.class::cast)
                    .forEach(action -> action.defaultShortcut().ifPresent(Shortcut::parse));
            if (contributions.isEmpty() && !context.offersServices()) {
                stop(new RunningPlugin(plugin, loader, context, copy));
                return rejected(fileName, sha256, name, version, permissions, scopes, true, PluginStatus.FAILED,
                        NO_CONTRIBUTIONS);
            }
            if (contributions.stream().anyMatch(contribution -> !kinds.contains(contribution.kind()))) {
                stop(new RunningPlugin(plugin, loader, context, copy));
                return rejected(fileName, sha256, name, version, permissions, scopes, true, PluginStatus.FAILED,
                        UNKNOWN_CONTRIBUTION);
            }
            if (contributions.stream().anyMatch(contribution -> !allowed(contribution, permissions))) {
                stop(new RunningPlugin(plugin, loader, context, copy));
                return rejected(fileName, sha256, name, version, permissions, scopes, true, PluginStatus.FAILED,
                        MISSING_PERMISSION);
            }
            if (conflicts(contributions)) {
                stop(new RunningPlugin(plugin, loader, context, copy));
                return rejected(fileName, sha256, name, version, permissions, scopes, true, PluginStatus.CONFLICT,
                        ID_CONFLICT);
            }
            context.publish();
            contributions.forEach(contribution ->
                    takenIds.computeIfAbsent(contribution.kind(), kind -> new HashSet<>()).add(contribution.id()));
            List<String> shown = contributions.stream()
                    .map(contribution -> contribution.kind() + CONTRIBUTION_SEPARATOR + contribution.id()).toList();
            return new LoadedPlugin(new PluginInfo(fileName, sha256, name, version, PluginStatus.LOADED, true,
                    shown(permissions, scopes), shown, Optional.empty()), contributions,
                    Optional.of(new RunningPlugin(plugin, loader, context, copy)));
        } catch (Exception | LinkageError _) {
            if (context != null) {
                context.revoke();
            }
            close(loader);
            delete(copy);
            return rejected(fileName, sha256, name, version, permissions, scopes, true, PluginStatus.FAILED, LOAD_ERROR);
        }
    }

    /**
     * Whether the plugin declared the permission the contribution needs: the one its type names, or for an event
     * subscription the one its event type names. A subscription to a type that is not an event of the contract (every
     * event of the contract names its permission) is never allowed.
     */
    private static boolean allowed(Contribution contribution, List<PluginPermission> declared) {
        if (contribution instanceof EventSubscription<?> subscription) {
            RequiresPermission required = subscription.type().getAnnotation(RequiresPermission.class);
            return required != null && contractType(subscription.type()) && declared.contains(required.value());
        }
        RequiresPermission required = contribution.getClass().getAnnotation(RequiresPermission.class);
        return required == null || declared.contains(required.value());
    }

    /** A missing version is not supported (an immutable set rejects a null lookup). */
    private static boolean supported(String version) {
        return version != null && SUPPORTED_API_VERSIONS.contains(version);
    }

    /** A type of the contract is loaded by the contract's class loader, never by the plugin's own. */
    private static boolean contractType(Class<?> type) {
        return type.getClassLoader() == ArqueoEvent.class.getClassLoader();
    }

    /** An id that is already taken, or one the plugin repeats, or a contribution without kind or id. */
    private boolean conflicts(List<Contribution> contributions) {
        Set<String> seen = new HashSet<>();
        for (Contribution contribution : contributions) {
            String kind = contribution.kind();
            String id = contribution.id();
            if (kind == null || kind.isBlank() || id == null || id.isBlank()
                    || !seen.add(kind + CONTRIBUTION_SEPARATOR + id)
                    || takenIds.getOrDefault(kind, Set.of()).contains(id)) {
                return true;
            }
        }
        return false;
    }

    /** The manifest of the plugin folder, as the attributes the rest of the loader reads. */
    private static Attributes manifestOf(Path folder) throws IOException {
        Object parsed = MiniJson.parse(Files.readString(folder.resolve(MANIFEST_FILE), StandardCharsets.UTF_8));
        if (!(parsed instanceof Map<?, ?> json)) {
            throw new IOException("plugin.json is not an object");
        }
        for (Object field : json.keySet()) {
            if (!MANIFEST_FIELDS.contains(String.valueOf(field))) {
                throw new IOException("plugin.json has an unknown field: " + field);
            }
        }
        Attributes attributes = new Attributes();
        put(attributes, ATTRIBUTE_ID, json.get("id"));
        put(attributes, ATTRIBUTE_NAME, json.get("name"));
        put(attributes, ATTRIBUTE_VERSION, json.get("version"));
        put(attributes, ATTRIBUTE_CLASS, json.get("class"));
        put(attributes, ATTRIBUTE_API, json.get("api"));
        put(attributes, ATTRIBUTE_PERMISSIONS, json.get("permissions"));
        put(attributes, ATTRIBUTE_SCOPES, json.get("scopes"));
        put(attributes, ATTRIBUTE_ISOLATION, json.get("isolation"));
        put(attributes, ATTRIBUTE_REQUIRES, json.get("requires"));
        put(attributes, ATTRIBUTE_OPTIONAL, json.get("optional"));
        return attributes;
    }

    private static void put(Attributes attributes, String name, Object value) {
        if (value instanceof List<?> list) {
            attributes.putValue(name, String.join(PERMISSION_SEPARATOR, list.stream().map(String::valueOf).toList()));
        } else if (value instanceof Double number) {
            attributes.putValue(name, number == Math.rint(number) ? String.valueOf(number.longValue()) : number.toString());
        } else if (value != null) {
            attributes.putValue(name, value.toString());
        }
    }

    /** The plugins a plugin folder names in {@code requires} and {@code optional}; none when the manifest is unreadable. */
    public static Dependencies dependenciesOf(Path folder) {
        try {
            Attributes manifest = manifestOf(folder);
            return new Dependencies(idsOf(manifest.getValue(ATTRIBUTE_REQUIRES)),
                    idsOf(manifest.getValue(ATTRIBUTE_OPTIONAL)));
        } catch (IOException | RuntimeException _) {
            return Dependencies.NONE;
        }
    }

    private static Set<String> idsOf(String text) {
        if (text == null || text.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(text.split(PERMISSION_SEPARATOR)).map(String::strip).filter(id -> id.matches(ID_PATTERN))
                .collect(Collectors.toSet());
    }

    /** The only JAR of the plugin folder. */
    private static Path jarOf(Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            List<Path> jars = files.filter(file -> file.getFileName().toString().endsWith(JAR_SUFFIX)).toList();
            if (jars.size() != 1) {
                throw new IOException("A plugin folder holds exactly one JAR");
            }
            return jars.get(0);
        }
    }

    /** The declared permissions; empty when one of them is not known to this version. */
    private static Optional<List<PluginPermission>> permissionsOf(String declared) {
        List<PluginPermission> permissions = new ArrayList<>();
        if (declared != null && !declared.isBlank()) {
            for (String text : declared.split(PERMISSION_SEPARATOR)) {
                if (text.isBlank()) {
                    continue;
                }
                Optional<PluginPermission> permission = parse(text);
                if (permission.isEmpty()) {
                    return Optional.empty();
                }
                permissions.add(permission.get());
            }
        }
        return Optional.of(permissions);
    }

    private static Optional<PluginPermission> parse(String text) {
        for (PluginPermission permission : PluginPermission.values()) {
            if (permission.name().equalsIgnoreCase(text.strip())) {
                return Optional.of(permission);
            }
        }
        return Optional.empty();
    }

    /** What the application shows as the permissions: the names of the permissions, then the data scopes. */
    private static List<String> shown(List<PluginPermission> permissions, List<String> scopes) {
        List<String> all = new ArrayList<>(names(permissions));
        all.addAll(scopes);
        return all;
    }

    /** The declared data scopes; empty when one of them is not of the shape this version knows. */
    private static Optional<List<String>> scopesOf(String declared) {
        List<String> scopes = new ArrayList<>();
        if (declared != null && !declared.isBlank()) {
            for (String text : declared.split(PERMISSION_SEPARATOR)) {
                if (text.isBlank()) {
                    continue;
                }
                if (!text.strip().matches(SCOPE_DATA_PATTERN)) {
                    return Optional.empty();
                }
                scopes.add(text.strip());
            }
        }
        return Optional.of(scopes);
    }

    /** The permissions as the application shows them: their names in the contract. */
    private static List<String> names(List<PluginPermission> permissions) {
        return permissions.stream().map(PluginPermission::name).toList();
    }

    private static LoadedPlugin rejected(String fileName, String sha256, String name, String version,
            List<PluginPermission> permissions, List<String> scopes, boolean approved, PluginStatus status,
            String reason) {
        return new LoadedPlugin(new PluginInfo(fileName, sha256, name, version, status, approved,
                shown(permissions, scopes),
                List.of(), Optional.of(reason)));
    }

    /**
     * Stops a running plugin: it is told to release what it holds (a failure there is its own problem and is ignored),
     * the ports it was given are withdrawn and its class loader is closed.
     */
    public static void stop(RunningPlugin running) {
        try {
            running.plugin().unregister();
        } catch (Exception | LinkageError _) {
            // the plugin is stopped anyway
        }
        running.context().revoke();
        close(running.loader());
        delete(running.copy());
    }

    /**
     * Copies the plugin folder to a private folder and checks the copy against the hash the user approved, so a file
     * swapped after it was hashed never runs.
     *
     * @return the private copy of the folder
     * @throws IOException when the copy cannot be made or its hash is not the approved one
     */
    // S5443: the JDK creates temporary files and folders readable by their owner only.
    @SuppressWarnings("java:S5443")
    private static Path privateCopy(Path folder, String sha256) throws IOException {
        Path copy = Files.createTempDirectory(PRIVATE_COPY_PREFIX);
        try {
            try (Stream<Path> files = Files.walk(folder)) {
                for (Path source : files.toList()) {
                    Path target = copy.resolve(folder.relativize(source).toString());
                    if (Files.isDirectory(source)) {
                        Files.createDirectories(target);
                    } else {
                        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            if (!FileHashes.sha256(copy).equals(sha256)) {
                throw new IOException("The plugin folder changed after it was approved");
            }
            copy.toFile().deleteOnExit();
            return copy;
        } catch (IOException | RuntimeException e) {
            delete(copy);
            throw e;
        }
    }

    private static void delete(Path folder) {
        if (folder != null) {
            try (Stream<Path> files = Files.walk(folder)) {
                files.sorted(Comparator.reverseOrder()).forEach(file -> file.toFile().delete());
            } catch (IOException | RuntimeException _) {
                // a JAR still open on some systems: it is removed when the application exits
            }
        }
    }

    private static void close(URLClassLoader loader) {
        if (loader != null) {
            try {
                loader.close();
            } catch (IOException _) {
                // nothing else to do: the loader is dropped
            }
        }
    }
}
