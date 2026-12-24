package io.github.gerarc.arqueo.application.tax.utils.constants;

import java.math.BigDecimal;

/** Constants of {@code DefaultPayrollWarningService}. */
public final class DefaultPayrollWarningServiceConstants {

    private DefaultPayrollWarningServiceConstants() {
    }

    /** Largest difference, as a percentage of the certified net pay, between a certificate and the deposits. */
    public static final BigDecimal PAYROLL_TOLERANCE_PERCENT = BigDecimal.valueOf(5);

    public static final String PAYROLL_DIFFERENCE = "tax.certificate.payrollDifference";

    public static final String NO_PAYROLL = "tax.certificate.noPayroll";
}
