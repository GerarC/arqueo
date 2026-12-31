package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.ExportBackupServicePort;
import io.github.gerarc.arqueo.domain.data.spi.DataArchivePort;
import java.nio.file.Path;
import java.util.Objects;

/** See {@link ExportBackupServicePort}. */
public final class ExportBackupUseCase implements ExportBackupServicePort {

    private final DataArchivePort archive;

    public ExportBackupUseCase(DataArchivePort archive) {
        this.archive = Objects.requireNonNull(archive, "archive");
    }

    @Override
    public void exportBackup(Path target) {
        archive.write(Objects.requireNonNull(target, "target"));
    }
}
