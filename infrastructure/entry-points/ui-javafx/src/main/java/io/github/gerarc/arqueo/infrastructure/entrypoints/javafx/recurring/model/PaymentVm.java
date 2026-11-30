package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model;

import java.math.BigDecimal;

/** One recurring movement. */
public record PaymentVm(String description, int occurrences, String firstText, String lastText,
        BigDecimal average, String cadenceText) {
}
