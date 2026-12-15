package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PluginSettingsFileTest {

    @TempDir
    Path folder;

    @Test
    void aSettingIsKeptBetweenRunsAndCanBeRemoved() {
        Path file = folder.resolve("settings").resolve("synthetic.Entry.properties");
        new PluginSettingsFile(file).put("theme.accent", "Ñandú #ff0000");

        PluginSettingsFile again = new PluginSettingsFile(file);
        assertThat(again.get("theme.accent")).contains("Ñandú #ff0000");

        again.remove("theme.accent");
        assertThat(new PluginSettingsFile(file).all()).isEmpty();
    }

    @Test
    void aKeyOutsideTheAllowedCharactersOrAValueTooLongIsRefused() {
        PluginSettingsFile settings = new PluginSettingsFile(folder.resolve("synthetic.Entry.properties"));

        assertThatThrownBy(() -> settings.put("../escape", "x")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> settings.put("long", "x".repeat(10_001)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(settings.all()).isEmpty();
    }
}
