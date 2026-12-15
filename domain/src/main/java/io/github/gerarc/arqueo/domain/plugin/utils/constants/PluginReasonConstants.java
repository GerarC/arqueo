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

    /** It contributes a kind of extension this version of the application has no place for. */
    public static final String UNKNOWN_CONTRIBUTION = "plugin.unknownContribution";

    /** It contributes something that needs a permission it did not declare. */
    public static final String MISSING_PERMISSION = "plugin.missingPermission";

    /** A plugin it requires is not running. */
    public static final String MISSING_DEPENDENCY = "plugin.missingDependency";

    /** The plugin contributes nothing. */
    public static final String NO_CONTRIBUTIONS = "plugin.noContributions";

    /** The JAR could not be read or its entry class failed. */
    public static final String LOAD_ERROR = "plugin.loadError";
}
