package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.InvalidOptionsException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The command-line options of the application. Pure: it only reads the arguments.
 *
 * <ul>
 *   <li>{@code --db <file>}: use this database file instead of the default one.
 *   <li>{@code --demo}: use a temporary database filled with invented data (the real one is never opened).
 *   <li>{@code --lang en|es}: UI language instead of the operating system one.
 *   <li>{@code --plugin-dev <folder>}: run on demo data with this plugin folder loaded and approved for this run only;
 *       "Look again" in Settings picks up a rebuild.
 *   <li>{@code --check-startup}: open the window, wait for the first layout and the first data load, then exit.
 * </ul>
 *
 * @param database     explicit database file, if any
 * @param demo         whether to use demo data
 * @param language     explicit UI language, if any
 * @param checkStartup whether to exit by itself once the window is up
 * @param pluginDev    the plugin folder under development, if any (implies demo data)
 */
public record LaunchOptions(Optional<Path> database, boolean demo, Optional<SupportedLanguage> language,
        boolean checkStartup,
        Optional<Path> pluginDev) {

    public static LaunchOptions parse(List<String> args) {
        Optional<Path> database = Optional.empty();
        boolean demo = false;
        Optional<SupportedLanguage> language = Optional.empty();
        boolean checkStartup = false;
        Optional<Path> pluginDev = Optional.empty();
        for (int i = 0; i < args.size(); i++) {
            String arg = args.get(i);
            switch (arg) {
                case "--demo" -> demo = true;
                case "--check-startup" -> checkStartup = true;
                case "--plugin-dev" -> {
                    pluginDev = Optional.of(path(valueOf(args, ++i, arg)));
                    demo = true;
                }
                case "--db" -> database = Optional.of(path(valueOf(args, ++i, arg)));
                case "--lang" -> language = Optional.of(language(valueOf(args, ++i, arg)));
                default -> throw new InvalidOptionsException("Unknown option: " + arg
                        + " (expected --db <file>, --demo, --lang en|es, --plugin-dev <folder>, --check-startup)");
            }
        }
        if (demo && database.isPresent()) {
            throw new InvalidOptionsException("--demo and --db cannot be used together");
        }
        return new LaunchOptions(database, demo, language, checkStartup, pluginDev);
    }

    private static String valueOf(List<String> args, int index, String option) {
        if (index >= args.size()) {
            throw new InvalidOptionsException("Option " + option + " needs a value");
        }
        return args.get(index);
    }

    private static Path path(String value) {
        try {
            return Path.of(value);
        } catch (InvalidPathException e) {
            throw new InvalidOptionsException("Not a valid path for --db: " + value);
        }
    }

    private static SupportedLanguage language(String value) {
        String code = value.toLowerCase(Locale.ROOT);
        for (SupportedLanguage candidate : SupportedLanguage.values()) {
            if (candidate.locale().getLanguage().equals(code)) {
                return candidate;
            }
        }
        throw new InvalidOptionsException("Unsupported language for --lang: " + value + " (expected en or es)");
    }
}
