package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;

import java.util.List;

/**
 * The unclassified movements that share a description, newest first.
 *
 * @param description the description they share
 * @param rows        the movements
 */
public record UnclassifiedGroup(String description, List<UnclassifiedVm> rows) {
}
