package io.github.gerarc.arqueo.domain.certificate.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A certificate compared with the payroll deposits of its period. The certified net pay is gross income (box 52) less
 * mandatory health (53), mandatory pension (54), voluntary contributions (55 to 58) and withholding (60); the deposits
 * are the movements typed as payroll income, in Colombian pesos.
 *
 * @param fileSha256 hash of the certificate's file
 * @param from       first day of the certified period
 * @param to         last day of the certified period
 * @param certified  net pay the certificate implies
 * @param deposits   payroll deposits found in the period
 */
public record PayrollCrossCheck(String fileSha256, LocalDate from, LocalDate to, BigDecimal certified,
        BigDecimal deposits) {

    public PayrollCrossCheck {
        Objects.requireNonNull(fileSha256, "fileSha256");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(certified, "certified");
        Objects.requireNonNull(deposits, "deposits");
    }

    /** Whether any payroll deposit was found in the period. */
    public boolean hasDeposits() {
        return deposits.signum() != 0;
    }

    /** Certified minus deposits. */
    public BigDecimal difference() {
        return certified.subtract(deposits);
    }

    /** The absolute difference as a percentage of the certified figure; zero when nothing is certified. */
    public BigDecimal differencePercent() {
        if (certified.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return difference().abs().multiply(BigDecimal.valueOf(100)).divide(certified.abs(), 2, RoundingMode.HALF_UP);
    }
}
