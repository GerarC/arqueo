package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.utils.constants;

/** Constants of the data archive. */
public final class DataArchiveConstants {

    private DataArchiveConstants() {
    }

    /** Next to the database: the backup waiting to replace it at the next start. */
    public static final String RESTORE_SUFFIX = ".restore";

    /** Next to the database: when the last backup was made. */
    public static final String LAST_BACKUP_SUFFIX = ".last-backup";

    public static final String BEFORE_RESTORE_PREFIX = "before-restore-";
}
