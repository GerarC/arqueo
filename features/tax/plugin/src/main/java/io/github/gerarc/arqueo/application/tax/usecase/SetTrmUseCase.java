package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.api.SetTrmServicePort;
import io.github.gerarc.arqueo.domain.tax.exception.InvalidTaxTableException;
import io.github.gerarc.arqueo.domain.tax.model.SetTrmCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.tax.utils.constants.SetTrmUseCaseConstants.COP;

/** Sets the TRM of 31 December of a foreign currency (it must be positive) or removes it. Pesos need none. */
public final class SetTrmUseCase implements SetTrmServicePort {

    private final System.Logger log = System.getLogger(SetTrmUseCase.class.getName());

    private final TaxParametersPort parameters;

    public SetTrmUseCase(TaxParametersPort parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxParameters setTrm(SetTrmCommand command) {
        if (command.currency().equals(COP) || command.rate().filter(rate -> rate.signum() <= 0).isPresent()) {
            throw InvalidTaxTableException.invalidRate();
        }
        TaxParameters current = parameters.find(command.year())
                .orElseGet(() -> TaxParameters.blank(command.year()));
        Map<Currency, BigDecimal> trm = new HashMap<>(current.trm());
        command.rate().ifPresentOrElse(rate -> trm.put(command.currency(), rate), () -> trm.remove(command.currency()));
        TaxParameters updated = new TaxParameters(current.year(), current.values(), current.brackets(), trm);
        parameters.save(updated);
        log.log(System.Logger.Level.INFO, "TRM changed for year {0}", command.year());
        return updated;
    }
}
