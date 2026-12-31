package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.RestoreBackupServicePort;
import io.github.gerarc.arqueo.domain.data.spi.DataArchivePort;
import java.nio.file.Path;
import java.util.Objects;

/** See {@link RestoreBackupServicePort}. */
public final class RestoreBackupUseCase implements RestoreBackupServicePort {

    private final DataArchivePort archive;

    public RestoreBackupUseCase(DataArchivePort archive) {
        this.archive = Objects.requireNonNull(archive, "archive");
    }

    @Override
    public void restoreBackup(Path source) {
        archive.stageRestore(Objects.requireNonNull(source, "source"));
    }
}
