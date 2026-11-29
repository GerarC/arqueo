package io.github.gerarc.arqueo.domain.tax.model;

/** Request for the whole tax report of a taxable year; the VAT flag is the user's own statement. */
public record TaxReportQuery(int year, boolean vatResponsible) {
}
