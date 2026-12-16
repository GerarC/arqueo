package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;

/** Creates or changes one row of an editable entity, through the use case that owns its rules, and logs the change. */
public interface SaveEntityServicePort {

    /**
     * @return the id of the row
     * @throws DataQueryException when the entity or a field is not editable, or a value is not valid
     */
    String saveEntity(SaveEntityCommand command);
}
