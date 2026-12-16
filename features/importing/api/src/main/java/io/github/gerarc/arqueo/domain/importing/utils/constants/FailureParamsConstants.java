package io.github.gerarc.arqueo.domain.importing.utils.constants;

import io.github.gerarc.arqueo.domain.importing.utils.FailureParams;

import java.util.Set;
import java.util.regex.Pattern;

/** Constants of {@link FailureParams}. */
public final class FailureParamsConstants {

    private FailureParamsConstants() {
    }

    public static final Set<String> FILE_KEYS = Set.of("filename", "path", "file");

    public static final Pattern DRIVE_PATH = Pattern.compile("^[A-Za-z]:[\\\\/].*");
}
