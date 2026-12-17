package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Looks up user-visible texts in the {@code messages_<lang>.properties} bundles (UTF-8): the shared one and the ones each UI module registers
 * (see {@link MessageBundles}).
 *
 * <p>Every user-visible string must come from here: never write UI text directly in code.
 * Keys are stable, descriptive and dot-separated (e.g. {@code import.button.selectFolder}).
 * Arguments use {@link MessageFormat} placeholders ({@code {0}}); remember that a literal
 * apostrophe must be doubled in patterns that take arguments.
 */
public final class Messages {

    private final SupportedLanguage language;
    private final List<ResourceBundle> bundles;

    public Messages(SupportedLanguage language) {
        this.language = language;
        this.bundles = MessageBundles.load(language.locale());
    }

    public SupportedLanguage language() {
        return language;
    }

    public String get(String key, Object... args) {
        String pattern = pattern(key).orElseThrow(() -> new MissingResourceException(
                "Can't find message " + key, Messages.class.getName(), key));
        if (args.length == 0) {
            return pattern;
        }
        return new MessageFormat(pattern, language.locale()).format(args);
    }

    /** Like {@link #get} but returns empty instead of throwing when the key is not defined. */
    public Optional<String> find(String key, Object... args) {
        if (pattern(key).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(get(key, args));
    }

    private Optional<String> pattern(String key) {
        return bundles.stream().filter(bundle -> bundle.containsKey(key)).findFirst()
                .map(bundle -> bundle.getString(key));
    }
}
