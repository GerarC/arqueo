package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.api.SetTaxParameterServicePort;
import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxParameterCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameter;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/** Sets or empties one parameter of a year. A value must not be negative; no value means EMPTY. */
public final class SetTaxParameterUseCase implements SetTaxParameterServicePort {

    private final System.Logger log = System.getLogger(SetTaxParameterUseCase.class.getName());

    private final TaxParametersPort parameters;

    public SetTaxParameterUseCase(TaxParametersPort parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxParameters setTaxParameter(SetTaxParameterCommand command) {
        TaxParameters current = parameters.find(command.year()).orElseGet(() -> TaxParameters.blank(command.year()));
        TaxParameter parameter = toParameter(command);
        Map<TaxParameterKey, TaxParameter> values = new EnumMap<>(TaxParameterKey.class);
        values.putAll(current.values());
        values.put(command.key(), parameter);
        TaxParameters updated = new TaxParameters(current.year(), values, current.brackets(), current.trm());
        parameters.save(updated);
        log.log(System.Logger.Level.INFO, "Tax parameter {0} set for year {1} ({2})", command.key(), command.year(),
                command.status());
        return updated;
    }

    private static TaxParameter toParameter(SetTaxParameterCommand command) {
        if (command.status() == ParameterStatus.EMPTY || command.value().isEmpty()) {
            return TaxParameter.empty();
        }
        BigDecimal value = command.value().get();
        if (value.signum() < 0) {
            throw new IllegalArgumentException("a tax parameter is never negative");
        }
        return TaxParameter.of(value, command.status());
    }
}
