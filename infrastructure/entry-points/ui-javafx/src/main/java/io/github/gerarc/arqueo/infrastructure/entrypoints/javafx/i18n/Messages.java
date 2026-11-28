package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Looks up user-visible texts in the {@code messages_<lang>.properties} bundles (UTF-8).
 *
 * <p>Every user-visible string must come from here: never write UI text directly in code.
 * Keys are stable, descriptive and dot-separated (e.g. {@code import.button.selectFolder}).
 * Arguments use {@link MessageFormat} placeholders ({@code {0}}); remember that a literal
 * apostrophe must be doubled in patterns that take arguments.
 */
public final class Messages {

    /** Base name of the bundles; both {@code _en} and {@code _es} variants must define the same keys. */
    public static final String BUNDLE_BASE_NAME = "io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.messages";

    private final SupportedLanguage language;
    private final ResourceBundle bundle;

    public Messages(SupportedLanguage language) {
        this.language = language;
        this.bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, language.locale());
    }

    public SupportedLanguage language() {
        return language;
    }

    public String get(String key, Object... args) {
        String pattern = bundle.getString(key);
        if (args.length == 0) {
            return pattern;
        }
        return new MessageFormat(pattern, language.locale()).format(args);
    }

    /** Like {@link #get} but returns empty instead of throwing when the key is not defined. */
    public Optional<String> find(String key, Object... args) {
        if (!bundle.containsKey(key)) {
            return Optional.empty();
        }
        return Optional.of(get(key, args));
    }
}
