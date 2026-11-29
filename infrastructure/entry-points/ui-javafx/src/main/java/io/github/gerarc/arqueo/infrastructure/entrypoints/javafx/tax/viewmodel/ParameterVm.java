package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel;

import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;

/** A numeric parameter of the year as the parameters table shows it. */
public record ParameterVm(TaxParameterKey key, String name, String valueText, String statusText) {
}
