package io.github.gerarc.arqueo.application.shared.handler;

import io.github.gerarc.arqueo.application.shared.utils.models.Resolution;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;

import java.util.*;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DEPENDENCY_CYCLE;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.DEPENDENCY_FAILED;
import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.MISSING_DEPENDENCY;

/**
 * Orders plugins so each starts after what it requires. Plugins that require something missing, something that cannot
 * start or take part in a cycle are reported instead of ordered.
 */
public final class DependencyResolver {

    /** @param requirements what each plugin requires, by id, in registration order (it decides ties) */
    public Resolution resolve(Map<String, List<String>> requirements) {
        Map<String, PluginStatus> failures = new LinkedHashMap<>();
        while (true) {
            propagateRequirementFailures(requirements, failures);

            List<String> order = new ArrayList<>();
            Set<String> stuck = sort(requirements, failures.keySet(), order);
            if (stuck.isEmpty()) {
                return new Resolution(List.copyOf(order), Collections.unmodifiableMap(failures));
            }

            List<String> cyclic = stuck.stream()
                    .filter(id -> inCycle(id, requirements, stuck))
                    .toList();
            String cycleNames = String.join(", ", cyclic);
            for (String id : cyclic) {
                failures.put(id, PluginStatus.failed(id, DEPENDENCY_CYCLE, cycleNames));
            }
        }
    }

    private void propagateRequirementFailures(Map<String, List<String>> all, Map<String, PluginStatus> failures) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (String id : all.keySet()) {
                if (failures.containsKey(id)) {
                    continue;
                }
                PluginStatus failure = requirementFailure(id, all, failures);
                if (failure != null) {
                    failures.put(id, failure);
                    changed = true;
                }
            }
        }
    }

    private PluginStatus requirementFailure(String id, Map<String, List<String>> all,
                                            Map<String, PluginStatus> failures) {
        for (String required : all.get(id)) {
            if (!all.containsKey(required)) {
                return PluginStatus.failed(id, MISSING_DEPENDENCY, required);
            }
            if (failures.containsKey(required)) {
                return PluginStatus.failed(id, DEPENDENCY_FAILED, required);
            }
        }
        return null;
    }

    /** Kahn's algorithm over the plugins that have not failed; returns the ids that could not start. */
    private Set<String> sort(Map<String, List<String>> all, Set<String> failed, List<String> order) {
        Set<String> remaining = new LinkedHashSet<>(all.keySet());
        remaining.removeAll(failed);
        while (!remaining.isEmpty()) {
            String next = remaining.stream()
                    .filter(id -> all.get(id).stream().noneMatch(remaining::contains))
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

    private boolean inCycle(String start, Map<String, List<String>> all, Set<String> active) {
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

    private void pushActiveDependencies(List<String> requires, Set<String> active, Deque<String> stack) {
        requires.stream().filter(active::contains).forEach(stack::push);
    }
}
