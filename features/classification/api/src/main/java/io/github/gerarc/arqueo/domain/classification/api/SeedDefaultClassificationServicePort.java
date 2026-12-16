package io.github.gerarc.arqueo.domain.classification.api;

/** Inserts the predefined categories and rules the first time only. */
public interface SeedDefaultClassificationServicePort {

    /** Returns whether the defaults were inserted now (false when they were inserted before). */
    boolean seedDefaultClassification();
}
