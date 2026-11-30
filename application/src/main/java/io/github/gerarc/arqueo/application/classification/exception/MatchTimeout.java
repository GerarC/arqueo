package io.github.gerarc.arqueo.application.classification.exception;

import java.io.Serial;

public final class MatchTimeout extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public MatchTimeout() {
        super("regular expression ran too long", null, false, false);
    }
}
