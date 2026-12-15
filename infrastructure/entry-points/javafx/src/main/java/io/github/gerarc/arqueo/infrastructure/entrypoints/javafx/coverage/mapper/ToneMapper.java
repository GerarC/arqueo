package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.coverage.mapper;

import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.uikit.theme.Tone;

/** Maps domain statuses to the generic tone the UI kit understands (the kit knows nothing of the domain). */
public final class ToneMapper {

    private ToneMapper() {
    }

    public static Tone tone(ReconciliationStatus status) {
        return switch (status) {
            case RECONCILED -> Tone.SUCCESS;
            case NOT_RECONCILED -> Tone.DANGER;
            case UNVERIFIABLE -> Tone.WARNING;
        };
    }

    public static Tone tone(DocumentStatus status) {
        return switch (status) {
            case IMPORTED -> Tone.SUCCESS;
            case FAILED -> Tone.DANGER;
            case UNSUPPORTED -> Tone.WARNING;
        };
    }
}
