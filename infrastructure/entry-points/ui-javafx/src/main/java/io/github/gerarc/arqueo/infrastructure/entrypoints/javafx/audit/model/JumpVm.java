package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.model;

/** A break in the printed balances. */
public record JumpVm(String dateText, String accountLabel, String description, String expectedText,
        String printedText, String differenceText) {
}
