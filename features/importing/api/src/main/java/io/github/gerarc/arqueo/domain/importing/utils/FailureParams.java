package io.github.gerarc.arqueo.domain.importing.utils;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.domain.importing.utils.constants.FailureParamsConstants.DRIVE_PATH;
import static io.github.gerarc.arqueo.domain.importing.utils.constants.FailureParamsConstants.FILE_KEYS;

/**
 * Removes from failure parameters anything that identifies a file on the user's disk, so it is never
 * stored or shown: parameters named like a file or path, and values that look like a path.
 */
public final class FailureParams {

    private FailureParams() {
    }

    /** An immutable copy of the parameters without file names or paths. */
    public static Map<String, String> sanitize(Map<String, String> params) {
        Objects.requireNonNull(params, "params");
        return params.entrySet().stream()
                .filter(entry -> isAllowed(entry.getKey(), entry.getValue()))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private static boolean isAllowed(String key, String value) {
        return key != null
                && value != null
                && !FILE_KEYS.contains(key.toLowerCase(Locale.ROOT))
                && !looksLikePath(value);
    }

    private static boolean looksLikePath(String value) {
        String text = value.strip();
        return DRIVE_PATH.matcher(text).matches()
                || text.contains("\\")
                || text.startsWith("/")
                || text.startsWith("~/")
                || text.startsWith("./")
                || text.startsWith("../")
                || text.toLowerCase(Locale.ROOT).endsWith(".pdf");
    }
}
