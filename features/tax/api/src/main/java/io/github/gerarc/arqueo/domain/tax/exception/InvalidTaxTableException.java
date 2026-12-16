package io.github.gerarc.arqueo.domain.tax.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** The income-tax table or an exchange rate cannot be accepted. */
public class InvalidTaxTableException extends DomainException {

    private static final long serialVersionUID = 1L;

    private InvalidTaxTableException(String code) {
        super(code, Map.of());
    }

    public static InvalidTaxTableException invalidBracket() {
        return new InvalidTaxTableException("tax.table.invalidBracket");
    }

    public static InvalidTaxTableException duplicateBracket() {
        return new InvalidTaxTableException("tax.table.duplicateBracket");
    }

    public static InvalidTaxTableException noSuggestion() {
        return new InvalidTaxTableException("tax.table.noSuggestion");
    }

    public static InvalidTaxTableException invalidRate() {
        return new InvalidTaxTableException("tax.table.invalidRate");
    }
}
