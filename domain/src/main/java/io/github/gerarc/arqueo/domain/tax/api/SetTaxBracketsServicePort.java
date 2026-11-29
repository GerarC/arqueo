package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.SetTaxBracketsCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;

/** Replaces the income-tax table of a year and returns the year's parameters. */
public interface SetTaxBracketsServicePort {

    TaxParameters setTaxBrackets(SetTaxBracketsCommand command);
}
