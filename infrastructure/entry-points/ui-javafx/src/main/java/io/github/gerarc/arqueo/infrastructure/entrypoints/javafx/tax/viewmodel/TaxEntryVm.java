package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel;

import java.util.UUID;

/** A manual tax entry as the entries table shows it. */
public record TaxEntryVm(UUID id, String blockText, String concept, String amountText, String reference) {
}
