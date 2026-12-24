package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.extension.EntitySource;
import io.github.gerarc.arqueo.application.data.utils.QueryDeadline;
import io.github.gerarc.arqueo.application.data.utils.QueryEngine;
import io.github.gerarc.arqueo.domain.data.api.QueryEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityRows;

import java.util.List;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.QUERY_TIMEOUT;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.UNKNOWN_ENTITY;

/** Answers a question to one entity of the catalog, in memory, over the read ports of the application. */
public final class QueryEntitiesUseCase implements QueryEntitiesServicePort {

    private final List<EntitySource> sources;

    public QueryEntitiesUseCase(List<EntitySource> sources) {
        // Kept as given, not copied: it is a live view of what the plugins contribute, and plugins that start after
        // this one must still be seen.
        this.sources = java.util.Objects.requireNonNull(sources, "sources");
    }

    @Override
    public EntityRows queryEntities(EntityQuery query) {
        EntitySource source = sources.stream().filter(candidate -> candidate.descriptor().name().equals(query.entity()))
                .findFirst().orElseThrow(() -> new DataQueryException(UNKNOWN_ENTITY, query.entity()));
        // The time starts before the rows are read, so a slow read counts too.
        QueryDeadline deadline = QueryDeadline.after(QUERY_TIMEOUT, System::nanoTime);
        List<java.util.Map<String, Object>> rows = source.rows();
        deadline.check();
        return QueryEngine.run(source.descriptor(), rows, query, deadline);
    }
}
