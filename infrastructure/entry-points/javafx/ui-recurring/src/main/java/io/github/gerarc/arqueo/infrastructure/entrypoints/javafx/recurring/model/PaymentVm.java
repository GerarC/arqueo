package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model;

import java.util.Optional;
import java.util.UUID;

import java.math.BigDecimal;

/** One recurring movement. */
public record PaymentVm(String description, Optional<UUID> categoryId, String categoryText, int occurrences, String firstText, String lastText,
        BigDecimal average, String cadenceText) {
}
