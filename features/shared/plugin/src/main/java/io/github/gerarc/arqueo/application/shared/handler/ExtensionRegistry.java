package io.github.gerarc.arqueo.application.shared.handler;

import io.github.gerarc.arqueo.application.shared.entry.ListenerEntry;
import io.github.gerarc.arqueo.application.shared.utils.models.Contribution;
import io.github.gerarc.arqueo.domain.shared.model.ExtensionPoint;
import io.github.gerarc.arqueo.domain.shared.spi.ContributionListener;
import io.github.gerarc.arqueo.domain.shared.exception.KernelException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.domain.shared.utils.constants.KernelErrorCodes.CONTRIBUTION_TYPE;

/** Who contributed what to which extension point, and who listens to each point. */
public final class ExtensionRegistry {

    private final Map<String, List<Contribution>> contributions = new HashMap<>();
    private final Map<String, List<ListenerEntry>> listeners = new HashMap<>();
    private final System.Logger log;

    public ExtensionRegistry(System.Logger log) {
        this.log = log;
    }

    /** Adds a contribution and tells the listeners of the point. */
    public <T> void contribute(String pluginId, ExtensionPoint<T> point, T value) {
        if (!point.type().isInstance(value)) {
            throw new KernelException(CONTRIBUTION_TYPE, point.id() + " expects " + point.type().getName());
        }
        List<ListenerEntry> toTell;
        synchronized (this) {
            contributions.computeIfAbsent(point.id(), k -> new ArrayList<>()).add(new Contribution(pluginId, value));
            toTell = List.copyOf(listeners.getOrDefault(point.id(), List.of()));
        }
        toTell.forEach(entry -> notifyAdded(entry, point.id(), value));
    }

    /** The contributions to a point, in the order they arrived. */
    public synchronized <T> List<T> contributions(ExtensionPoint<T> point) {
        List<T> out = new ArrayList<>();
        for (Contribution c : contributions.getOrDefault(point.id(), List.of())) {
            out.add(point.type().cast(c.value()));
        }
        return List.copyOf(out);
    }

    /** Starts listening to a point; what is already there is delivered first. */
    @SuppressWarnings("unchecked")
    public <T> void listen(String pluginId, ExtensionPoint<T> point, ContributionListener<T> listener) {
        ListenerEntry entry = new ListenerEntry(pluginId, (ContributionListener<Object>) listener);
        List<Contribution> existing;
        synchronized (this) {
            listeners.computeIfAbsent(point.id(), k -> new ArrayList<>()).add(entry);
            existing = List.copyOf(contributions.getOrDefault(point.id(), List.of()));
        }
        existing.forEach(c -> notifyAdded(entry, point.id(), c.value()));
    }

    /** Removes everything a plugin contributed (listeners are told) and everything it listens to. */
    public void removeAll(String pluginId) {
        List<Runnable> notifications = new ArrayList<>();
        synchronized (this) {
            listeners.values().forEach(list -> list.removeIf(e -> e.pluginId().equals(pluginId)));
            contributions.forEach((pointId, list) -> {
                List<Contribution> mine = list.stream().filter(c -> c.pluginId().equals(pluginId)).toList();
                list.removeAll(mine);
                for (Contribution c : mine) {
                    for (ListenerEntry entry : List.copyOf(listeners.getOrDefault(pointId, List.of()))) {
                        notifications.add(() -> notifyRemoved(entry, pointId, c.value()));
                    }
                }
            });
        }
        notifications.forEach(Runnable::run);
    }

    private void notifyAdded(ListenerEntry entry, String pointId, Object value) {
        try {
            entry.listener().added(value);
        } catch (RuntimeException | LinkageError e) {
            log.log(System.Logger.Level.WARNING, "Listener of " + entry.pluginId() + " failed on a contribution to " + pointId, e);
        }
    }

    private void notifyRemoved(ListenerEntry entry, String pointId, Object value) {
        try {
            entry.listener().removed(value);
        } catch (RuntimeException | LinkageError e) {
            log.log(System.Logger.Level.WARNING, "Listener of " + entry.pluginId() + " failed on a removal from " + pointId, e);
        }
    }
}
