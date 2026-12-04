package io.github.gerarc.arqueo.application.certificate.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** The certificate against payroll cross-check, on invented figures. */
class PayrollCrossCheckCalculatorTest {

    private static final String HASH = "a".repeat(64);

    private static IncomeCertificate certificate() {
        return new IncomeCertificate(HASH, 2031, LocalDate.of(2031, 1, 1), LocalDate.of(2031, 12, 31),
                Map.of(52, new BigDecimal("1000"), 53, new BigDecimal("40"), 54, new BigDecimal("40"),
                        55, new BigDecimal("100"), 58, new BigDecimal("20"), 60, new BigDecimal("50")));
    }

    private static FlowRow row(TransactionType type, String amount) {
        return new FlowRow(UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2031, 3, 1),
                Money.of(amount, "COP"), type, false, "synthetic");
    }

    @Test
    void certifiedNetIsGrossLessHealthPensionVoluntaryAndWithholding() {
        assertThat(PayrollCrossCheckCalculator.certifiedNet(certificate())).isEqualByComparingTo("750");
    }

    @Test
    void onlyPayrollIncomeRowsCountAsDeposits() {
        PayrollCrossCheck check = PayrollCrossCheckCalculator.calculate(certificate(),
                List.of(row(TransactionType.PAYROLL_INCOME, "400"), row(TransactionType.PAYROLL_INCOME, "300"),
                        row(TransactionType.INTEREST, "999")));

        assertThat(check.deposits()).isEqualByComparingTo("700");
        assertThat(check.difference()).isEqualByComparingTo("50");
        assertThat(check.differencePercent()).isEqualByComparingTo("6.67");
    }

    @Test
    void noPayrollRowsMeansNoDeposits() {
        PayrollCrossCheck check = PayrollCrossCheckCalculator.calculate(certificate(), List.of());

        assertThat(check.hasDeposits()).isFalse();
    }
}
