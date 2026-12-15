package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller;

import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityRows;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.CompareFilter;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.FieldInfo;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.Operator;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** The scopes decide, on every call, what a plugin sees of the catalog. */
class QueryDataControllerTest {

    private static final DescribeEntitiesServicePort CATALOG = () -> List.of(new EntityDescriptor("note", List.of(
            FieldDescriptor.of("id", FieldType.ID), FieldDescriptor.sensitive("text", FieldType.TEXT))));

    private final List<EntityQuery> asked = new ArrayList<>();

    private QueryDataController controller(String... scopes) {
        return new QueryDataController(CATALOG, query -> {
            asked.add(query);
            return new EntityRows(List.of(), false);
        }, Set.of(scopes));
    }

    @Test
    void anEntityWithoutItsScopeIsNeitherListedNorQueried() {
        QueryDataController plugin = controller("data:other:read");

        assertThat(plugin.entities()).isEmpty();
        assertThatThrownBy(() -> plugin.query(DataQuery.all("note"))).isInstanceOf(PluginPermissionException.class);
        assertThat(asked).isEmpty();
    }

    @Test
    void aSensitiveFieldNeedsItsOwnScopeEvenInAFilter() {
        QueryDataController plugin = controller("data:note:read");

        assertThat(plugin.entities()).singleElement().extracting(EntityInfo::fields)
                .satisfies(fields -> assertThat(fields).extracting(FieldInfo::name).containsExactly("id"));
        assertThatThrownBy(() -> plugin.query(new DataQuery("note",
                Optional.of(new CompareFilter("text", Operator.CONTAINS, "x")), List.of(), List.of(), List.of(),
                List.of(), 0, 0))).isInstanceOf(PluginPermissionException.class);
        plugin.query(DataQuery.all("note"));
        assertThat(asked).singleElement().satisfies(query -> assertThat(query.fields()).containsExactly("id"));
    }

    @Test
    void withTheFieldScopeTheSensitiveFieldIsReturned() {
        controller("data:note:read", "data:note.text:read").query(DataQuery.all("note"));

        assertThat(asked).singleElement().satisfies(query -> assertThat(query.fields()).containsExactly("id", "text"));
    }
}
