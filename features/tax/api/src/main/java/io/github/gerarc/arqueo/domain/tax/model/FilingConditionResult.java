package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * One condition with its calculation: the figure the data gives (in pesos; a lower bound when warnings say so),
 * the threshold in UVT and in pesos, and whether it is met. The VAT condition has no figures.
 */
public record FilingConditionResult(FilingConditionKind kind, Optional<BigDecimal> value,
        Optional<BigDecimal> thresholdUvt, Optional<BigDecimal> thresholdPesos, boolean met) {

    public FilingConditionResult {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(thresholdUvt, "thresholdUvt");
        Objects.requireNonNull(thresholdPesos, "thresholdPesos");
    }
}
