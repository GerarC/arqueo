package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;

/** Copies the income-tax table that comes with the application for the year into the year's file (not confirmed). */
public interface LoadSuggestedTaxBracketsServicePort {

    TaxParameters loadSuggestedTaxBrackets(int year);
}
