package io.github.gerarc.arqueo.domain.export.utils.constants;

import io.github.gerarc.arqueo.domain.export.exception.ExportException;

/** Constants of {@link ExportException}. */
public final class ExportExceptionConstants {

    private ExportExceptionConstants() {
    }

    /** Stable code of the failure: the file could not be written. */
    public static final String WRITE_FAILED = "export.writeFailed";
}
