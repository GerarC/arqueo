package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.tax.api.SetTaxBracketsServicePort;
import io.github.gerarc.arqueo.domain.tax.exception.InvalidTaxTableException;
import io.github.gerarc.arqueo.domain.tax.model.SetTaxBracketsCommand;
import io.github.gerarc.arqueo.domain.tax.model.TaxBracket;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.spi.TaxParametersPort;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.tax.utils.constants.SetTaxBracketsUseCaseConstants.HUNDRED;

/**
 * Replaces the income-tax table of a year. The rows are put in order of their starting UVT; a start below zero, a
 * rate outside 0 to 100 or two rows with the same start are rejected. An empty table is accepted (it clears it).
 */
public final class SetTaxBracketsUseCase implements SetTaxBracketsServicePort {

    private final System.Logger log = System.getLogger(SetTaxBracketsUseCase.class.getName());

    private final TaxParametersPort parameters;

    public SetTaxBracketsUseCase(TaxParametersPort parameters) {
        this.parameters = Objects.requireNonNull(parameters, "parameters");
    }

    @Override
    public TaxParameters setTaxBrackets(SetTaxBracketsCommand command) {
        List<TaxBracket> sorted = command.brackets().stream().sorted(Comparator.comparing(TaxBracket::fromUvt))
                .toList();
        for (int i = 0; i < sorted.size(); i++) {
            TaxBracket row = sorted.get(i);
            if (row.fromUvt().signum() < 0) {
                throw InvalidTaxTableException.invalidBracket();
            }
            if (row.marginalPercent().signum() < 0 || row.marginalPercent().compareTo(HUNDRED) > 0) {
                throw InvalidTaxTableException.invalidRate();
            }
            if (i > 0 && row.fromUvt().compareTo(sorted.get(i - 1).fromUvt()) == 0) {
                throw InvalidTaxTableException.duplicateBracket();
            }
        }
        TaxParameters current = parameters.find(command.year())
                .orElseGet(() -> TaxParameters.blank(command.year()));
        TaxParameters updated = new TaxParameters(current.year(), current.values(), sorted, current.trm());
        parameters.save(updated);
        log.log(System.Logger.Level.INFO, "Tax brackets set for year {0}: {1} rows", command.year(), sorted.size());
        return updated;
    }
}
