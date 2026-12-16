package io.github.gerarc.arqueo.application.shared.kernel.plugin;

import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;

import java.util.List;
import java.util.Map;

/**
 * What the resolver found: the plugins that can start, in the order they must start, and why each of the others cannot.
 *
 * @param order    plugin ids, dependencies first
 * @param failures plugin id to a failed status
 */
public record Resolution(List<String> order, Map<String, PluginStatus> failures) {
}
