package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.Set;

/** Finds which port of the contract an object serves: the one interface it implements that names its permission. */
public final class ContractPorts {

    private ContractPorts() {
    }

    /**
     * @throws IllegalArgumentException when the object serves no port of the contract, or more than one
     */
    public static Class<?> portOf(Object port) {
        Set<Class<?>> found = new LinkedHashSet<>();
        Deque<Class<?>> pending = new ArrayDeque<>();
        for (Class<?> type = port.getClass(); type != null; type = type.getSuperclass()) {
            pending.addAll(Arrays.asList(type.getInterfaces()));
        }
        while (!pending.isEmpty()) {
            Class<?> type = pending.pop();
            if (type.isAnnotationPresent(RequiresPermission.class)) {
                found.add(type);
            }
            pending.addAll(Arrays.asList(type.getInterfaces()));
        }
        if (found.size() != 1) {
            throw new IllegalArgumentException(port.getClass().getName()
                    + " must implement exactly one port of the plugin contract, found " + found);
        }
        return found.iterator().next();
    }
}
