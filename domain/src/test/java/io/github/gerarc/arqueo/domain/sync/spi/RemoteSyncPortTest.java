package io.github.gerarc.arqueo.domain.sync.spi;

import io.github.gerarc.arqueo.domain.sync.model.SyncStatus;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RemoteSyncPortTest {

    @Test
    void theDisabledPortReportsThatNothingLeavesTheDevice() {
        assertThat(RemoteSyncPort.disabled().status()).isEqualTo(SyncStatus.DISABLED);
    }

    @Test
    void theOnlyStatusForNowIsDisabled() {
        assertThat(SyncStatus.values()).containsExactly(SyncStatus.DISABLED);
    }
}
