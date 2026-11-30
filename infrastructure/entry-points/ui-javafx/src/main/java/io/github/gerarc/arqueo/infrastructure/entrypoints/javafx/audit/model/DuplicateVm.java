package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

/** Movements that may be one read twice. */
public record DuplicateVm(String dateText, String accountLabel, String description, String amountText,
        int count) {
}
