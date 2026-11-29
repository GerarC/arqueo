package io.github.gerarc.arqueo.domain.classification.model;

import java.util.Objects;

/** Request to create a category with a free-text name. */
public record CreateCategoryCommand(String name, CategoryKind kind) {

    public CreateCategoryCommand {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
    }
}
