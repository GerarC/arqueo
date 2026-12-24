package io.github.gerarc.arqueo.application.tax.service;

import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.util.List;

/** Flags certificates whose payroll deposits are missing or differ by more than the tolerance. */
public interface PayrollWarningService {

    List<TaxWarning> warnings(int year);
}
