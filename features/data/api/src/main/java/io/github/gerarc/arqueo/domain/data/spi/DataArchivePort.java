package io.github.gerarc.arqueo.domain.data.spi;

import io.github.gerarc.arqueo.domain.data.exception.BackupException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

/** The user's data as one file they keep wherever they like. It is not encrypted and holds no source document. */
public interface DataArchivePort {

    /** @throws BackupException when the file cannot be written */
    void write(Path target);

    /**
     * Checks the file and keeps a copy of it to replace the data at the next start; the data in use is not touched.
     *
     * @throws BackupException when the file is not a backup of this application, or comes from a newer one
     */
    void stageRestore(Path source);

    Optional<Instant> lastWritten();
}
