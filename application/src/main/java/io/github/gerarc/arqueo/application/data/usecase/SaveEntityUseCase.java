package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.APP_ACTOR;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.MAX_WRITES_PER_MINUTE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_EDITABLE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.RATE_LIMITED;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_FOUND;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.UNKNOWN_FIELD;

/**
 * Changes one row of an editable entity through its writer (so the rules of the use case apply) and logs what changed,
 * with the editable fields before and after, so the change can be listed and undone.
 */
public final class SaveEntityUseCase implements SaveEntityServicePort {

    private final List<EntityWriter> writers;
    private final ChangeLogCommandPort log;
    private final ClockPort clock;
    private final EventPublisherPort events;
    private final ChangeLogQueryPort history;
    private final DatabaseBackupPort backups;

    public SaveEntityUseCase(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups) {
        this.writers = List.copyOf(writers);
        this.log = log;
        this.clock = clock;
        this.events = events;
        this.history = history;
        this.backups = backups;
    }

    @Override
    public String saveEntity(SaveEntityCommand command) {
        EntityWriter writer = writers.stream().filter(candidate -> candidate.entity().equals(command.entity()))
                .findFirst().orElseThrow(() -> new DataQueryException(NOT_EDITABLE, command.entity()));
        for (String field : command.values().keySet()) {
            if (!writer.editableFields().contains(field)) {
                throw new DataQueryException(UNKNOWN_FIELD, command.entity(), field);
            }
        }
        String id = command.id().orElseThrow(() -> new DataQueryException(NOT_FOUND, command.entity()));
        if (!writer.exists(id)) {
            throw new DataQueryException(NOT_FOUND, command.entity(), id);
        }
        List<ChangeRecord> earlier = history.findByActor(command.actor());
        Instant minuteAgo = clock.now().minusSeconds(60);
        if (earlier.stream().filter(change -> change.at().isAfter(minuteAgo)).count() >= MAX_WRITES_PER_MINUTE) {
            throw new DataQueryException(RATE_LIMITED, command.actor());
        }
        if (earlier.isEmpty() && !APP_ACTOR.equals(command.actor())) {
            // The first write of a plugin ever: a copy of the data is taken first, so nothing it does can be lost.
            backups.backup();
        }
        Map<String, String> before = writer.current(id);
        Map<String, String> wanted = new HashMap<>(before);
        wanted.putAll(command.values());
        writer.apply(id, wanted);
        Map<String, String> after = writer.current(id);
        log.record(new ChangeRecord(UUID.randomUUID(), clock.now(), command.actor(), command.entity(), id,
                ChangeOperation.UPDATE, before, after, false));
        events.publish(new EntityChangedEvent(command.entity(), id, ChangeOperation.UPDATE, command.actor()));
        return id;
    }
}
