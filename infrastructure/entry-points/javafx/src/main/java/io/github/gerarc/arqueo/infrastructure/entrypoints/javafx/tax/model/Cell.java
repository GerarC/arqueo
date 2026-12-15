package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.model;

import java.math.BigDecimal;
import java.util.Optional;

/** One line before formatting: an amount or a text, and a note. */
public record Cell(String label, Optional<BigDecimal> amount, String text, String note) {
}
