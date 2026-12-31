package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils.constants.EventChainConstants.MAX_CHAIN_DEPTH;

/**
 * Follows how deep a chain of events is. An event the application publishes from its own thread has depth 0. While a
 * plugin's callback runs for an event of depth {@code d}, whatever it makes the application publish on that thread has
 * depth {@code d + 1}. Depth {@link io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils.constants.EventChainConstants#MAX_CHAIN_DEPTH}
 * is not delivered.
 */
public final class EventChain {

    private static final ThreadLocal<Integer> RUNNING = new ThreadLocal<>();
    private static final ThreadLocal<Integer> DELIVERING = new ThreadLocal<>();

    private EventChain() {
    }

    /** The depth of an event published now, on this thread. */
    public static int depthOfPublished() {
        Integer running = RUNNING.get();
        return running == null ? 0 : running + 1;
    }

    /** Whether an event of this depth is delivered. */
    public static boolean deliverable(int depth) {
        return depth < MAX_CHAIN_DEPTH;
    }

    /** Marks, while the action runs, that the subscriptions are being told of an event of this depth. */
    public static void delivering(int depth, Runnable action) {
        Integer before = DELIVERING.get();
        DELIVERING.set(depth);
        try {
            action.run();
        } finally {
            if (before == null) {
                DELIVERING.remove();
            } else {
                DELIVERING.set(before);
            }
        }
    }

    /** The depth of the event being delivered on this thread; 0 when none is. */
    public static int deliveringDepth() {
        Integer depth = DELIVERING.get();
        return depth == null ? 0 : depth;
    }

    /** Runs a plugin's callback for an event of this depth, so what it publishes is one step deeper. */
    public static void running(int depth, Runnable callback) {
        Integer before = RUNNING.get();
        RUNNING.set(depth);
        try {
            callback.run();
        } finally {
            if (before == null) {
                RUNNING.remove();
            } else {
                RUNNING.set(before);
            }
        }
    }
}
