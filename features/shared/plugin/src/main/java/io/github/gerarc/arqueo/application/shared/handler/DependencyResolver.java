package io.github.gerarc.arqueo.application.shared.handler;

import io.github.gerarc.arqueo.application.shared.utils.models.Resolution;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DEPENDENCY_CYCLE;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DEPENDENCY_FAILED;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.MISSING_DEPENDENCY;

/**
 * Orders plugins so each starts after what it requires and after the optional plugins that are present. Plugins that
 * require something missing, something that cannot start or take part in a cycle are reported instead of ordered.
 */
public final class DependencyResolver {

    /** @param descriptors by id, in registration order (it decides ties) */
    public Resolution resolve(Map<String, PluginDescriptor> descriptors) {
        Map<String, PluginStatus> failures = new LinkedHashMap<>();
        boolean changed = true;
        while (changed) {
            changed = false;
            for (PluginDescriptor d : descriptors.values()) {
                if (failures.containsKey(d.id())) {
                    continue;
                }
                PluginStatus failure = requirementFailure(d, descriptors, failures);
                if (failure != null) {
                    failures.put(d.id(), failure);
                    changed = true;
                }
            }
            if (!changed) {
                List<String> order = new ArrayList<>();
                List<String> cyclic = sort(descriptors, failures.keySet(), order);
                for (String id : cyclic) {
                    failures.put(id, PluginStatus.failed(id, DEPENDENCY_CYCLE, String.join(", ", cyclic)));
                    changed = true;
                }
                if (!changed) {
                    return new Resolution(List.copyOf(order), failures);
                }
            }
        }
        throw new IllegalStateException("unreachable");
    }

    private PluginStatus requirementFailure(PluginDescriptor d, Map<String, PluginDescriptor> all,
                                            Map<String, PluginStatus> failures) {
        for (String required : d.requires()) {
            if (!all.containsKey(required)) {
                return PluginStatus.failed(d.id(), MISSING_DEPENDENCY, required);
            }
            if (failures.containsKey(required)) {
                return PluginStatus.failed(d.id(), DEPENDENCY_FAILED, required);
            }
        }
        return null;
    }

    /** Kahn's algorithm over the plugins that have not failed; returns the ids left over (in a cycle). */
    private List<String> sort(Map<String, PluginDescriptor> all, Set<String> failed, List<String> order) {
        Set<String> remaining = new LinkedHashSet<>(all.keySet());
        remaining.removeAll(failed);
        Set<String> done = new LinkedHashSet<>();
        boolean progress = true;
        while (progress && !remaining.isEmpty()) {
            progress = false;
            for (String id : new ArrayList<>(remaining)) {
                if (readyToStart(all.get(id), all, remaining)) {
                    order.add(id);
                    done.add(id);
                    remaining.remove(id);
                    progress = true;
                }
            }
        }
        return new ArrayList<>(remaining);
    }

    private boolean readyToStart(PluginDescriptor d, Map<String, PluginDescriptor> all, Set<String> remaining) {
        for (String dep : d.requires()) {
            if (remaining.contains(dep)) {
                return false;
            }
        }
        for (String dep : d.optional()) {
            if (all.containsKey(dep) && remaining.contains(dep)) {
                return false;
            }
        }
        return true;
    }
}
