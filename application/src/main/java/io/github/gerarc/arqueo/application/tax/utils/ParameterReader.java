package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.tax.model.ParameterStatus;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameterKey;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static io.github.gerarc.arqueo.application.tax.utils.constants.ParameterReaderConstants.HUNDRED;

/**
 * Reads the parameters a calculation really uses and remembers the ones that are not CONFIRMED, so the result can
 * warn about them. A key a calculation never asks for is never required.
 */
public final class ParameterReader {

    private final TaxParameters parameters;
    private final Set<TaxParameterKey> unconfirmed = new LinkedHashSet<>();

    public ParameterReader(TaxParameters parameters) {
        this.parameters = parameters;
    }

    public TaxParameters parameters() {
        return parameters;
    }

    public BigDecimal value(TaxParameterKey key) {
        BigDecimal value = parameters.require(key);
        if (parameters.get(key).status() != ParameterStatus.CONFIRMED) {
            unconfirmed.add(key);
        }
        return value;
    }

    /** A percent parameter as a fraction (25 gives 0.25). */
    public BigDecimal fraction(TaxParameterKey key) {
        return value(key).divide(HUNDRED, MathContext.DECIMAL64);
    }

    /** A parameter in UVT, in pesos. */
    public BigDecimal pesos(TaxParameterKey key) {
        return parameters.pesos(value(key));
    }

    public BigDecimal uvt() {
        return value(TaxParameterKey.UVT);
    }

    public List<TaxWarning> unconfirmedWarnings() {
        List<TaxWarning> warnings = new ArrayList<>();
        for (TaxParameterKey key : unconfirmed) {
            warnings.add(TaxWarning.of("tax.parameter.unconfirmed", "parameter", key.propertyName()));
        }
        return warnings;
    }
}
