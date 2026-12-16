package io.github.gerarc.arqueo.domain.classification.api;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;

/** Counts the live movements per effective type and category. */
public interface GetClassificationSummaryServicePort {

    ClassificationSummary getClassificationSummary();
}
