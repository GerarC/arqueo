package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Development mode: one plugin folder the developer is working on, copied into a throwaway plugins folder and approved
 * there, so it loads without a trip through Settings. {@link #sync} copies it again (and approves the new hash), which
 * is what makes <em>Look again</em> pick up a rebuild. The user's real plugins folder and approvals are never touched.
 */
public final class DevPluginFolder {

    private final Path source;
    private final Path plugins;

    /** @throws UncheckedIOException when the temporary folder cannot be created */
    // S5443: the JDK creates temporary files and folders readable by their owner only.
    @SuppressWarnings("java:S5443")
    public DevPluginFolder(Path source) {
        this.source = source.toAbsolutePath();
        try {
            this.plugins = Files.createTempDirectory("arqueo-plugin-dev").resolve("plugins");
            Files.createDirectories(plugins);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        sync();
    }

    /** The plugins folder the host reads. */
    public Path pluginsDirectory() {
        return plugins;
    }

    /** Copies the plugin folder again and approves what was copied. */
    public synchronized void sync() {
        Path target = plugins.resolve(source.getFileName().toString());
        try {
            delete(target);
            try (Stream<Path> files = Files.walk(source)) {
                for (Path file : files.toList()) {
                    Path to = target.resolve(source.relativize(file).toString());
                    if (Files.isDirectory(file)) {
                        Files.createDirectories(to);
                    } else {
                        Files.copy(file, to);
                    }
                }
            }
            new ApprovalFile(plugins).approve(FileHashes.sha256(target), target.getFileName().toString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static void delete(Path folder) throws IOException {
        if (!Files.exists(folder)) {
            return;
        }
        try (Stream<Path> files = Files.walk(folder)) {
            for (Path file : files.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(file);
            }
        }
    }
}
