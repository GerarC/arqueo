package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.SetTaxParameterCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;

/** Sets or empties one parameter of a year and returns the year's parameters. */
public interface SetTaxParameterServicePort {

    TaxParameters setTaxParameter(SetTaxParameterCommand command);
}
