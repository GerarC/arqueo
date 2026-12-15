package io.github.gerarc.arqueo.pluginapi.domain.plugin.api;

import java.util.Map;
import java.util.Optional;

/**
 * A small text store that belongs to one plugin, for its own preferences. Arqueo keeps it on the user's computer,
 * outside its database; a plugin never sees where. It survives restarts and new versions of the plugin (it is bound
 * to the entry class, not to the file), and no other plugin can read it. Once the plugin is stopped every call fails.
 *
 * <p>Keys are 1 to {@value io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants#SETTINGS_MAX_KEY_LENGTH}
 * characters of letters, digits, {@code .}, {@code _} and {@code -}; a value is at most
 * {@value io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants#SETTINGS_MAX_VALUE_LENGTH}
 * characters; a plugin keeps at most
 * {@value io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants#SETTINGS_MAX_ENTRIES}
 * entries. Breaking a limit throws {@link IllegalArgumentException}. Do not keep personal data here.
 */
public interface PluginSettings {

    Optional<String> get(String key);

    /** Stores the value, replacing the one the key had; it is written to disk before this returns. */
    void put(String key, String value);

    /** Removes the key; nothing when it is not there. */
    void remove(String key);

    /** Every entry, as a copy. */
    Map<String, String> all();
}
