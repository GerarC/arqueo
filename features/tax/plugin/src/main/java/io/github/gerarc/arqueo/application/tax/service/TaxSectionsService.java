package io.github.gerarc.arqueo.application.tax.service;

import io.github.gerarc.arqueo.application.tax.model.TaxSections;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;

/** Calculates the sections; one that needs an empty parameter is left out with a warning naming it. */
public interface TaxSectionsService {

    TaxSections sections(TaxReportQuery query);
}
