package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.model.PendingWrite;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The batches waiting for the user's confirmation, in memory: a batch that was not confirmed when the application
 * closes is gone (the plugin has to ask again), which is the safe side.
 */
public final class PendingWrites {

    private final List<PendingWrite> held = new CopyOnWriteArrayList<>();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public void hold(PendingWrite write) {
        held.add(write);
        changed();
    }

    /** Takes the batch out, when it is there. */
    public Optional<PendingWrite> take(UUID id) {
        Optional<PendingWrite> found = held.stream().filter(write -> write.id().equals(id)).findFirst();
        if (found.isPresent() && held.remove(found.get())) {
            changed();
            return found;
        }
        return Optional.empty();
    }

    public List<PendingWrite> all() {
        return List.copyOf(held);
    }

    /** Runs when a batch is held or taken out (on the thread that did it). */
    public void onChange(Runnable listener) {
        listeners.add(listener);
    }

    private void changed() {
        listeners.forEach(Runnable::run);
    }
}
