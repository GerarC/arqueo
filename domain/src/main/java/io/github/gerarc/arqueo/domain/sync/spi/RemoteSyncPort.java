package io.github.gerarc.arqueo.domain.sync.spi;

import io.github.gerarc.arqueo.domain.sync.model.SyncStatus;

/** Remote synchronisation (ADR 0005). Only the disabled implementation exists for now. */
public interface RemoteSyncPort {

    /** Current state of the synchronisation. */
    SyncStatus status();

    /** A port that never synchronises anything. */
    static RemoteSyncPort disabled() {
        return () -> SyncStatus.DISABLED;
    }
}
