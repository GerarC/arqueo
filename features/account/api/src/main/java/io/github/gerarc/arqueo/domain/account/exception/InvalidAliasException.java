package io.github.gerarc.arqueo.domain.account.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** The alias cannot be accepted: it is too long or contains control characters. */
public class InvalidAliasException extends DomainException {

    private static final long serialVersionUID = 1L;

    private InvalidAliasException(String code, Map<String, String> params) {
        super(code, params);
    }

    /** The alias has more than {@code max} characters. */
    public static InvalidAliasException tooLong(int max) {
        return new InvalidAliasException("account.alias.tooLong", Map.of("max", Integer.toString(max)));
    }

    /** The alias contains control characters. */
    public static InvalidAliasException invalid() {
        return new InvalidAliasException("account.alias.invalid", Map.of());
    }
}
