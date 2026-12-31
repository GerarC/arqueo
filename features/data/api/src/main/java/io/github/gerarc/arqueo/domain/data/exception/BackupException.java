package io.github.gerarc.arqueo.domain.data.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import java.util.Map;

/** A backup that cannot be written or restored. Carries a code, never a path. */
public class BackupException extends DomainException {

    private static final long serialVersionUID = 1L;

    public BackupException(String code) {
        super(code, Map.of());
    }

    public BackupException(String code, Throwable cause) {
        super(code, Map.of(), cause);
    }
}
