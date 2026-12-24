package io.github.gerarc.arqueo.application.data.service;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import java.util.List;

/** Writes an applied batch to the change log as one entry and publishes its events. */
public interface BatchRecorder {

    void record(String actor, List<ChangeRecord> changes);
}
