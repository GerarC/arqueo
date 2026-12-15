package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityRows;

/** Answers a question to one entity of the catalog. */
public interface QueryEntitiesServicePort {

    /**
     * @throws DataQueryException when the query names an unknown entity or field, or a value of the wrong type
     */
    EntityRows queryEntities(EntityQuery query);
}
