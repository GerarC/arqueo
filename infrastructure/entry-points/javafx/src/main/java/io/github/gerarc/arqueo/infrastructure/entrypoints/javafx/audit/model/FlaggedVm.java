package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

/** A movement the audit lists. */
public record FlaggedVm(String dateText, String accountLabel, String description, String typeText,
        String amountText) {
}
