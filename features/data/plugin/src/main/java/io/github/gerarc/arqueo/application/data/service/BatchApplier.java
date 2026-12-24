package io.github.gerarc.arqueo.application.data.service;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;
import java.util.List;

/** Applies the changes of a batch in order, all or none. */
public interface BatchApplier {

    List<ChangeRecord> apply(SaveEntitiesCommand command);
}
