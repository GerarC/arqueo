package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.api.GetTaxParametersServicePort;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.util.Objects;

/** Reads the parameters of a year; a year with no file gets an empty template written for the user to fill in. */
public final class GetTaxParametersUseCase implements GetTaxParametersServicePort {

    private final System.Logger log = System.getLogger(GetTaxParametersUseCase.class.getName());

    private final TaxParametersPort parameters;

    public GetTaxParametersUseCase(TaxParametersPort parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxParameters getTaxParameters(int year) {
        return parameters.find(year).orElseGet(() -> {
            TaxParameters template = TaxParameters.blank(year);
            parameters.save(template);
            log.log(System.Logger.Level.INFO, "Blank tax parameters created for year {0}", year);
            return template;
        });
    }
}
