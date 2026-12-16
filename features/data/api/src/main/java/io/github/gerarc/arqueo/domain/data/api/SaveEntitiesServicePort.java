package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;

/** Applies several changes together: all of them or none, as one entry of the change log. */
public interface SaveEntitiesServicePort {

    /**
     * @return the ids of the rows, in the order of the saves
     * @throws io.github.gerarc.arqueo.domain.data.exception.DataQueryException when one change is not valid; nothing
     *         of the batch stays
     */
    java.util.List<String> saveEntities(SaveEntitiesCommand command);
}
