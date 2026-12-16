package io.github.gerarc.arqueo.application.classification.utils;

import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.domain.classification.api.CreateCategoryServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.model.CreateCategoryCommand;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_CATEGORY;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_EDITABLE;

/**
 * Categories can be created (a free-text name and a kind). An existing category cannot be changed or deleted by a
 * plugin, so its creation cannot be undone either: the undo lists it as a conflict.
 */
public final class CategoryWriter implements EntityWriter {

    private static final String NAME = "name";
    private static final String KIND = "kind";

    private final CreateCategoryServicePort create;
    private final ListCategoriesServicePort list;

    public CategoryWriter(CreateCategoryServicePort create, ListCategoriesServicePort list) {
        this.create = Objects.requireNonNull(create, "create");
        this.list = Objects.requireNonNull(list, "list");
    }

    @Override
    public String entity() {
        return ENTITY_CATEGORY;
    }

    @Override
    public Set<String> editableFields() {
        return Set.of(NAME, KIND);
    }

    @Override
    public boolean exists(String id) {
        return list.listCategories().stream().anyMatch(category -> category.id().toString().equals(id));
    }

    @Override
    public Map<String, String> current(String id) {
        Map<String, String> state = new HashMap<>();
        list.listCategories().stream().filter(category -> category.id().toString().equals(id)).findFirst()
                .ifPresent((Category category) -> {
                    category.name().ifPresent(name -> state.put(NAME, name));
                    state.put(KIND, category.kind().name());
                });
        return state;
    }

    @Override
    public void apply(String id, Map<String, String> values) {
        throw new DataQueryException(NOT_EDITABLE, ENTITY_CATEGORY);
    }

    @Override
    public boolean creatable() {
        return true;
    }

    @Override
    public String create(Map<String, String> values) {
        String name = values.get(NAME);
        String kind = values.get(KIND);
        if (name == null) {
            throw new DataQueryException(BAD_VALUE, ENTITY_CATEGORY, NAME);
        }
        try {
            return create.createCategory(new CreateCategoryCommand(name, CategoryKind.valueOf(
                    kind == null ? CategoryKind.EXPENSE.name() : kind))).id().toString();
        } catch (IllegalArgumentException e) {
            throw new DataQueryException(BAD_VALUE, ENTITY_CATEGORY, KIND);
        }
    }
}
