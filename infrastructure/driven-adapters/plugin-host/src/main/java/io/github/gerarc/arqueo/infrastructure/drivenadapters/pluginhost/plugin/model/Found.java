package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import java.nio.file.Path;

/**
 * One JAR of the plugins folder and what loading it produced.
 *
 * @param jar    the file
 * @param plugin its state: listed only, running, or rejected with a reason
 */
public record Found(Path jar, LoadedPlugin plugin) {
}
