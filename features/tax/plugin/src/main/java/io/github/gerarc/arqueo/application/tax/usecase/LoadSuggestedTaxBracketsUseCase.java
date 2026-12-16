package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.api.LoadSuggestedTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.exception.InvalidTaxTableException;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxBracketsCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.util.Objects;

/** Replaces the year's income-tax table with the one that comes with the application, when it has one. */
public final class LoadSuggestedTaxBracketsUseCase implements LoadSuggestedTaxBracketsServicePort {

    private final System.Logger log = System.getLogger(LoadSuggestedTaxBracketsUseCase.class.getName());

    private final TaxParametersPort parameters;
    private final SetTaxBracketsServicePort setBrackets;

    public LoadSuggestedTaxBracketsUseCase(TaxParametersPort parameters, SetTaxBracketsServicePort setBrackets) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
        this.setBrackets = Objects.requireNonNull(setBrackets, "setBrackets");
    }

    @Override
    public TaxParameters loadSuggestedTaxBrackets(int year) {
        log.log(System.Logger.Level.INFO, "Loading suggested tax brackets for year {0}", year);
        var suggested = parameters.bundledBrackets(year).orElseThrow(InvalidTaxTableException::noSuggestion);
        return setBrackets.setTaxBrackets(new SetTaxBracketsCommand(year, suggested));
    }
}
