package io.github.gerarc.arqueo.domain.data.api;

import java.nio.file.Path;

/** Prepares a backup to replace the data the next time the application starts. */
public interface RestoreBackupServicePort {

    void restoreBackup(Path source);
}
