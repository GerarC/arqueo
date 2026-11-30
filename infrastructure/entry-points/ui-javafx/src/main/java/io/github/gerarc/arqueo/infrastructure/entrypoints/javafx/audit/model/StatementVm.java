package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

/** A statement with its reconciliation figures. */
public record StatementVm(String periodText, String accountLabel, String kindText, String parserText,
        String reconciliationText, Tone reconciliationTone, String shaPrefix, String openingText,
        String netText, String closingText, String differenceText, String chainText, Tone chainTone) {
}
