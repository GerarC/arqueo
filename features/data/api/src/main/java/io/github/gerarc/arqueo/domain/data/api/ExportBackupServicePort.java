package io.github.gerarc.arqueo.domain.data.api;

import java.nio.file.Path;

/** Writes a copy of all the user's data to a file the user chose. */
public interface ExportBackupServicePort {

    void exportBackup(Path target);
}
