package io.github.gerarc.arqueo.domain.importing.utils;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Removes from failure parameters anything that identifies a file on the user's disk, so it is never
 * stored or shown: parameters named like a file or path, and values that look like a path.
 */
public final class FailureParams {

    private static final Set<String> FILE_KEYS = Set.of("filename", "path", "file");
    private static final Pattern DRIVE_PATH = Pattern.compile("^[A-Za-z]:[\\\\/].*");

    private FailureParams() {
    }

    /** An immutable copy of the parameters without file names or paths. */
    public static Map<String, String> sanitize(Map<String, String> params) {
        Map<String, String> clean = new TreeMap<>();
        params.forEach((key, value) -> {
            if (key == null || value == null || FILE_KEYS.contains(key.toLowerCase(Locale.ROOT))
                    || looksLikePath(value)) {
                return;
            }
            clean.put(key, value);
        });
        return Map.copyOf(clean);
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
