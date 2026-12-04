package io.github.gerarc.arqueo.domain.certificate.api;

import io.github.gerarc.arqueo.domain.certificate.model.PayrollCrossCheck;

import java.util.List;

/** Compares each stored certificate of a year with the payroll deposits of its period. */
public interface GetPayrollCrossChecksServicePort {

    List<PayrollCrossCheck> getPayrollCrossChecks(int year);
}
