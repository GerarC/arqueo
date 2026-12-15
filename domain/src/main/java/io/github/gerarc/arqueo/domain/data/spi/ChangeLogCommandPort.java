package io.github.gerarc.arqueo.domain.data.spi;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;

import java.time.Instant;
import java.util.UUID;

/** Writes the log of the changes made through the data layer. */
public interface ChangeLogCommandPort {

    void record(ChangeRecord change);

    void markUndone(UUID changeId, Instant at);
}
