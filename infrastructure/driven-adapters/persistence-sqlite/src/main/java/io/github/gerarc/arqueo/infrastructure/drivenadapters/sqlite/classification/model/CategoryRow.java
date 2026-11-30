package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.model;

/** A row of the category table. */
public record CategoryRow(String id, String key, String name, String kind, boolean builtin) {
}
