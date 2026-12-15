package io.github.gerarc.arqueo.pluginapi.domain.settings.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_SETTINGS;

/**
 * A settings section with the way to read and write the store of the plugin that contributed it, so the values the user
 * chooses are written where only that plugin reads them. The host creates it; plugins contribute {@link SettingsContribution}.
 */
public record BoundSettings(String pluginId, SettingsContribution section, Function<String, Optional<String>> read,
        BiConsumer<String, String> write) implements Contribution {

    @Override
    public String kind() {
        return KIND_SETTINGS;
    }

    @Override
    public String id() {
        return section.id();
    }
}
