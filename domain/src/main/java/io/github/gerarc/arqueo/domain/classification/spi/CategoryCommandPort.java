package io.github.gerarc.arqueo.domain.classification.spi;

import io.github.gerarc.arqueo.domain.classification.model.Category;

import java.time.Instant;

/** Writes of categories. */
public interface CategoryCommandPort {

    /** Stores a new category (version 1). */
    void insert(Category category, Instant at);
}
