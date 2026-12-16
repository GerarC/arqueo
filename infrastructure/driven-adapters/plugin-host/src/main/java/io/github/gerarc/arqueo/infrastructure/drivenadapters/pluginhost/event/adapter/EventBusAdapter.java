package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.adapter;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.mapper.PluginEventMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.utils.EventChain;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;

import java.util.List;
import java.util.Optional;

/**
 * The event bus between the application and the plugins: an event the application publishes is turned into the
 * contract's event and given to every subscription of its type. The subscriptions are replaced as a whole when
 * plugins start or stop. A subscription that fails (an {@link Error} included, a plugin must never abort an import) is logged and the others are still told.
 */
public final class EventBusAdapter implements EventPublisherPort {

    private final System.Logger log = System.getLogger(EventBusAdapter.class.getName());

    private volatile List<EventSubscription<?>> subscriptions = List.of();

    /** The subscriptions of the running plugins, in plugin file order. */
    public void subscribe(List<EventSubscription<?>> subscriptions) {
        this.subscriptions = List.copyOf(subscriptions);
    }

    @Override
    public void publish(DomainEvent event) {
        Optional<ArqueoEvent> contractEvent = PluginEventMapper.toContract(event);
        if (contractEvent.isEmpty()) {
            return;
        }
        int depth = EventChain.depthOfPublished();
        if (!EventChain.deliverable(depth)) {
            log.log(System.Logger.Level.WARNING, "An event caused by plugins reacting to each other was dropped at depth {0}: {1}",
                    depth, contractEvent.get().getClass().getSimpleName());
            return;
        }
        EventChain.delivering(depth, () -> {
            for (EventSubscription<?> subscription : subscriptions) {
                try {
                    subscription.deliver(contractEvent.get());
                } catch (Throwable e) {
                    log.log(System.Logger.Level.WARNING, "A plugin event listener failed: " + subscription.id(), e);
                }
            }
        });
    }
}
