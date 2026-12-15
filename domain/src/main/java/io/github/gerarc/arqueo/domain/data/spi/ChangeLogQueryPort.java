package io.github.gerarc.arqueo.domain.data.spi;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;

import java.util.List;

/** Pure reads of the log of changes. */
public interface ChangeLogQueryPort {

    /** What the actor changed, newest first. */
    List<ChangeRecord> findByActor(String actor);
}
