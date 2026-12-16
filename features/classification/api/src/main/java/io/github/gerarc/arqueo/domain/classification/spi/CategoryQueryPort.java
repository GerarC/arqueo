package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.Category;

import java.util.List;
import java.util.UUID;

/** Pure reads of categories. */
public interface CategoryQueryPort {

    /** The live categories, predefined first, then by name. */
    List<Category> findAll();

    boolean exists(UUID categoryId);

    /** Whether a predefined category was ever stored, even if it was deleted later: the marker that the defaults were seeded. */
    boolean anyBuiltinEverStored();
}
