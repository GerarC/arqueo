package io.github.gerarc.arqueo.application.classification.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_CATEGORY;

/** The categories, the predefined ones (with their key) and the user's (with their name). */
public final class CategoryEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_CATEGORY, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("key", FieldType.TEXT),
            FieldDescriptor.of("name", FieldType.TEXT),
            FieldDescriptor.of("kind", FieldType.ENUM),
            FieldDescriptor.of("builtin", FieldType.BOOLEAN)));

    private final ListCategoriesServicePort categories;

    public CategoryEntitySource(ListCategoriesServicePort categories) {
        this.categories = Objects.requireNonNull(categories, "categories");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        return categories.listCategories().stream().map(CategoryEntitySource::row).toList();
    }

    private static Map<String, Object> row(Category category) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", category.id().toString());
        category.key().ifPresent(key -> row.put("key", key));
        category.name().ifPresent(name -> row.put("name", name));
        row.put("kind", category.kind().name());
        row.put("builtin", category.builtin());
        return row;
    }
}
