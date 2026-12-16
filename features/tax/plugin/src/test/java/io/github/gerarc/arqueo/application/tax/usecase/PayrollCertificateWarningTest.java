package io.github.gerarc.arqueo.application.tax.usecase;

import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.tax.model.*;
import io.github.gerarc.arqueo.domain.tax.model.EquityReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** The tax report flags a certificate whose payroll deposits are missing or more than 5 % apart. */
class PayrollCertificateWarningTest {

    private static final BigDecimal Z = BigDecimal.ZERO;

    private static List<TaxWarning> warningsFor(String certified, String deposits) {
        PayrollCrossCheck check = new PayrollCrossCheck("b".repeat(64), LocalDate.of(2031, 1, 1),
                LocalDate.of(2031, 12, 31), new BigDecimal(certified), new BigDecimal(deposits));
        GetTaxReportUseCase useCase = new GetTaxReportUseCase(TaxParameters::blank,
                query -> {
                    throw new io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException(query.year(),
                            "x");
                },
                year -> new EquityReport(year, List.of(), List.of(), Z, Z, Z, List.of()),
                year -> new TaxIncomeReport(year, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, Z, List.of()),
                year -> {
                    throw new io.github.gerarc.arqueo.domain.tax.exception.MissingTaxParametersException(year, "y");
                },
                year -> List.of(), year -> List.of(check));
        TaxReport report = useCase.getTaxReport(new TaxReportQuery(2031, false));
        return report.warnings().stream().filter(w -> w.code().startsWith("tax.certificate.")).toList();
    }

    @Test
    void depositsMoreThanFivePercentApartRaiseTheDifferenceWarning() {
        List<TaxWarning> warnings = warningsFor("1000", "900");

        assertThat(warnings).hasSize(1);
        assertThat(warnings.get(0).code()).isEqualTo("tax.certificate.payrollDifference");
        assertThat(warnings.get(0).params()).containsEntry("percent", "10.00");
    }

    @Test
    void depositsWithinFivePercentRaiseNothing() {
        assertThat(warningsFor("1000", "950")).isEmpty();
    }

    @Test
    void noDepositsRaiseTheNoPayrollWarning() {
        List<TaxWarning> warnings = warningsFor("1000", "0");

        assertThat(warnings).extracting(TaxWarning::code).containsExactly("tax.certificate.noPayroll");
    }
}
