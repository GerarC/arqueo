package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.classification.extension.CategoryEntitySource;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueryEntitiesUseCaseTest {

    private final QueryEntitiesUseCase useCase = new QueryEntitiesUseCase(List.of(new CategoryEntitySource(
            () -> List.of(Category.custom(UUID.randomUUID(), "Invented", CategoryKind.EXPENSE)))));

    @Test
    void answersFromTheSourceOfTheEntity() {
        assertThat(useCase.queryEntities(EntityQuery.all("category")).rows()).singleElement()
                .satisfies(row -> assertThat(row).containsEntry("name", "Invented").containsEntry("builtin", false));
    }

    @Test
    void anEntityTheCatalogDoesNotHaveIsRefusedWithACode() {
        assertThatThrownBy(() -> useCase.queryEntities(EntityQuery.all("nothing")))
                .isInstanceOfSatisfying(DataQueryException.class, e -> assertThat(e.code()).isEqualTo("data.unknownEntity"));
    }

    @Test
    void aSourceContributedAfterTheUseCaseWasBuiltIsStillFound() {
        // The list is a live view of what plugins contribute: plugins that start later must be seen.
        List<io.github.gerarc.arqueo.domain.data.extension.EntitySource> live = new java.util.ArrayList<>();
        QueryEntitiesUseCase query = new QueryEntitiesUseCase(live);
        DescribeEntitiesUseCase describe = new DescribeEntitiesUseCase(live);

        live.add(new CategoryEntitySource(() -> List.of()));

        assertThat(describe.describeEntities()).extracting(descriptor -> descriptor.name()).containsExactly("category");
        assertThat(query.queryEntities(EntityQuery.all("category")).rows()).isEmpty();
    }
}
