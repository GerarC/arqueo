package io.github.gerarc.arqueo.application.certificate.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static io.github.gerarc.arqueo.application.certificate.utils.constants.PayrollCrossCheckCalculatorConstants.DEDUCTION_BOXES;
import static io.github.gerarc.arqueo.application.certificate.utils.constants.PayrollCrossCheckCalculatorConstants.GROSS_INCOME_BOX;

/** Pure maths of the certificate against payroll cross-check. */
public final class PayrollCrossCheckCalculator {

    private PayrollCrossCheckCalculator() {
    }

    /** Net pay the certificate implies: box 52 less boxes 53, 54, 55 to 58 and 60 (empty boxes count as zero). */
    public static BigDecimal certifiedNet(IncomeCertificate certificate) {
        BigDecimal gross = certificate.boxOrZero(GROSS_INCOME_BOX);
        BigDecimal deductions = Arrays.stream(DEDUCTION_BOXES)
                .mapToObj(certificate::boxOrZero)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return gross.subtract(deductions);
    }

    /** Compares the certificate with the rows given (the caller already limited them to the period and to COP). */
    public static PayrollCrossCheck calculate(IncomeCertificate certificate, List<FlowRow> flows) {
        BigDecimal deposits = flows.stream()
                .filter(row -> row.type() == TransactionType.PAYROLL_INCOME)
                .map(row -> row.amount().amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PayrollCrossCheck(certificate.fileSha256(), certificate.from(), certificate.to(),
                certifiedNet(certificate), deposits);
    }
}
