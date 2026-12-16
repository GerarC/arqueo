package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.GetClassificationSummaryServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;

import java.util.Objects;

/** Counts the live movements per effective type and category. */
public final class GetClassificationSummaryUseCase implements GetClassificationSummaryServicePort {

    private final MovementClassificationQueryPort queries;

    public GetClassificationSummaryUseCase(MovementClassificationQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public ClassificationSummary getClassificationSummary() {
        return queries.summarise();
    }
}
