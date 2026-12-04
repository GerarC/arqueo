package io.github.gerarc.arqueo.domain.tax.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** A calculation needs a parameter the year's file leaves empty: the user fills it by hand. */
public class MissingTaxParametersException extends DomainException {

    private static final long serialVersionUID = 1L;

    public MissingTaxParametersException(int year, String parameter) {
        super("tax.parameters.missing", Map.of("year", Integer.toString(year), "parameter", parameter));
    }
}
