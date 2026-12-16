package io.github.gerarc.arqueo.pluginapi.domain.settings.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_SETTINGS;

/**
 * A section of Settings for the plugin, described as data: Arqueo draws the fields and keeps what the user chooses in
 * the plugin's own settings ({@code PluginSettings}), where the plugin reads it. No UI code is needed.
 *
 * @param id     unique among settings sections
 * @param title  the heading of the section
 * @param fields the settings, in the order shown
 */
public record SettingsContribution(String id, String title, List<SettingField> fields) implements Contribution {

    public SettingsContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        fields = List.copyOf(fields);
    }

    @Override
    public String kind() {
        return KIND_SETTINGS;
    }
}
