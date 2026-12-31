package io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants;

import java.util.Set;

/** The contract between the application and its plugins. */
public final class PluginApiConstants {

    private PluginApiConstants() {
    }

    /**
     * Version of the plugin contract. It goes up whenever a change could break a plugin built for the previous one.
     */
    public static final String API_VERSION = "4";

    /** The contract versions Arqueo loads: 4 only adds to 3, so plugins built for 3 keep working. */
    public static final Set<String> SUPPORTED_API_VERSIONS = Set.of("3", API_VERSION);

    /** Manifest attribute with the id of the plugin (also the name of its folder). */
    public static final String ATTRIBUTE_ID = "Arqueo-Plugin-Id";

    /** Manifest attribute with the version of the contract the plugin was built for. */
    public static final String ATTRIBUTE_API = "Arqueo-Plugin-Api";

    /** Manifest attribute with the name of the entry class (it implements {@code ArqueoPlugin}). */
    public static final String ATTRIBUTE_CLASS = "Arqueo-Plugin-Class";

    /** Manifest attribute with the display name of the plugin. */
    public static final String ATTRIBUTE_NAME = "Arqueo-Plugin-Name";

    /** Manifest attribute with the version of the plugin. */
    public static final String ATTRIBUTE_VERSION = "Arqueo-Plugin-Version";

    /** Manifest attribute with the permissions the plugin needs, separated by commas. */
    public static final String ATTRIBUTE_PERMISSIONS = "Arqueo-Plugin-Permissions";

    /** Manifest attribute with the data scopes the plugin needs, separated by commas (for example {@code data:movement:read}). */
    public static final String ATTRIBUTE_SCOPES = "Arqueo-Plugin-Scopes";

    /** Manifest field with the ids of plugins this one needs running; without them it fails to load. */
    public static final String ATTRIBUTE_REQUIRES = "Arqueo-Plugin-Requires";

    /** Manifest field with the ids of plugins this one may call when they run. */
    public static final String ATTRIBUTE_OPTIONAL = "Arqueo-Plugin-Optional";

    /** Manifest field naming where the plugin runs; {@code process} runs it in a child JVM of its own. */
    public static final String ATTRIBUTE_ISOLATION = "Arqueo-Plugin-Isolation";

    /** The value of {@link #ATTRIBUTE_ISOLATION} that asks for a process of its own. */
    public static final String ISOLATION_PROCESS = "process";

    /** What every data scope starts with. */
    public static final String SCOPE_DATA_PREFIX = "data:";

    /** The shape of a data scope: an entity, or a field of it, and what is allowed on it. */
    public static final String SCOPE_DATA_PATTERN = "(data:[A-Za-z]+(\\.[A-Za-z]+)?:(read|write))|store:own";

    /** Scope that lets a plugin keep data of its own. */
    public static final String SCOPE_STORE = "store:own";

    /** What the scope of the plugin store starts with. */
    public static final String SCOPE_STORE_PREFIX = "store:";

    /** Kind of a contribution that adds a statement parser. */
    public static final String KIND_PARSER = "parser";

    /** Kind of a contribution that adds an action with an optional keyboard shortcut. */
    public static final String KIND_ACTION = "action";

    /** Kind of a contribution that adds a widget described by a spec. */
    public static final String KIND_WIDGET = "widget";

    /** Kind of a contribution that adds a settings section described by a spec. */
    public static final String KIND_SETTINGS = "settings";

    /** Kind of a contribution that adds a short item to the status area of the window. */
    public static final String KIND_STATUS = "status";

    /** Kind of a contribution that adds a colour theme. */
    public static final String KIND_THEME = "theme";

    /** Kind of a contribution that adds a view to the desktop main area. */
    public static final String KIND_VIEW = "view";

    /** Longest key of a plugin setting. */
    public static final int SETTINGS_MAX_KEY_LENGTH = 100;

    /** Longest value of a plugin setting. */
    public static final int SETTINGS_MAX_VALUE_LENGTH = 10_000;

    /** Most settings one plugin keeps. */
    public static final int SETTINGS_MAX_ENTRIES = 200;

    /** What a settings key may contain. */
    public static final String SETTINGS_KEY_PATTERN = "[A-Za-z0-9._-]+";

    /** Kind of a contribution that subscribes to one type of event. */
    public static final String KIND_EVENT = "event";

    /** Kind of a contribution that adds a file format to the export menu. */
    public static final String KIND_EXPORTER = "exporter";

    /** Kind of a contribution that reads statements from a file that is not a PDF. */
    public static final String KIND_IMPORTER = "importer";
}
