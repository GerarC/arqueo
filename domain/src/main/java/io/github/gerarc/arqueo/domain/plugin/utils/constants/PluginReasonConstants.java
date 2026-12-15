package io.github.gerarc.arqueo.domain.plugin.utils.constants;

/** Reason codes of a plugin that could not be used; the UI translates them. */
public final class PluginReasonConstants {

    private PluginReasonConstants() {
    }

    /** The JAR declares no contract version, or another one. */
    public static final String INCOMPATIBLE_API = "plugin.incompatibleApi";

    /** The JAR asks for a permission this version of the application does not know. */
    public static final String UNKNOWN_PERMISSION = "plugin.unknownPermission";

    /** An id the plugin contributes is already in use. */
    public static final String ID_CONFLICT = "plugin.idConflict";

    /** The plugin contributes nothing. */
    public static final String NO_CONTRIBUTIONS = "plugin.noContributions";

    /** The JAR could not be read or its entry class failed. */
    public static final String LOAD_ERROR = "plugin.loadError";
}
