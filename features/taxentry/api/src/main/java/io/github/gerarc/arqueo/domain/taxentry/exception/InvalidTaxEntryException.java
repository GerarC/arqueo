package io.github.gerarc.arqueo.domain.taxentry.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** A manual entry cannot be accepted. */
public class InvalidTaxEntryException extends DomainException {

    private static final long serialVersionUID = 1L;

    private InvalidTaxEntryException(String code, Map<String, String> params) {
        super(code, params);
    }

    public static InvalidTaxEntryException blankConcept() {
        return new InvalidTaxEntryException("tax.entry.blankConcept", Map.of());
    }

    public static InvalidTaxEntryException negativeAmount() {
        return new InvalidTaxEntryException("tax.entry.negativeAmount", Map.of());
    }

    public static InvalidTaxEntryException tooLong(int max) {
        return new InvalidTaxEntryException("tax.entry.tooLong", Map.of("max", Integer.toString(max)));
    }
}
