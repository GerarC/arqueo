package io.github.gerarc.arqueo.domain.classification.model;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A category of movements. A predefined (built-in) category has a translatable key and no name; a category the user
 * created has a free-text name and no key (rule 03: user-created text is not translated).
 *
 * @param id      stable identifier
 * @param key     translation key suffix of a predefined category, such as {@code groceries}
 * @param name    free text of a user-created category
 * @param kind    what the category means for the cash flow
 * @param builtin whether the category was seeded
 */
public record Category(UUID id, Optional<String> key, Optional<String> name, CategoryKind kind, boolean builtin) {

    public Category {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(kind, "kind");
        if (key.isPresent() == name.isPresent()) {
            throw new IllegalArgumentException("a category has either a key or a name");
        }
    }

    /** A predefined category. */
    public static Category predefined(UUID id, String key, CategoryKind kind) {
        return new Category(id, Optional.of(key), Optional.empty(), kind, true);
    }

    /** A category created by the user. */
    public static Category custom(UUID id, String name, CategoryKind kind) {
        return new Category(id, Optional.empty(), Optional.of(name), kind, false);
    }
}
