package io.github.gerarc.arqueo.application.data.service.impl;

import io.github.gerarc.arqueo.application.data.service.BatchRecorder;
import io.github.gerarc.arqueo.application.data.utils.BatchChangeCodec;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import java.util.List;
import java.util.UUID;

public final class DefaultBatchRecorder implements BatchRecorder {

    private final ChangeLogCommandPort log;
    private final ClockPort clock;
    private final EventPublisherPort events;

    public DefaultBatchRecorder(ChangeLogCommandPort log, ClockPort clock, EventPublisherPort events) {
        this.log = log;
        this.clock = clock;
        this.events = events;
    }

    /** One log entry, so one undo reverts the whole batch; events go out only once all of it is in. */
    @Override
    public void record(String actor, List<ChangeRecord> changes) {
        log.record(BatchChangeCodec.encode(UUID.randomUUID(), clock.now(), actor, changes));
        changes.forEach(change -> events.publish(new EntityChangedEvent(change.entity(), change.entityId(),
                change.operation(), change.actor())));
    }
}
