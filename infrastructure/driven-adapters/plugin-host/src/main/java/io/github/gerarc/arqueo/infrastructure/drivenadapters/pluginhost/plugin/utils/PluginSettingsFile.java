package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginSettings;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.TreeMap;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SETTINGS_KEY_PATTERN;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SETTINGS_MAX_ENTRIES;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SETTINGS_MAX_KEY_LENGTH;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SETTINGS_MAX_VALUE_LENGTH;

/**
 * The settings of one plugin in a UTF-8 properties file. Every change is written to a temporary file that then
 * replaces the old one, so a crash never leaves half a file. A file that cannot be read counts as empty.
 */
public final class PluginSettingsFile implements PluginSettings {

    private final Path file;
    private Map<String, String> entries;

    public PluginSettingsFile(Path file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    @Override
    public synchronized Optional<String> get(String key) {
        return Optional.ofNullable(entries().get(checkedKey(key)));
    }

    @Override
    public synchronized void put(String key, String value) {
        checkedKey(key);
        Objects.requireNonNull(value, "value");
        if (value.length() > SETTINGS_MAX_VALUE_LENGTH) {
            throw new IllegalArgumentException("A setting value is longer than " + SETTINGS_MAX_VALUE_LENGTH);
        }
        Map<String, String> changed = new TreeMap<>(entries());
        changed.put(key, value);
        if (changed.size() > SETTINGS_MAX_ENTRIES) {
            throw new IllegalArgumentException("A plugin keeps at most " + SETTINGS_MAX_ENTRIES + " settings");
        }
        write(changed);
    }

    @Override
    public synchronized void remove(String key) {
        checkedKey(key);
        if (entries().containsKey(key)) {
            Map<String, String> changed = new TreeMap<>(entries());
            changed.remove(key);
            write(changed);
        }
    }

    @Override
    public synchronized Map<String, String> all() {
        return Map.copyOf(entries());
    }

    private static String checkedKey(String key) {
        Objects.requireNonNull(key, "key");
        if (key.length() > SETTINGS_MAX_KEY_LENGTH || !key.matches(SETTINGS_KEY_PATTERN)) {
            throw new IllegalArgumentException("Invalid setting key: use 1 to " + SETTINGS_MAX_KEY_LENGTH
                    + " letters, digits, '.', '_' or '-'");
        }
        return key;
    }

    private Map<String, String> entries() {
        if (entries == null) {
            entries = new TreeMap<>();
            if (Files.isRegularFile(file)) {
                Properties properties = new Properties();
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                    properties.stringPropertyNames().forEach(name -> entries.put(name, properties.getProperty(name)));
                } catch (IOException | IllegalArgumentException _) {
                    entries.clear();
                }
            }
        }
        return entries;
    }

    private void write(Map<String, String> changed) {
        Properties properties = new Properties();
        properties.putAll(changed);
        try {
            Files.createDirectories(file.getParent());
            Path temporary = Files.createTempFile(file.getParent(), file.getFileName().toString(), ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                properties.store(writer, null);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException _) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            entries = changed;
        } catch (IOException e) {
            throw new UncheckedIOException("The plugin settings could not be written", e);
        }
    }
}
