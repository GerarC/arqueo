package io.github.gerarc.arqueo.domain.tax.model;

/** How far a parameter value can be trusted. */
public enum ParameterStatus {
    /** Read in an official source. */
    CONFIRMED,
    /** Taken from a secondary source: the user checks it. */
    UNCONFIRMED,
    /** No value: the user fills it by hand when a calculation needs it. */
    EMPTY
}
