package io.github.gerarc.arqueo.application.shared.handler;

import io.github.gerarc.arqueo.application.shared.utils.models.Resolution;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;

import java.util.*;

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
        while (true) {
            propagateRequirementFailures(descriptors, failures);

            List<String> order = new ArrayList<>();
            Set<String> stuck = sort(descriptors, failures.keySet(), order);
            if (stuck.isEmpty()) {
                return new Resolution(List.copyOf(order), Collections.unmodifiableMap(failures));
            }

            List<String> cyclic = stuck.stream()
                    .filter(id -> inCycle(id, descriptors, stuck))
                    .toList();
            String cycleNames = String.join(", ", cyclic);
            for (String id : cyclic) {
                failures.put(id, PluginStatus.failed(id, DEPENDENCY_CYCLE, cycleNames));
            }
        }
    }

    private void propagateRequirementFailures(Map<String, PluginDescriptor> all, Map<String, PluginStatus> failures) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (PluginDescriptor d : all.values()) {
                if (failures.containsKey(d.id())) {
                    continue;
                }
                PluginStatus failure = requirementFailure(d, all, failures);
                if (failure != null) {
                    failures.put(d.id(), failure);
                    changed = true;
                }
            }
        }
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

    /** Kahn's algorithm over the plugins that have not failed; returns the ids that could not start. */
    private Set<String> sort(Map<String, PluginDescriptor> all, Set<String> failed, List<String> order) {
        Set<String> remaining = new LinkedHashSet<>(all.keySet());
        remaining.removeAll(failed);
        while (!remaining.isEmpty()) {
            String next = remaining.stream()
                    .filter(id -> readyToStart(all.get(id), remaining))
                    .findFirst()
                    .orElse(null);
            if (next == null) {
                break;
            }
            order.add(next);
            remaining.remove(next);
        }
        return remaining;
    }

    private boolean readyToStart(PluginDescriptor d, Set<String> remaining) {
        return d.requires().stream().noneMatch(remaining::contains)
                && d.optional().stream().noneMatch(remaining::contains);
    }

    private boolean inCycle(String start, Map<String, PluginDescriptor> all, Set<String> active) {
        Set<String> visited = new HashSet<>();
        Deque<String> stack = new ArrayDeque<>();
        pushActiveDependencies(all.get(start), active, stack);
        while (!stack.isEmpty()) {
            String current = stack.pop();
            if (current.equals(start)) {
                return true;
            }
            if (visited.add(current)) {
                pushActiveDependencies(all.get(current), active, stack);
            }
        }
        return false;
    }

    private void pushActiveDependencies(PluginDescriptor d, Set<String> active, Deque<String> stack) {
        for (String dep : d.requires()) {
            if (active.contains(dep)) {
                stack.push(dep);
            }
        }
        for (String dep : d.optional()) {
            if (active.contains(dep)) {
                stack.push(dep);
            }
        }
    }
}
