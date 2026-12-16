package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.classification.utils.CategoryEntitySource;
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
}
