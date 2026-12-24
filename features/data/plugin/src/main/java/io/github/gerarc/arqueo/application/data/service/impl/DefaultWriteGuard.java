package io.github.gerarc.arqueo.application.data.service.impl;

import io.github.gerarc.arqueo.application.data.service.WriteGuard;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.time.Instant;
import java.util.List;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.APP_ACTOR;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.BATCH_META_SEPARATOR;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.MAX_WRITES_PER_MINUTE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.RATE_LIMITED;

/** What every write checks before it is applied: the writes of a minute, and a copy of the data before a plugin's first. */
public final class DefaultWriteGuard implements WriteGuard {

    private static final String OP_SUFFIX = BATCH_META_SEPARATOR + "op";

    private final ChangeLogQueryPort history;
    private final DatabaseBackupPort backups;
    private final ClockPort clock;

    public DefaultWriteGuard(ChangeLogQueryPort history, DatabaseBackupPort backups, ClockPort clock) {
        this.history = history;
        this.backups = backups;
        this.clock = clock;
    }

    /**
     * @param changes how many changes are about to be made
     * @throws DataQueryException when the actor would pass the limit of writes in a minute
     */
    @Override
    public void check(String actor, int changes) {
        List<ChangeRecord> earlier = history.findByActor(actor);
        Instant minuteAgo = clock.now().minusSeconds(60);
        long recent = earlier.stream().filter(change -> change.at().isAfter(minuteAgo)).mapToLong(this::size).sum();
        if (recent + changes > MAX_WRITES_PER_MINUTE) {
            throw new DataQueryException(RATE_LIMITED, actor);
        }
        if (earlier.isEmpty() && !APP_ACTOR.equals(actor)) {
            // The first write of a plugin ever: a copy of the data is taken first, so nothing it does can be lost.
            backups.backup();
        }
    }

    private long size(ChangeRecord change) {
        return change.operation() == ChangeOperation.BATCH
                ? change.after().keySet().stream().filter(key -> key.endsWith(OP_SUFFIX)).count() : 1;
    }
}
