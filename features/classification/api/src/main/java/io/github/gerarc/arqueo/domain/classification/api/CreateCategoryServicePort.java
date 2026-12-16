package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CreateCategoryCommand;

/** Creates a category with a free-text name. */
public interface CreateCategoryServicePort {

    Category createCategory(CreateCategoryCommand command);
}
