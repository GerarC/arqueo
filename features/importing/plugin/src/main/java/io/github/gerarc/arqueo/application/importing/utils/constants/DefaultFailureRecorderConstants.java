package io.github.gerarc.arqueo.application.importing.utils.constants;

import java.util.Set;

/** Constants of {@code DefaultFailureRecorder}. */
public final class DefaultFailureRecorderConstants {

    private DefaultFailureRecorderConstants() {
    }

    /**
     * Failure parameters that may appear in a log line: positions and names of checks. The others are left out on
     * purpose: reconciliation failures carry the expected and actual amounts, and some carry text of the document.
     */
    public static final Set<String> LOGGABLE_PARAMS =
            Set.of("page", "line", "check", "field", "part", "exception", "max");

    /** How many stack frames of an unexpected error are logged (never its message, which may hold document text). */
    public static final int LOGGED_STACK_FRAMES = 5;
}
