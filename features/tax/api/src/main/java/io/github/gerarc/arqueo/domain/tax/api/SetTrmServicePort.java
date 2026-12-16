package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.SetTrmCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;

/** Sets or removes the TRM of 31 December of a currency and returns the year's parameters. */
public interface SetTrmServicePort {

    TaxParameters setTrm(SetTrmCommand command);
}
