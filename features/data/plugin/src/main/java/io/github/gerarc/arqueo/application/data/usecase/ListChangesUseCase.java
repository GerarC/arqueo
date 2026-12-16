package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;

import java.util.List;

/** Lists what an actor changed, newest first. */
public final class ListChangesUseCase implements ListChangesServicePort {

    private final ChangeLogQueryPort queries;

    public ListChangesUseCase(ChangeLogQueryPort queries) {
        this.queries = queries;
    }

    @Override
    public List<ChangeRecord> listChangesOf(String actor) {
        return queries.findByActor(actor);
    }
}
