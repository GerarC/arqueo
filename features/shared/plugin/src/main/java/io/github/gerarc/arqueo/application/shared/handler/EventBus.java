package io.github.gerarc.arqueo.application.shared.handler;

import io.github.gerarc.arqueo.application.shared.utils.models.Subscription;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.application.shared.utils.constants.KernelConstants.MAX_EVENT_DEPTH;

/**
 * Delivers events to subscribers on the publisher's thread. A subscriber that throws never affects the publisher or
 * the other subscribers. An event published while another is being delivered goes one level deeper; beyond
 * {@code MAX_EVENT_DEPTH} levels it is dropped, so two plugins cannot answer each other forever.
 */
public final class EventBus {

    private final List<Subscription> subscriptions = new ArrayList<>();
    private final ThreadLocal<Integer> depth = ThreadLocal.withInitial(() -> 0);
    private final System.Logger log;

    public EventBus(System.Logger log) {
        this.log = log;
    }

    @SuppressWarnings("unchecked")
    public <E> void subscribe(String pluginId, Class<E> type, Consumer<E> listener) {
        synchronized (this) {
            subscriptions.add(new Subscription(pluginId, type, (Consumer<Object>) listener));
        }
    }

    public void publish(Object event) {
        int current = depth.get();
        if (current >= MAX_EVENT_DEPTH) {
            log.log(System.Logger.Level.WARNING, "Event dropped, chain deeper than " + MAX_EVENT_DEPTH + ": " + event.getClass().getName());
            return;
        }
        List<Subscription> targets;
        synchronized (this) {
            targets = List.copyOf(subscriptions);
        }
        depth.set(current + 1);
        try {
            for (Subscription s : targets) {
                if (s.type().isInstance(event)) {
                    deliver(s, event);
                }
            }
        } finally {
            if (current == 0) {
                depth.remove();
            } else {
                depth.set(current);
            }
        }
    }

    public synchronized void removeAll(String pluginId) {
        subscriptions.removeIf(s -> s.pluginId().equals(pluginId));
    }

    private void deliver(Subscription s, Object event) {
        try {
            s.listener().accept(event);
        } catch (RuntimeException | LinkageError e) {
            log.log(System.Logger.Level.WARNING, "Subscriber " + s.pluginId() + " failed on " + event.getClass().getName(), e);
        }
    }
}
