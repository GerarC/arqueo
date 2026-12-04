package io.github.gerarc.arqueo.domain.transfer.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;

import java.util.Map;
import java.util.UUID;

/** The internal-transfer match the request refers to does not exist or is already removed. */
public class TransferMatchNotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public TransferMatchNotFoundException(UUID matchId) {
        super("transfer.notFound", Map.of("matchId", matchId.toString()));
    }
}
