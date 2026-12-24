package io.github.gerarc.arqueo.application.certificate.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.application.certificate.utils.PayrollCrossCheckCalculator;
import io.github.gerarc.arqueo.domain.certificate.api.GetPayrollCrossChecksServicePort;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.certificate.utils.constants.GetPayrollCrossChecksUseCaseConstants.COP;

/** Compares each stored certificate of the year with the payroll deposits (in COP) inside its certified period. */
public final class GetPayrollCrossChecksUseCase implements GetPayrollCrossChecksServicePort {

    private final IncomeCertificateQueryPort certificates;
    private final ListFlowRowsServicePort analytics;

    public GetPayrollCrossChecksUseCase(IncomeCertificateQueryPort certificates, ListFlowRowsServicePort analytics) {
        this.certificates = Objects.requireNonNull(certificates, "certificates");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
    }

    @Override
    public List<PayrollCrossCheck> getPayrollCrossChecks(int year) {
        List<PayrollCrossCheck> checks = new ArrayList<>();
        for (IncomeCertificate certificate : certificates.findByYear(year)) {
            checks.add(PayrollCrossCheckCalculator.calculate(certificate,
                    analytics.listFlowRows(COP, new DateRange(certificate.from(), certificate.to()))));
        }
        return checks;
    }
}
