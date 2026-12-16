package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel;

import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;

/** A row of the income-tax table as the screen shows it. */
public record BracketVm(TaxBracket bracket, String fromText, String rateText) {
}
