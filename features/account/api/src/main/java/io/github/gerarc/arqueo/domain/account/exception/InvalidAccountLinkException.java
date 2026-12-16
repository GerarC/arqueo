package io.github.gerarc.arqueo.domain.account.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;

/** The link between an account and its previous account cannot be accepted. */
public class InvalidAccountLinkException extends DomainException {

    private static final long serialVersionUID = 1L;

    private InvalidAccountLinkException(String code) {
        super(code, Map.of());
    }

    /** An account cannot be its own previous account. */
    public static InvalidAccountLinkException self() {
        return new InvalidAccountLinkException("account.link.self");
    }

    /** Both accounts must be of the same kind. */
    public static InvalidAccountLinkException kindMismatch() {
        return new InvalidAccountLinkException("account.link.kindMismatch");
    }

    /** The link would make the chain of previous accounts loop. */
    public static InvalidAccountLinkException cycle() {
        return new InvalidAccountLinkException("account.link.cycle");
    }

    /** The previous account is already the previous account of another account. */
    public static InvalidAccountLinkException alreadyLinked() {
        return new InvalidAccountLinkException("account.link.alreadyLinked");
    }
}
