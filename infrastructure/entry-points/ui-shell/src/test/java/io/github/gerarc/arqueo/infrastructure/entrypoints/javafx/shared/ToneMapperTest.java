package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ToneMapper;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ToneMapperTest {

    @Test
    void everyReconciliationStatusHasAToneAndTheRightOne() {
        assertThat(ToneMapper.tone(ReconciliationStatus.RECONCILED)).isEqualTo(Tone.SUCCESS);
        assertThat(ToneMapper.tone(ReconciliationStatus.NOT_RECONCILED)).isEqualTo(Tone.DANGER);
        assertThat(ToneMapper.tone(ReconciliationStatus.UNVERIFIABLE)).isEqualTo(Tone.WARNING);
    }

    @Test
    void everyDocumentStatusHasAToneAndTheRightOne() {
        assertThat(ToneMapper.tone(DocumentStatus.IMPORTED)).isEqualTo(Tone.SUCCESS);
        assertThat(ToneMapper.tone(DocumentStatus.FAILED)).isEqualTo(Tone.DANGER);
        assertThat(ToneMapper.tone(DocumentStatus.UNSUPPORTED)).isEqualTo(Tone.WARNING);
    }

    @Test
    void everyStatusMapsToSomeTone() {
        for (ReconciliationStatus status : ReconciliationStatus.values()) {
            assertThat(ToneMapper.tone(status)).as("tone of %s", status).isNotNull();
        }
        for (DocumentStatus status : DocumentStatus.values()) {
            assertThat(ToneMapper.tone(status)).as("tone of %s", status).isNotNull();
        }
    }
}
