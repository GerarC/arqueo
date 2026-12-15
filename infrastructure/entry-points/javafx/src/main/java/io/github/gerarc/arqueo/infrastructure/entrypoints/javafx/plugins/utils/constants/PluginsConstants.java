package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants;

/** Constants of the plugins mapper and card. */
public final class PluginsConstants {

    private PluginsConstants() {
    }

    /** How many characters of the hash are shown. */
    public static final int SHORT_HASH_LENGTH = 12;

    /** Prefix of the texts of the permissions of the plugin contract (the rest is the name in lower camel case). */
    public static final String PERMISSION_KEY_PREFIX = "settings.plugins.permission.";

    public static final double GAP = 8;

    /** The range of the number of rows a plugin may change at once without asking. */
    public static final int BULK_MIN = 1;
    public static final int BULK_MAX = 1_000;
}
