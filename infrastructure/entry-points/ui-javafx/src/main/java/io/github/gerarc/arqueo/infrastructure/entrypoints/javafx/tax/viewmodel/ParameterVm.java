package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel;

import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import java.util.Optional;

/** A parameter of the year. Rows of the tax table and of the exchange rates have no key: they are edited in the file. */
public record ParameterVm(Optional<TaxParameterKey> key, String name, String valueText, String statusText) {
}
