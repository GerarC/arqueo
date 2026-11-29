package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.Depuration;

/** Builds the depuration of the general cédula of a year, with the limits of the year's parameters. */
public interface GetDepurationServicePort {

    Depuration getDepuration(int year);
}
