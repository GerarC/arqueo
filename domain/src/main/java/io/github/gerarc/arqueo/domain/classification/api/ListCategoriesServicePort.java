package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.Category;

import java.util.List;

/** Lists the categories, the predefined ones and the ones the user created. */
public interface ListCategoriesServicePort {

    List<Category> listCategories();
}
