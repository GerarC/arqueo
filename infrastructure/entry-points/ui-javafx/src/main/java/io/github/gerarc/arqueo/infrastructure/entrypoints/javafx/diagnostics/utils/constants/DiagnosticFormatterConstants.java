package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants;

import java.util.regex.Pattern;

/** Constants of {@link DiagnosticFormatter}. */
public final class DiagnosticFormatterConstants {

    private DiagnosticFormatterConstants() {
    }

    public static final Pattern LONG_DIGITS = Pattern.compile("\\d{7,}");

    /** yyyyMMdd dates (used by the funds statements) must stay visible. */
    public static final Pattern COMPACT_DATE =
            Pattern.compile("(?:19|20)\\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\\d|3[01])");

    public static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+");
}
