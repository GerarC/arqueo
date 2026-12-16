package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils.EventChain;

/** Constants of {@link EventChain}. */
public final class EventChainConstants {

    private EventChainConstants() {
    }

    /**
     * An event published by a plugin's reaction to an event is one step deeper than the event it reacted to. An event
     * that would be at this depth is not delivered, so plugins that react to each other cannot loop for ever.
     */
    public static final int MAX_CHAIN_DEPTH = 3;
}
