package io.github.gerarc.arqueo.domain.export.utils.constants;

import io.github.gerarc.arqueo.domain.export.exception.ExportException;

import java.io.Serial;
import java.io.Serializable;

/** Constants of {@link ExportException}. */
public final class ExportExceptionConstants implements Serializable {

    private ExportExceptionConstants() {
    }

    @Serial
    private static final long serialVersionUID = 1L;

    /** Stable code of the failure: the file could not be written. */
    public static final String WRITE_FAILED = "export.writeFailed";
}
