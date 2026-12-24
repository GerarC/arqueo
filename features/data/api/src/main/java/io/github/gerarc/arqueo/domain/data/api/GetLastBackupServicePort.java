package io.github.gerarc.arqueo.domain.data.api;

import java.time.Instant;
import java.util.Optional;

/** When the user last made a backup. */
public interface GetLastBackupServicePort {

    Optional<Instant> lastBackup();
}
