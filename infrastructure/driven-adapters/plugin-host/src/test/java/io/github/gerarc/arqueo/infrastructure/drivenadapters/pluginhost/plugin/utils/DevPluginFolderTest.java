package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class DevPluginFolderTest {

    @TempDir
    Path work;

    @Test
    void theFolderIsCopiedAndApprovedAndACopyAfterAChangeIsApprovedToo() throws IOException {
        Path source = Files.createDirectories(work.resolve("my-plugin"));
        Files.writeString(source.resolve("plugin.json"), "{}");

        DevPluginFolder dev = new DevPluginFolder(source);
        String first = FileHashes.sha256(dev.pluginsDirectory().resolve("my-plugin"));

        assertThat(new ApprovalFile(dev.pluginsDirectory()).read()).containsKey(first);

        Files.writeString(source.resolve("plugin.json"), "{\"changed\":true}");
        dev.sync();
        String second = FileHashes.sha256(dev.pluginsDirectory().resolve("my-plugin"));

        assertThat(second).isNotEqualTo(first);
        assertThat(new ApprovalFile(dev.pluginsDirectory()).read()).containsKey(second);
        // The source folder is never modified.
        assertThat(Files.readString(source.resolve("plugin.json"))).isEqualTo("{\"changed\":true}");
    }
}
