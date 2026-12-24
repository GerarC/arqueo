package io.github.gerarc.arqueo.application.audit.utils.constants;

import io.github.gerarc.arqueo.application.audit.utils.helpers.AuditCalculator;

import java.math.BigDecimal;

/** Constants of {@link AuditCalculator}. */
public final class AuditCalculatorConstants {

    private AuditCalculatorConstants() {
    }

    /** Printed balances that differ from the expected one by at most this amount are rounding noise. */
    public static final BigDecimal TOLERANCE = new BigDecimal("0.01");
}
