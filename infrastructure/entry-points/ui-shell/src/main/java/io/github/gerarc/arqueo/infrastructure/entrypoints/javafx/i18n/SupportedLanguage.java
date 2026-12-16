package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n;

import java.util.Locale;

/** Languages the user interface is translated into. English is the fallback. */
public enum SupportedLanguage {
    ENGLISH(Locale.ENGLISH),
    SPANISH(Locale.of("es"));

    private final Locale locale;

    SupportedLanguage(Locale locale) {
        this.locale = locale;
    }

    public Locale locale() {
        return locale;
    }

    /** Picks the supported language matching the given locale, or English if there is none. */
    public static SupportedLanguage resolve(Locale requested) {
        for (SupportedLanguage language : values()) {
            if (language.locale.getLanguage().equals(requested.getLanguage())) {
                return language;
            }
        }
        return ENGLISH;
    }

    /** The operating system language when supported, English otherwise. */
    public static SupportedLanguage fromSystem() {
        return resolve(Locale.getDefault());
    }
}
