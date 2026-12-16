package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import java.math.BigDecimal;

/**
 * @param magnitude the number without sign, never negative
 * @param sign      the sign printed in front of the {@code $}
 */
public record Parsed(BigDecimal magnitude, Sign sign) {

    public boolean isZero() {
        return magnitude.signum() == 0;
    }

    /** The amount with its sign applied; an unsigned amount is positive. */
    public BigDecimal signed() {
        return sign == Sign.MINUS ? magnitude.negate() : magnitude;
    }
}
