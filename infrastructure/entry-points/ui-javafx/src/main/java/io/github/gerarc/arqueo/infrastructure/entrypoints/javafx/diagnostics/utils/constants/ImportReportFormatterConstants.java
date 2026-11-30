package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants;

import java.util.regex.Pattern;

/** Constants of {@link ImportReportFormatter}. */
public final class ImportReportFormatterConstants {

    private ImportReportFormatterConstants() {
    }

    public static final int SHA_PREFIX_LENGTH = 12;

    public static final Pattern LONG_DIGIT_RUN = Pattern.compile("[0-9]{5,}");

    public static final String MASK = "*****";

    public static final String NONE = "-";
}
