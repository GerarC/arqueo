package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.GetLastBackupServicePort;
import io.github.gerarc.arqueo.domain.data.spi.DataArchivePort;
import java.time.Instant;
import java.util.Optional;
import java.util.Objects;

/** See {@link GetLastBackupServicePort}. */
public final class GetLastBackupUseCase implements GetLastBackupServicePort {

    private final DataArchivePort archive;

    public GetLastBackupUseCase(DataArchivePort archive) {
        this.archive = Objects.requireNonNull(archive, "archive");
    }

    @Override
    public Optional<Instant> lastBackup() {
        return archive.lastWritten();
    }
}
