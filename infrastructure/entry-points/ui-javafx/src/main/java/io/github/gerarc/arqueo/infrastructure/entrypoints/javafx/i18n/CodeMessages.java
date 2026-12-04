package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import java.util.Locale;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.utils.constants.CodeMessagesConstants.UNKNOWN_KEY;

/**
 * Turns the codes the domain and the use cases report (with their parameters) into texts.
 *
 * <p>A code is looked up as {@code code.<segments>} where each segment is written in lower camel case:
 * {@code import.notReconciled} becomes {@code code.import.notReconciled}, {@code OVERLAP_MISMATCH} becomes
 * {@code code.overlapMismatch} and {@code pdf.extraction.WRONG_PASSWORD} becomes
 * {@code code.pdf.extraction.wrongPassword}. A code without text falls back to {@code code.unknown}.
 */
public final class CodeMessages {

    private final Messages messages;

    public CodeMessages(Messages messages) {
        this.messages = messages;
    }

    /** The message key a code is translated under. */
    public static String keyOf(String code) {
        StringBuilder key = new StringBuilder("code");
        for (String segment : code.split("\\.")) {
            key.append('.').append(lowerCamel(segment));
        }
        return key.toString();
    }

    public String describe(String code, Map<String, String> params) {
        // The page, the line and the maximum length (when the code reports them) are the only arguments texts may use.
        return messages.find(keyOf(code), params.getOrDefault("page", ""), params.getOrDefault("line", ""),
                params.getOrDefault("max", ""))
                .orElseGet(() -> messages.get(UNKNOWN_KEY, code));
    }

    private static String lowerCamel(String segment) {
        if (segment.chars().anyMatch(Character::isLowerCase)) {
            return segment;
        }
        StringBuilder result = new StringBuilder();
        boolean upperNext = false;
        for (char c : segment.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c == '_') {
                upperNext = true;
            } else {
                result.append(upperNext && !result.isEmpty() ? Character.toUpperCase(c) : c);
                upperNext = false;
            }
        }
        return result.toString();
    }
}
