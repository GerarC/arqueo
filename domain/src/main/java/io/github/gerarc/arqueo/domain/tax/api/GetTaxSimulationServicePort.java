package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxSimulation;

/** Simulates form 210 for an employee: depuration, tax by the income-tax table, discounts, withholdings, balance. */
public interface GetTaxSimulationServicePort {

    TaxSimulation getTaxSimulation(int year);
}
