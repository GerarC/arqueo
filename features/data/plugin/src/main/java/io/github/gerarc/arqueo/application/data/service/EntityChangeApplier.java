package io.github.gerarc.arqueo.application.data.service;

import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;

/** Changes one row through the writer of its entity and describes what changed. */
public interface EntityChangeApplier {

    /** Creates (no id) or updates one row. */
    ChangeRecord save(SaveEntityCommand command);

    ChangeRecord delete(DeleteEntityCommand command);

    /** Puts the row back as the change found it; false when that is no longer possible. */
    boolean revert(ChangeRecord change);
}
