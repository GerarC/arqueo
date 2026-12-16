package io.github.gerarc.arqueo.application.classification.usecase;

import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;

import java.util.List;
import java.util.Objects;

/** Lists the categories, the predefined ones and the ones the user created. */
public final class ListCategoriesUseCase implements ListCategoriesServicePort {

    private final CategoryQueryPort categories;

    public ListCategoriesUseCase(CategoryQueryPort categories) {
        this.categories = Objects.requireNonNull(categories, "categories");
    }

    @Override
    public List<Category> listCategories() {
        return categories.findAll();
    }
}
