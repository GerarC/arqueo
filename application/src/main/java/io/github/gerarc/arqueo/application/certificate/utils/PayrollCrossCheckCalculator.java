package io.github.gerarc.arqueo.application.certificate.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.List;

import static io.github.gerarc.arqueo.application.certificate.utils.constants.PayrollCrossCheckCalculatorConstants.DEDUCTION_BOXES;

/** Pure maths of the certificate against payroll cross-check. */
public final class PayrollCrossCheckCalculator {

    private PayrollCrossCheckCalculator() {
    }

    /** Net pay the certificate implies: box 52 less boxes 53, 54, 55 to 58 and 60 (empty boxes count as zero). */
    public static BigDecimal certifiedNet(IncomeCertificate certificate) {
        BigDecimal net = certificate.boxOrZero(52);
        for (int box : DEDUCTION_BOXES) {
            net = net.subtract(certificate.boxOrZero(box));
        }
        return net;
    }

    /** Compares the certificate with the rows given (the caller already limited them to the period and to COP). */
    public static PayrollCrossCheck calculate(IncomeCertificate certificate, List<FlowRow> flows) {
        BigDecimal deposits = BigDecimal.ZERO;
        for (FlowRow row : flows) {
            if (row.type() == TransactionType.PAYROLL_INCOME) {
                deposits = deposits.add(row.amount().amount());
            }
        }
        return new PayrollCrossCheck(certificate.fileSha256(), certificate.from(), certificate.to(),
                certifiedNet(certificate), deposits);
    }
}
