package io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants;

/** The contract between the application and its plugins. */
public final class PluginApiConstants {

    private PluginApiConstants() {
    }

    /**
     * Version of the plugin contract. It goes up whenever a change could break a plugin built for the previous one.
     */
    public static final String API_VERSION = "2";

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

    /** Kind of a contribution that adds a statement parser. */
    public static final String KIND_PARSER = "parser";

    /** Kind of a contribution that adds an action with an optional keyboard shortcut. */
    public static final String KIND_ACTION = "action";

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

    /** Kind of a contribution that is told when an import of statements ends. */
    public static final String KIND_IMPORT_LISTENER = "importListener";
}
