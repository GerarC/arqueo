package io.github.gerarc.arqueo.domain.audit.utils.constants;

import io.github.gerarc.arqueo.domain.audit.model.StatementCheck;

import java.math.BigDecimal;

/** Constants of {@link StatementCheck}. */
public final class StatementCheckConstants {

    private StatementCheckConstants() {
    }

    /** Differences up to this amount are rounding noise. */
    public static final BigDecimal TOLERANCE = new BigDecimal("0.01");
}
