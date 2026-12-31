package io.github.gerarc.arqueo.pluginapi.domain.settings.model;

import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * One setting of a plugin as the user sees it in Settings.
 *
 * @param key          the key it is stored under in the plugin's own settings (letters, digits, {@code .}, {@code _}, {@code -})
 * @param label        what the user reads
 * @param type         the kind of value
 * @param defaultValue what the plugin reads while the user has not chosen
 * @param choices      the allowed values for {@link SettingType#CHOICE}; empty for the others
 */
public record SettingField(String key, String label, SettingType type, String defaultValue, List<String> choices) {

    private static final Pattern KEY_FORMAT = Pattern.compile("[A-Za-z0-9._-]{1,100}");

    public SettingField {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(defaultValue, "defaultValue");
        choices = List.copyOf(choices);
        if (!KEY_FORMAT.matcher(key).matches()) {
            throw new IllegalArgumentException("not a valid setting key: " + key);
        }
        if (type == SettingType.CHOICE && (choices.isEmpty() || !choices.contains(defaultValue))) {
            throw new IllegalArgumentException("a choice setting lists its choices and its default is one of them");
        }
    }
}
