package io.github.gerarc.arqueo.application.tax.service.impl;

import io.github.gerarc.arqueo.application.tax.service.PayrollWarningService;
import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.tax.utils.constants.DefaultPayrollWarningServiceConstants.NO_PAYROLL;
import static io.github.gerarc.arqueo.application.tax.utils.constants.DefaultPayrollWarningServiceConstants.PAYROLL_DIFFERENCE;
import static io.github.gerarc.arqueo.application.tax.utils.constants.DefaultPayrollWarningServiceConstants.PAYROLL_TOLERANCE_PERCENT;

public final class DefaultPayrollWarningService implements PayrollWarningService {

    private final GetPayrollCrossChecksServicePort payrollChecks;

    public DefaultPayrollWarningService(GetPayrollCrossChecksServicePort payrollChecks) {
        this.payrollChecks = Objects.requireNonNull(payrollChecks, "payrollChecks");
    }

    @Override
    public List<TaxWarning> warnings(int year) {
        List<TaxWarning> warnings = new ArrayList<>();
        for (PayrollCrossCheck check : payrollChecks.getPayrollCrossChecks(year)) {
            String certified = check.certified().toPlainString();
            if (!check.hasDeposits()) {
                warnings.add(TaxWarning.of(NO_PAYROLL, "certified", certified));
            } else if (check.differencePercent().compareTo(PAYROLL_TOLERANCE_PERCENT) > 0) {
                warnings.add(TaxWarning.of(PAYROLL_DIFFERENCE, "certified", certified, "deposits",
                        check.deposits().toPlainString(), "percent", check.differencePercent().toPlainString()));
            }
        }
        return warnings;
    }
}
