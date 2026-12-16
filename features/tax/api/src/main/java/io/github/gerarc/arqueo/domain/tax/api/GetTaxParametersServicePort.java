package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;

/** Reads the parameters of a taxable year; a year with no file gets an empty template to fill in. */
public interface GetTaxParametersServicePort {

    TaxParameters getTaxParameters(int year);
}
