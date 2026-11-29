package io.github.gerarc.arqueo.domain.tax.model;

/** Request to evaluate the filing conditions of a taxable year; the VAT flag is the user's own statement. */
public record FilingObligationQuery(int year, boolean vatResponsible) {
}
