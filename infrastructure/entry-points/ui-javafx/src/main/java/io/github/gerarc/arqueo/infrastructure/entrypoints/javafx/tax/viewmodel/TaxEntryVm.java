package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel;

import io.github.gerarc.arqueo.domain.tax.model.TaxEntry;

/** A manual tax entry with the texts the entries table shows; the entry itself is kept to edit it. */
public record TaxEntryVm(TaxEntry entry, String blockText, String amountText) {
}
