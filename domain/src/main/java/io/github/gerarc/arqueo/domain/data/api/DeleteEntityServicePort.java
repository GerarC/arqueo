package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;

/** Deletes one row of an editable entity through the use case that owns its rules, and logs the change. */
public interface DeleteEntityServicePort {

    /**
     * @throws io.github.gerarc.arqueo.domain.data.exception.DataQueryException when the entity cannot be deleted from
     *         or the row does not exist
     */
    void deleteEntity(DeleteEntityCommand command);
}
