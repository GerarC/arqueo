package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants;

/** Constants of the plugins folder adapter. */
public final class PluginHostConstants {

    private PluginHostConstants() {
    }

    /** Suffix of the files that are looked at in the plugins folder. */
    public static final String JAR_SUFFIX = ".jar";

    /** File, inside the plugins folder, that lists the approved plugin hashes. */
    public static final String APPROVAL_FILE_NAME = "approved-plugins.txt";

    /** Separates the hash from the file name on a line of the approval file. */
    public static final char APPROVAL_SEPARATOR = '\t';

    /** Length of a SHA-256 in hex. */
    public static final int SHA256_HEX_LENGTH = 64;

    /** Separates the permissions in the manifest. */
    public static final String PERMISSION_SEPARATOR = ",";

    /** Joins the kind and the id of a contribution in the list shown to the user. */
    public static final String CONTRIBUTION_SEPARATOR = ":";
}
