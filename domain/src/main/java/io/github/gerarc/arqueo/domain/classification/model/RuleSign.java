package io.github.gerarc.arqueo.domain.classification.model;

import java.math.BigDecimal;

/** The direction of the money a rule applies to. */
public enum RuleSign {
    /** Positive amounts only. */
    IN,
    /** Negative amounts only. */
    OUT,
    /** Any amount. */
    ANY;

    /** Whether an amount is of this direction; a zero amount is neither in nor out. */
    public boolean accepts(BigDecimal amount) {
        return switch (this) {
            case IN -> amount.signum() > 0;
            case OUT -> amount.signum() < 0;
            case ANY -> true;
        };
    }
}
