package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.utils.constants;

import java.util.regex.Pattern;

/** Names and limits of the private databases of the plugins. */
public final class PluginSchemaConstants {

    private PluginSchemaConstants() {
    }

    /** Folder, next to the application database, holding one file per plugin. */
    public static final String SCHEMAS_FOLDER = "schemas";

    /** A plugin id is a safe file name: lower case letters, digits and dashes. */
    public static final Pattern PLUGIN_ID = Pattern.compile("[a-z][a-z0-9-]{1,40}");

    /** Name under which the application data is attached, read-only, when the plugin asked for it. */
    public static final String APPLICATION_SCHEMA = "app";
}
