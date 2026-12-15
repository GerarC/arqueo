package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Properties;

/**
 * The texts a plugin ships in {@code i18n/messages_<language>.properties} (UTF-8), read when first needed: the
 * language of the user, then {@code messages.properties}. A missing key gives the key itself, so a gap shows up
 * instead of failing.
 */
final class PluginMessagesFile {

    private final Path folder;
    private Properties language;
    private Properties fallback;
    private Locale loadedFor;

    PluginMessagesFile(Path folder) {
        this.folder = folder;
    }

    synchronized String text(String key, Object... arguments) {
        Locale locale = Locale.getDefault();
        if (!locale.equals(loadedFor)) {
            language = read("messages_" + locale.getLanguage() + ".properties");
            fallback = read("messages.properties");
            loadedFor = locale;
        }
        String pattern = language.getProperty(key, fallback.getProperty(key, key));
        return arguments.length == 0 ? pattern : new MessageFormat(pattern, locale).format(arguments);
    }

    private Properties read(String name) {
        Properties properties = new Properties();
        Path file = folder.resolve("i18n").resolve(name);
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException | IllegalArgumentException _) {
                // a broken file shows keys, like a missing one
            }
        }
        return properties;
    }
}
